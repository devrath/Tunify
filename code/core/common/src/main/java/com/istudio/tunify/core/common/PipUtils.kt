package com.istudio.tunify.core.common

import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process

fun Context.isDevicePipCapable(): Boolean {
    return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
}

fun Context.isPipPermissionAllowed(): Boolean {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false
    val appOps = getSystemService(AppOpsManager::class.java)
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_PICTURE_IN_PICTURE, Process.myUid(), packageName
        )
    } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_PICTURE_IN_PICTURE, Process.myUid(), packageName
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}

/** Final verdict for enabling your PiP button */
fun Context.isPipAvailableNow(): Boolean {
    // Assumes you set android:supportsPictureInPicture="true" on the Activity
    return isDevicePipCapable() && isPipPermissionAllowed()
}