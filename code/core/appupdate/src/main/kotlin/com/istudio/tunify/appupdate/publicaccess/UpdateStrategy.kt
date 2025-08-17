package com.istudio.tunify.appupdate.publicaccess

/**
 * Policy knobs that let your app decide WHEN to show Immediate vs Flexible updates.
 *
 * WHY:
 * - Google Play console lets you assign "priority" to releases (0..5).
 * - "Staleness days" tells how old the user’s installed version is.
 * - We map these to a simple decision: high priority -> Immediate, stale enough -> Flexible.
 *
 * HOW:
 * - The controller reads these values from AppUpdateInfo (provided by Play Core),
 *   then compares against these thresholds.
 */
data class UpdateStrategy(
    /** Use immediate update if Play release priority >= this value. */
    val immediateMinPriority: Int = 4,

    /** Use flexible update if installed version staleness (days) >= this value. */
    val flexibleMinStalenessDays: Int = 3
)

