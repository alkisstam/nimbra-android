package com.riangle.nimbra.background

import android.content.Context
import com.riangle.nimbra.engine.SharedEngine
import com.riangle.nimbra.model.AppModel
import com.riangle.nimbra.model.Upkeep
import java.lang.ref.WeakReference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * The model background work runs on (iOS has one `AppModel` for both): the one on screen, so
 * what a refresh or an answer changes shows at once, else one of its own over the shared
 * engine, with the same notifications and cursors.
 */
object BackgroundModel {
    @Volatile private var front: WeakReference<AppModel>? = null

    /** The one made for background work, until the app comes to the front and may change what it read. */
    private var own: AppModel? = null

    /** The activity's model, while it lives; null when it goes. */
    fun inFront(model: AppModel?) {
        front = model?.let(::WeakReference)
        own = null
    }

    /** The model on screen, or one over the shared engine. Call it and its work on the main thread. */
    fun of(context: Context): AppModel {
        (front?.get() ?: own)?.let { return it }
        val app = context.applicationContext
        return AppModel(
            open = { SharedEngine.host(app) },
            scope = CoroutineScope(SupervisorJob() + Dispatchers.Main),
            upkeep = Upkeep.live(app),
        ).also { own = it }
    }
}
