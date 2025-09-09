package com.istudio.tunify.core.location

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.LocationManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.MainThread
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

class LocationPermissionRequester(
    activity: ComponentActivity
) : DefaultLifecycleObserver {

    sealed interface Outcome {
        data object Granted : Outcome
        data object Denied : Outcome                 // denied (not permanent)
        data object PermanentlyDenied : Outcome      // “Don’t ask again”
    }

    // Strong reference cleared in onDestroy
    private var activity: ComponentActivity? = activity

    // Foreground location
    private val foregroundPerms = arrayOf(
        Manifest.permission.ACCESS_COARSE_LOCATION,
        Manifest.permission.ACCESS_FINE_LOCATION
    )

    private var hasRequestedOnce = false
    private var callback: ((Outcome) -> Unit)? = null

    // Lifecycle-scoped launcher
    private val launcher = activity.registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val act = activity ?: return@registerForActivityResult

        val anyGranted = foregroundPerms.any { result[it] == true }
        if (anyGranted) {
            callback?.invoke(Outcome.Granted)
            return@registerForActivityResult
        }

        val permanentlyDenied = foregroundPerms.any { p ->
            !isGranted(p) && !ActivityCompat.shouldShowRequestPermissionRationale(act, p)
        }

        callback?.invoke(
            if (permanentlyDenied && hasRequestedOnce) Outcome.PermanentlyDenied
            else Outcome.Denied
        )
    }

    init {
        activity.lifecycle.addObserver(this)
    }

    override fun onDestroy(owner: LifecycleOwner) {
        callback = null
        hasRequestedOnce = false
        activity?.lifecycle?.removeObserver(this)
        activity = null
    }

    /** Request COARSE/FINE while app is in foreground. */
    @MainThread
    fun request(onResult: (Outcome) -> Unit) {
        val act = activity ?: run {
            onResult(Outcome.Denied)
            return
        }

        callback = onResult

        if (isForegroundGranted()) {
            onResult(Outcome.Granted)
            return
        }

        hasRequestedOnce = true
        launcher.launch(foregroundPerms)
    }

    /** True if either COARSE or FINE is granted. */
    @MainThread
    fun isForegroundGranted(): Boolean {
        return foregroundPerms.any { isGranted(it) }
    }

    /** True only after at least one request and user tapped “Don’t ask again”. */
    @MainThread
    fun isForegroundPermanentlyDenied(): Boolean {
        val act = activity ?: return false
        val anyPermanentlyDenied = foregroundPerms.any { p ->
            !isGranted(p) && !ActivityCompat.shouldShowRequestPermissionRationale(act, p)
        }
        return hasRequestedOnce && anyPermanentlyDenied
    }

    /** Mirrors your calendar API: quick gate before prompting. */
    fun initialCheck(
        permissionGranted: () -> Unit = {},
        permissionDenied: () -> Unit = {},
        continueRequest: () -> Unit = {}
    ) {
        when {
            isForegroundGranted() -> permissionGranted()
            isForegroundPermanentlyDenied() -> permissionDenied()
            else -> continueRequest()
        }
    }

    /** Open app settings so user can manually enable the permission. */
    fun openAppSettings() {
        val ctx = activity ?: return
        val intent = Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", ctx.packageName, null)
        ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        ctx.startActivity(intent)
    }

    /** Open system Location settings (to turn GPS/Network providers on). */
    fun openLocationServicesSettings() {
        activity?.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
    }

    /** Are device location services enabled (independent of runtime perms)? */
    fun isLocationServicesEnabled(): Boolean {
        val ctx = activity ?: return false
        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return false
        return lm.isProviderEnabled(LocationManager.GPS_PROVIDER) ||
                lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    private fun isGranted(permission: String): Boolean {
        val ctx = activity ?: return false
        return ContextCompat.checkSelfPermission(ctx, permission) ==
                PackageManager.PERMISSION_GRANTED
    }
}
