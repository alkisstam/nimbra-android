package com.riangle.nimbra

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.lifecycleScope
import com.riangle.nimbra.background.UsageCounts
import kotlinx.coroutines.launch

/** The app: counts each time it comes to the front (`UsageCounts`). */
class NimbraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        val usage = UsageCounts.live(this)
        ProcessLifecycleOwner.get().lifecycle.addObserver(
            object : DefaultLifecycleObserver {
                override fun onStart(owner: LifecycleOwner) {
                    owner.lifecycleScope.launch { usage.opened() }
                }
            },
        )
    }
}
