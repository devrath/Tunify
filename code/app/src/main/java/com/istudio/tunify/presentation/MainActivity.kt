package com.istudio.tunify.presentation

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.istudio.tunify.appupdate.publicaccess.AppUpdateController
import com.istudio.tunify.appupdate.ui.UpdateBanner
import com.istudio.tunify.core.location.LocationPermissionRequester
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.core.presentation.ui.TunifyLocationPermissionRequired
import com.istudio.tunify.core.presentation.ui.TunifyNoConnectivity
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.navigation.NavigationRoot
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import androidx.activity.SystemBarStyle
import androidx.core.graphics.ColorUtils

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: MainActivityVM by viewModels()

    @Inject lateinit var appUpdateController: AppUpdateController
    private val locationRequester by lazy { LocationPermissionRequester(this) }

    private val updateFlowLauncher: ActivityResultLauncher<IntentSenderRequest> =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { /* optional analytics */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        splashScreen()
        super.onCreate(savedInstanceState)
        tunifyEdgeToEdge()

        // Init in-app updates
        appUpdateController.init(this, updateFlowLauncher)

        setContent {
            TunifyAppTheme {
                val updateUi by appUpdateController.uiState.collectAsState()
                val mainScreenState by viewModel.uiState

                Scaffold(
                    // Remove ALL automatic insets from Scaffold (no top padding)
                    contentWindowInsets = WindowInsets(0, 0, 0, 0)
                ) { _ /* innerPadding is 0 because we zeroed insets */ ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            // Apply ONLY bottom (and optional horizontal) nav-bar padding
                            .windowInsetsPadding(
                                WindowInsets.navigationBars.only(
                                    WindowInsetsSides.Bottom // + WindowInsetsSides.Horizontal if needed
                                )
                            )
                    ) {
                        when (val state = mainScreenState) {
                            is MainUiState.Idle,
                            is MainUiState.Loading -> TunifyLoader()
                            is MainUiState.Success -> NavigationRoot()
                            is MainUiState.Error   -> DisplayError(state)
                            is MainUiState.NoConnectivity -> TunifyNoConnectivity(
                                onRetry = { viewModel.syncData() }
                            )

                            is MainUiState.DisplayLocationPermissionScreen -> TunifyLocationPermissionRequired(
                                onOpenSettings = { locationRequester.openAppSettings() }
                            )
                        }

                        // Overlay flexible update banner
                        UpdateBanner(
                            ui = updateUi,
                            onCompleteFlexible = { appUpdateController.completeFlexibleUpdate() }
                        )
                    }
                }
            }
        }
    }

    private fun tunifyEdgeToEdge() {
        // One-liner that works pre- and post-Android 15
        val scrim = 0 // transparent; or use a subtle scrim if contrast is low
        val isDarkTheme = false // or read from your theme if you have a dark mode flag

        enableEdgeToEdge(
            statusBarStyle = if (isDarkTheme) SystemBarStyle.dark(scrim) else SystemBarStyle.light(
                scrim, /* dark icons on light bg */ ColorUtils.setAlphaComponent(0x000000, 0)
            ),
            navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(scrim) else SystemBarStyle.light(
                scrim, ColorUtils.setAlphaComponent(0x000000, 0)
            )
        )
    }

    override fun onStart() {
        super.onStart()

        locationRequester.initialCheck(
            permissionGranted = { viewModel.syncData() },
            permissionDenied = { viewModel.displayPermissionScreen() },
            continueRequest = {
                locationRequester.request { outcome ->
                    when (outcome) {
                        LocationPermissionRequester.Outcome.Granted -> {
                            viewModel.syncData()
                        }
                        LocationPermissionRequester.Outcome.Denied -> {
                            viewModel.displayPermissionScreen()
                        }
                        LocationPermissionRequester.Outcome.PermanentlyDenied -> {
                            viewModel.displayPermissionScreen()
                        }
                    }
                }
            }
        )
    }

    override fun onResume() {
        super.onResume()
        appUpdateController.resumeIfNeeded()
    }

    @Composable
    private fun DisplayError(state: MainUiState.Error) {
        TunifyErrorScreen(
            title = stringResource(id = R.string.str_something_went_wrong),
            message = state.error.userMessage,
            errorCode = state.error.code,
            details = state.error.cause?.message,
            onRetryAction = { viewModel.syncData() }
        )
    }

    private fun splashScreen() {
        installSplashScreen().setOnExitAnimationListener { provider ->
            val icon = runCatching { provider.iconView }.getOrNull()
            val target = icon ?: provider.view
            target.animate()
                .scaleX(if (icon != null) 2f else 1f)
                .scaleY(if (icon != null) 2f else 1f)
                .alpha(0f)
                .setDuration(500)
                .withEndAction { provider.remove() }
                .start()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    TunifyAppTheme {
        // In preview there’s no system bars, but NavigationRoot() is fine
        NavigationRoot()
    }
}
