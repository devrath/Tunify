package com.istudio.tunify.presentation

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.istudio.tunify.appupdate.publicaccess.AppUpdateController
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.features.radio.presentation.navigation.NavigationRoot
import com.istudio.tunify.appupdate.ui.UpdateBanner
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: MainActivityVM by viewModels()

    @Inject lateinit var appUpdateController: AppUpdateController

    private val updateFlowLauncher: ActivityResultLauncher<IntentSenderRequest> =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) {
            // Optional: inspect result.resultCode for analytics/telemetry if needed.
            // Immediate updates often restart the app automatically.
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        splashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1) Initialize the controller with lifecycle + launcher
        // WHY: so the controller can start Play UI and also auto-clean onDestroy.
        appUpdateController.init(this, updateFlowLauncher)

        setContent {
            TunifyAppTheme {

                // Observe small UI state for FLEXIBLE flow (progress + ready-to-restart)
                val updateUi by appUpdateController.uiState.collectAsState()

                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        // Your app content
                        NavigationRoot()

                        // Small, unobtrusive FLEXIBLE banner overlaid on top of app
                        UpdateBanner(
                            ui = updateUi,
                            onCompleteFlexible = { appUpdateController.completeFlexibleUpdate() },
                            modifier = Modifier)
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Resume an in-progress Immediate flow if the app returns mid-update.
        appUpdateController.resumeIfNeeded()
    }

    private fun splashScreen() {
        installSplashScreen().setOnExitAnimationListener { provider ->
            // Safely try to get the icon view. The getter can throw on some setups.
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
        NavigationRoot()
    }
}