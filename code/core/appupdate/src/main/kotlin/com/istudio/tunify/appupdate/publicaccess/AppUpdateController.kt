package com.istudio.tunify.appupdate.publicaccess

import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.StateFlow

/**
 * Facade over Google Play In-App Updates.
 *
 * WHY:
 * - Encapsulates Play Core details behind a stable boundary for testability and clarity.
 * - Keeps your app module free from Play Core imports and decision logic.
 *
 * HOW:
 * - You inject this with Hilt.
 * - Call init(...) once, then checkForUpdate().
 * - Observe uiState in Compose for FLEXIBLE progress, and call completeFlexibleUpdate() when ready.
 */
interface AppUpdateController {

    /**
     * Initialize once (typically in Activity.onCreate).
     *
     * WHY:
     * - We need a lifecycle to auto-clean listeners.
     * - We need an ActivityResult launcher to start the Play update UI (Immediate/Flexible).
     *
     * HOW:
     * - Pass your Activity as the LifecycleOwner and a launcher registered for
     *   ActivityResultContracts.StartIntentSenderForResult().
     */
    fun init(
        lifecycleOwner: LifecycleOwner,
        launcher: ActivityResultLauncher<IntentSenderRequest>
    )

    /**
     * Ask Play Core for update info and decide whether to start Immediate or Flexible flow.
     *
     * WHY:
     * - Centralizes the "should we prompt now?" decision as per UpdateStrategy.
     *
     * HOW:
     * - Reads AppUpdateInfo, checks availability/priority/staleness, and calls startUpdateFlow.
     */
    fun checkForUpdate(strategy: UpdateStrategy = UpdateStrategy())

    /**
     * Resume an in-progress update if the app was backgrounded/killed and user returns.
     *
     * WHY:
     * - Play Core reports a special state when an Immediate update flow is already active.
     *
     * HOW:
     * - If DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS, re-start the flow with the launcher.
     */
    fun resumeIfNeeded()

    /**
     * Complete a FLEXIBLE update after it finished downloading.
     *
     * WHY:
     * - Play Core requires you to explicitly call completeUpdate() to install the downloaded APK.
     */
    fun completeFlexibleUpdate()

    /** Compose observes this to display a small banner for FLEXIBLE downloads. */
    val uiState: StateFlow<AppUpdateUiState>

    /** Optional explicit cleanup (lifecycle will also dispose). */
    fun dispose()
}