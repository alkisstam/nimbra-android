package com.riangle.nimbra.background

import android.app.ForegroundServiceStartNotAllowedException
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.riangle.nimbra.R
import com.riangle.nimbra.core.AccountKind
import com.riangle.nimbra.core.ChangeWatch
import com.riangle.nimbra.core.WatchOutcome
import com.riangle.nimbra.engine.EngineHost
import com.riangle.nimbra.engine.MailError
import com.riangle.nimbra.engine.NetworkPath
import com.riangle.nimbra.engine.SharedEngine
import com.riangle.nimbra.model.DeviceSettings
import com.riangle.nimbra.model.runBackgroundRefresh
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.transformLatest
import kotlinx.coroutines.launch

/**
 * Settings › Notifications › Instant new mail (Android only: iOS has push): while Nimbra is
 * closed, a foreground service keeps the engine's live connection to each account's server
 * and runs a background refresh as soon as one says something changed. [BackgroundRefresh]'s
 * periodic check goes on beside it, and starts it again when Android ended it.
 */
object InstantMail {
    /** Starts or ends the service, as the setting says and only while Nimbra may notify. */
    fun update(context: Context) {
        val service = Intent(context, InstantMailService::class.java)
        if (!DeviceSettings.live(context).instantMail || !NotificationManagerCompat.from(context).areNotificationsEnabled()) {
            context.stopService(service)
            return
        }
        // Started again, a notification swiped away would come back.
        if (InstantMailService.isRunning) return
        try {
            context.startForegroundService(service)
        } catch (_: ForegroundServiceStartNotAllowedException) {
            // Not from the background without unrestricted battery use: when Nimbra next opens.
        }
    }
}

/**
 * Waits on every account that can say something changed and runs [refresh] when one does, one
 * at a time, until cancelled or there is nothing to wait on. Only while Nimbra is not
 * [inFront]: it waits on the accounts itself then, and of two waits on one account only one
 * hears a change. The engine connects again by itself after a connection drops, and says so
 * as a change, so what came meanwhile is found.
 */
@OptIn(ExperimentalCoroutinesApi::class)
internal suspend fun stayInstant(host: EngineHost, inFront: Flow<Boolean>, network: NetworkPath, refresh: suspend () -> Unit) = coroutineScope {
    val changed = Channel<Unit>(Channel.CONFLATED)
    val refreshing = launch { for (change in changed) refresh() }
    inFront.transformLatest { front ->
        if (front) return@transformLatest
        val accounts = instantAccounts(host)
        if (accounts.isEmpty()) return@transformLatest emit(Unit)
        coroutineScope {
            for (account in accounts) launch { hearChanges(host, account, network, changed) }
            launch {
                // The wait the app left may still hear a change that nobody then takes.
                delay(FRONT_LETS_GO_MS)
                network.updates().collect { available -> if (available) changed.trySend(Unit) }
            }
        }
    }.firstOrNull()
    refreshing.cancel()
}

/** The accounts to wait on: none while new mail does not notify, and never Gmail's own sign-in, which has no way to say. */
private suspend fun instantAccounts(host: EngineHost): List<String> = try {
    host.call { engine ->
        if (engine.preferences().notifications) engine.accounts().filter { it.kind != AccountKind.GMAIL }.map { it.id } else emptyList()
    }
} catch (_: MailError) {
    emptyList()
}

private suspend fun hearChanges(host: EngineHost, account: String, network: NetworkPath, changed: SendChannel<Unit>) {
    val watch = openWatch(host, account, network, changed)
    while (true) {
        // Short waits: one under way cannot be interrupted, and the app opening waits for it.
        when (host.call { watch.wait(WAIT_SECONDS) }) {
            WatchOutcome.CHANGED -> changed.trySend(Unit)
            WatchOutcome.TIMED_OUT -> Unit
            WatchOutcome.CANCELLED -> return
        }
    }
}

/** The account's live connection, tried until it opens; opened late, what came meanwhile is found. */
private suspend fun openWatch(host: EngineHost, account: String, network: NetworkPath, changed: SendChannel<Unit>): ChangeWatch {
    var tries = 0
    while (true) {
        try {
            val watch = host.call { it.watch(account) }
            if (tries > 0) changed.trySend(Unit)
            return watch
        } catch (_: MailError) {
            // Offline, or the server did not answer: again below.
        }
        network.available()
        delay(openWaits[minOf(tries, openWaits.size - 1)])
        tries += 1
    }
}

/** The waits before each try to open a connection again: soon at first, then as seldom as the periodic check, for the battery. */
private val openWaits = listOf(5_000L, 30_000L, 60_000L, 300_000L, 900_000L)

private const val WAIT_SECONDS = 10u

/** An engine wait goes on at most 30 seconds after it is cancelled. */
internal const val FRONT_LETS_GO_MS = 31_000L

/** Holds [stayInstant] while Nimbra is closed. */
class InstantMailService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            startForeground(NOTE, notification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } catch (_: ForegroundServiceStartNotAllowedException) {
            // Android started it again itself, from the background: when Nimbra next opens.
            stopSelf()
            return START_NOT_STICKY
        }
        if (!isRunning) {
            isRunning = true
            scope.launch {
                try {
                    val front = ProcessLifecycleOwner.get().lifecycle.currentStateFlow.map { it.isAtLeast(Lifecycle.State.STARTED) }
                    stayInstant(SharedEngine.host(applicationContext), front, NetworkPath.live(applicationContext), ::refresh)
                } catch (_: MailError) {
                    // The engine does not open: the periodic check tries again.
                }
                stopSelf()
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        isRunning = false
        scope.cancel()
        super.onDestroy()
    }

    /** The phone is kept awake for it: mail arriving only wakes it for a moment. */
    private suspend fun refresh() {
        val awake = getSystemService(PowerManager::class.java).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "nimbra:instant-mail")
        awake.acquire(2 * BackgroundRefresh.budget.inWholeMilliseconds)
        try {
            BackgroundModel.of(applicationContext).runBackgroundRefresh()
        } finally {
            if (awake.isHeld) awake.release()
        }
    }

    /** The notification Android asks for while it runs, on a quiet channel of its own. */
    private fun notification() = NotificationCompat.Builder(this, CHANNEL)
        .also {
            val channel = NotificationChannel(CHANNEL, getString(R.string.instant_mail), NotificationManager.IMPORTANCE_LOW)
            channel.setShowBadge(false)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
        .setSmallIcon(R.drawable.ic_mail)
        .setColor(ContextCompat.getColor(this, R.color.accent))
        .setContentTitle(getString(R.string.instant_mail))
        .setContentText(getString(R.string.instant_mail_running))
        .setCategory(NotificationCompat.CATEGORY_SERVICE)
        .setOngoing(true)
        .setSilent(true)
        .setContentIntent(
            PendingIntent.getActivity(this, NOTE, SystemNotifier.mainActivity(this).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK), SystemNotifier.FLAGS),
        )
        .build()

    companion object {
        private const val CHANNEL = "instant_mail"
        /** Beside `SystemNotifier`'s 1 and 2. */
        private const val NOTE = 3

        /** Read and written on the main thread. */
        internal var isRunning = false
            private set
    }
}

/** The phone restarted, or Nimbra was updated: the service starts again. */
class InstantMailReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED || intent.action == Intent.ACTION_MY_PACKAGE_REPLACED) InstantMail.update(context)
    }
}
