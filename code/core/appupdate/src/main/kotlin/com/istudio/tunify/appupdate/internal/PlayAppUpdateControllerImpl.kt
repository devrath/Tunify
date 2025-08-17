package com.istudio.tunify.appupdate.internal

import android.content.Context
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.istudio.tunify.appupdate.publicaccess.AppUpdateController
import com.istudio.tunify.appupdate.publicaccess.AppUpdateUiState
import com.istudio.tunify.appupdate.publicaccess.UpdateStrategy
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Actual Play Core backed implementation.
 *
 * WHY:
 * - Keeps all Play Core usage here, away from your app UI.
 * - Easy to replace with a NoOp or Fake in tests/dev builds.
 *
 * HOW:
 * - Uses AppUpdateManager to query and start update flows.
 * - Registers an InstallStateUpdatedListener only for FLEXIBLE downloads to track progress.
 */
@Singleton
class PlayAppUpdateControllerImpl @Inject constructor(
    @ApplicationContext private val appContext: Context
) : AppUpdateController, DefaultLifecycleObserver {

    private val appUpdateManager: AppUpdateManager by lazy {
        // HOW: Factory method that binds this instance to the application context.
        AppUpdateManagerFactory.create(appContext)
    }

    private var launcher: ActivityResultLauncher<IntentSenderRequest>? = null
    private var lifecycleOwner: LifecycleOwner? = null

    private val _uiState = MutableStateFlow(AppUpdateUiState())
    override val uiState: StateFlow<AppUpdateUiState> = _uiState

    // Listener is only relevant for FLEXIBLE (download in the background).
    private val installListener = InstallStateUpdatedListener { state ->
        when (state.installStatus()) {
            InstallStatus.DOWNLOADING -> {
                val total = state.totalBytesToDownload()
                val bytes = state.bytesDownloaded()
                if (total > 0L) {
                    _uiState.value = _uiState.value.copy(
                        flexibleProgressPercent = ((bytes * 100) / total).toInt(),
                        flexibleDownloadedReady = false
                    )
                }
            }
            InstallStatus.DOWNLOADED -> {
                // Download finished — prompt UI to offer "Restart now".
                _uiState.value = _uiState.value.copy(
                    flexibleProgressPercent = 100,
                    flexibleDownloadedReady = true
                )
            }
            else -> Unit
        }
    }

    override fun init(
        lifecycleOwner: LifecycleOwner,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    ) {
        // WHY: we hold references so we can start flows and auto-dispose at onDestroy.
        this.lifecycleOwner = lifecycleOwner
        this.launcher = launcher
        lifecycleOwner.lifecycle.addObserver(this)
    }

    override fun checkForUpdate(strategy: UpdateStrategy) {
        // HOW: Ask Play Core for current update info.
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            val available = info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE
            if (!available) return@addOnSuccessListener

            // WHY: Decide flow type based on your policy knobs.
            val priority = info.updatePriority() // Set in Play Console
            val staleness = info.clientVersionStalenessDays() ?: -1

            // Immediate? Use when priority is high (disruptive but ensures update).
            if (priority >= strategy.immediateMinPriority &&
                info.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
            ) {
                // HOW: Start Immediate flow via ActivityResult launcher.
                startUpdateFlow(appUpdateType = AppUpdateType.IMMEDIATE)
                return@addOnSuccessListener
            }

            // Flexible? Use when version is stale enough; user can continue using app.
            if (staleness >= strategy.flexibleMinStalenessDays &&
                info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
            ) {
                // HOW: Register listener to report progress -> UI via StateFlow.
                appUpdateManager.registerListener(installListener)
                startUpdateFlow(appUpdateType = AppUpdateType.FLEXIBLE)
                return@addOnSuccessListener
            }

            // Else: no prompt now (you can schedule a later check).
        }
    }

    override fun resumeIfNeeded() {
        // WHY: If the app died mid Immediate update, Play Core can resume the flow.
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            if (info.updateAvailability() ==
                UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS
            ) {
                startUpdateFlow(appUpdateType = AppUpdateType.IMMEDIATE)
            }
        }
    }

    override fun completeFlexibleUpdate() {
        // HOW: Required final step to install the downloaded APK for FLEXIBLE updates.
        appUpdateManager.completeUpdate()
    }

    override fun dispose() {
        // HOW: Defensive cleanup; lifecycle will also trigger onDestroy.
        runCatching { appUpdateManager.unregisterListener(installListener) }
        launcher = null
        lifecycleOwner?.lifecycle?.removeObserver(this)
        lifecycleOwner = null
    }

    override fun onDestroy(owner: LifecycleOwner) {
        super.onDestroy(owner)
        dispose()
    }

    /**
     * Starts the update flow for the requested type by creating an IntentSender
     * under the hood and delegating it to the provided ActivityResult launcher.
     *
     * WHY:
     * - We use the KTX helper to integrate with Activity Result APIs (more modern than requestCode).
     *
     * HOW:
     * - AppUpdateOptions lets you select IMMEDIATE or FLEXIBLE.
     * - The KTX `startUpdateFlowForResult(info, launcher, options)` triggers Play UI.
     */
    private fun startUpdateFlow(@AppUpdateType appUpdateType: Int) {
        val options = AppUpdateOptions.newBuilder(appUpdateType).build()
        appUpdateManager.appUpdateInfo.addOnSuccessListener { info ->
            launcher?.let { l ->
                // KTX extension that works with ActivityResultContracts.StartIntentSenderForResult
                appUpdateManager.startUpdateFlowForResult(info, l, options)
            }
        }
    }
}
