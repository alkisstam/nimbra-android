package com.riangle.nimbra.features.settings

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.PowerManager
import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.riangle.nimbra.R
import com.riangle.nimbra.background.NotificationButton
import com.riangle.nimbra.design.GroupCard
import com.riangle.nimbra.design.GroupFootnote
import com.riangle.nimbra.design.ListRow
import com.riangle.nimbra.design.ListRowChevron
import com.riangle.nimbra.design.MenuRow
import com.riangle.nimbra.design.NimbraIcon
import com.riangle.nimbra.design.SheetLeading
import com.riangle.nimbra.design.ToggleRow
import com.riangle.nimbra.model.AppModel
import com.riangle.nimbra.model.AppState
import com.riangle.nimbra.model.FoldersChoice
import com.riangle.nimbra.model.displayName
import com.riangle.nimbra.model.loadNotificationSettings
import com.riangle.nimbra.model.notifies
import com.riangle.nimbra.model.setInstantMail
import com.riangle.nimbra.model.setNotifies
import com.riangle.nimbra.model.setNotificationButton
import com.riangle.nimbra.model.setPreference
import com.riangle.nimbra.model.standardPreferences

/**
 * 08 · Settings · Notifications (iOS: NotificationSettingsView): whether new mail notifies,
 * about which folders (the Mac's Notify about), with a sound, the badge, which accounts notify, and the buttons a notification shows (the
 * Mac's Notification buttons), and Instant new mail, Android's own. What is notified is Notifications' own work; this page keeps
 * the switches (the engine's preferences, each account's, and the buttons, kept on the device).
 */
@Composable
fun NotificationSettingsScreen(model: AppModel, state: AppState, onBack: () -> Unit) {
    val preferences = state.preferences ?: standardPreferences
    LaunchedEffect(Unit) { model.loadNotificationSettings() }
    SettingsScreen(stringResource(R.string.notifications), SheetLeading.Back, onBack) {
        GroupCard {
            ToggleRow(
                stringResource(R.string.notify_new_mail), preferences.notifications,
                { on -> model.setPreference { it.copy(notifications = on) } },
                icon = NimbraIcon.Bell, divider = false,
            )
            // The Mac's Notify about: mail a filter files away is in a folder, not the inbox.
            MenuRow(
                stringResource(R.string.notify_about),
                selection = FoldersChoice.of(preferences.notifyAllFolders),
                options = FoldersChoice.entries.map { it to stringResource(it.label) },
                onSelect = { choice -> model.setPreference { it.copy(notifyAllFolders = choice.allFolders) } },
                icon = NimbraIcon.Folder, enabled = preferences.notifications,
            )
            ToggleRow(
                stringResource(R.string.play_a_sound), preferences.notificationSound,
                { on -> model.setPreference { it.copy(notificationSound = on) } },
                icon = NimbraIcon.Bell, enabled = preferences.notifications,
            )
            ToggleRow(
                stringResource(R.string.badge_app_icon), preferences.badge,
                { on -> model.setPreference { it.copy(badge = on) } },
                icon = NimbraIcon.Inbox,
            )
            // What the number counts: mail a filter files away is in a folder, not the inbox.
            MenuRow(
                stringResource(R.string.badge_counts),
                selection = FoldersChoice.of(preferences.badgeAllFolders),
                options = FoldersChoice.entries.map { it to stringResource(it.label) },
                onSelect = { choice -> model.setPreference { it.copy(badgeAllFolders = choice.allFolders) } },
                icon = NimbraIcon.Folder,
                enabled = preferences.badge,
            )
        }
        // What notifies, as Notify about says, and what the badge counts.
        GroupFootnote(
            stringResource(
                when {
                    preferences.notifyAllFolders && preferences.badgeAllFolders -> R.string.notifications_all_folders_badge_footnote
                    preferences.notifyAllFolders -> R.string.notifications_all_folders_footnote
                    preferences.badgeAllFolders -> R.string.notifications_badge_all_folders_footnote
                    else -> R.string.notifications_footnote
                },
            ),
        )

        InstantMailGroup(model, state, enabled = preferences.notifications)

        SettingsHeader(stringResource(R.string.from_header))
        GroupCard {
            state.accounts.forEachIndexed { index, account ->
                ToggleRow(
                    account.displayName, state.notifies(account.id),
                    { on -> model.setNotifies(on, account.id) },
                    icon = NimbraIcon.Mail, divider = index > 0, enabled = preferences.notifications,
                )
            }
        }

        SettingsHeader(stringResource(R.string.notification_buttons_header))
        GroupCard {
            NotificationButton.entries.forEachIndexed { index, button ->
                ToggleRow(
                    stringResource(button.title), button in state.notifications.buttons,
                    { on -> model.setNotificationButton(button, on) },
                    icon = button.icon, divider = index > 0, enabled = preferences.notifications,
                )
            }
        }
        GroupFootnote(stringResource(R.string.notification_actions_footnote))
    }
}

/** Instant new mail, and the way to unrestricted battery use while Android may still pause it. */
@Composable
private fun InstantMailGroup(model: AppModel, state: AppState, enabled: Boolean) {
    val context = LocalContext.current
    var unrestricted by remember { mutableStateOf(context.isBatteryUnrestricted()) }
    // Changed in Android's settings, then back here.
    LifecycleResumeEffect(Unit) {
        unrestricted = context.isBatteryUnrestricted()
        onPauseOrDispose {}
    }
    val on = state.settings.instantMail
    val paused = on && enabled && !unrestricted
    GroupCard {
        ToggleRow(
            stringResource(R.string.instant_mail), on, { model.setInstantMail(it) },
            icon = NimbraIcon.Zap, divider = false, enabled = enabled,
        )
        if (paused) {
            ListRow(
                stringResource(R.string.instant_mail_battery),
                icon = NimbraIcon.Alert,
                onClick = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null)),
                    )
                },
            ) { ListRowChevron() }
        }
    }
    GroupFootnote(stringResource(if (paused) R.string.instant_mail_battery_footnote else R.string.instant_mail_footnote))
}

private fun Context.isBatteryUnrestricted() =
    getSystemService(PowerManager::class.java).isIgnoringBatteryOptimizations(packageName)
