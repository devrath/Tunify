package com.istudio.tunify.appupdate.publicaccess

/**
 * UI-facing state for FLEXIBLE updates.
 *
 * WHY:
 * - Immediate updates block the app and usually auto-restart; no UI is needed from you.
 * - Flexible updates happen in the background; you should show progress and a "Restart" CTA.
 *
 * HOW:
 * - The controller emits this state via a StateFlow.
 * - Your Compose UI simply observes the flow and renders a small banner.
 */
data class AppUpdateUiState(
    /** 0..100 during download; null when not downloading. */
    val flexibleProgressPercent: Int? = null,

    /** true when the flexible update has finished downloading and is ready to install. */
    val flexibleDownloadedReady: Boolean = false
)
