package com.istudio.tunify.core.location.services.permission

import android.app.Activity

interface PermissionHandlerService {
    fun isPermissionGranted(): Boolean
    fun shouldShowRationale(activity: Activity): Boolean
    fun isPermanentlyDenied(activity: Activity): Boolean
}