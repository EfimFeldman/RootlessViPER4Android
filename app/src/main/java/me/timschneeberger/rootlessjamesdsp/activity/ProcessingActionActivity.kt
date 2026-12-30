package me.timschneeberger.rootlessjamesdsp.activity

import android.content.Intent
import android.os.Bundle
import me.timschneeberger.rootlessjamesdsp.R
import me.timschneeberger.rootlessjamesdsp.globalfx.GlobalPower
import me.timschneeberger.rootlessjamesdsp.utils.EngineUtils
import me.timschneeberger.rootlessjamesdsp.utils.EngineUtils.toggleEnginePower
import me.timschneeberger.rootlessjamesdsp.utils.extensions.ContextExtensions.toast
import me.timschneeberger.rootlessjamesdsp.utils.isRootless
import timber.log.Timber

/**
 * Transparent trampoline activity for static Android app shortcuts
 * (compatible with Samsung Modes & Routines and other automation launchers).
 */
class ProcessingActionActivity : BaseActivity() {
    override val disableAppTheme: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        when (intent?.action) {
            ACTION_ENABLE_PROCESSING -> {
                Timber.i("Shortcut action: enable processing")
                if (EngineUtils.isEnginePowered()) {
                    toast(getString(R.string.shortcut_processing_already_enabled_toast))
                } else {
                    toggleEnginePower(true) { launch ->
                        startActivity(
                            launch.addFlags(
                                Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS or Intent.FLAG_ACTIVITY_NO_ANIMATION
                            )
                        )
                    }
                    toast(getString(R.string.shortcut_processing_enabled_toast))
                }
            }
            ACTION_DISABLE_PROCESSING -> {
                Timber.i("Shortcut action: disable processing")
                if (isRootless()) {
                    GlobalPower.stopRootless(this)
                } else {
                    toggleEnginePower(false)
                }
                toast(getString(R.string.shortcut_processing_disabled_toast))
            }
            else -> Timber.w("ProcessingActionActivity launched with unexpected action: ${intent?.action}")
        }

        finish()
        @Suppress("DEPRECATION")
        overridePendingTransition(0, 0)
    }

    companion object {
        const val ACTION_ENABLE_PROCESSING = "me.timschneeberger.rootlessjamesdsp.ACTION_ENABLE_PROCESSING"
        const val ACTION_DISABLE_PROCESSING = "me.timschneeberger.rootlessjamesdsp.ACTION_DISABLE_PROCESSING"
    }
}
