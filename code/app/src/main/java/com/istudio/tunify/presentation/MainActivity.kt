package com.istudio.tunify.presentation

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.app.PictureInPictureParams
import android.app.RemoteAction
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.res.Configuration
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.graphics.ColorUtils
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import androidx.media3.common.util.UnstableApi
import com.istudio.tunify.BuildConfig
import com.istudio.tunify.appupdate.publicaccess.AppUpdateController
import com.istudio.tunify.appupdate.publicaccess.UpdateStrategy
import com.istudio.tunify.appupdate.ui.UpdateBanner
import com.istudio.tunify.core.common.TunifyConstants.PIP_ACTION__PLAY_PAUSE
import com.istudio.tunify.core.common.isPipAvailableNow
import com.istudio.tunify.core.location.LocationPermissionRequester
import com.istudio.tunify.core.presentation.designsystem.theme.TunifyAppTheme
import com.istudio.tunify.core.presentation.ui.TunifyErrorScreen
import com.istudio.tunify.core.presentation.ui.TunifyLoader
import com.istudio.tunify.core.presentation.ui.TunifyLocationPermissionRequired
import com.istudio.tunify.core.presentation.ui.TunifyNoConnectivity
import com.istudio.tunify.features.radio.R
import com.istudio.tunify.features.radio.presentation.navigation.NavigationRoot
import com.istudio.tunify.features.radio.presentation.screens.player.PlayerViewModel
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@UnstableApi
@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@AndroidEntryPoint
class MainActivity : AppCompatActivity() {

    private val viewModel: MainActivityVM by viewModels()
    private val playerViewModel: PlayerViewModel by viewModels()

    @Inject lateinit var appUpdateController: AppUpdateController
    private val locationRequester by lazy { LocationPermissionRequester(this) }

    private val updateFlowLauncher: ActivityResultLauncher<IntentSenderRequest> =
        registerForActivityResult(ActivityResultContracts.StartIntentSenderForResult()) { /* optional analytics */ }

    private val isInPipMode = mutableStateOf(false)

    private val pipActionReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            when (intent?.action) {
                PIP_ACTION__PLAY_PAUSE -> {
                    playerViewModel.onPlayPauseToggle()
                    // Update PiP actions after the state changes with a small delay
                    Handler(Looper.getMainLooper()).postDelayed({
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                            updatePipActions()
                        }
                    }, 100) // Small delay to ensure state is updated
                }
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    override fun onCreate(savedInstanceState: Bundle?) {
        splashScreen()
        super.onCreate(savedInstanceState)
        tunifyEdgeToEdge()
        listenToPlayerStates()
        registerPipBroadcast()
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
                            is MainUiState.Success -> {
                                NavigationRoot(
                                    isInPipMode = isInPipMode.value,
                                    pipSupported = isPipAvailableNow(),
                                    onPipClick = { enterPiPAndSyncFlag() }
                                )
                            }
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

    override fun onStart() {
        super.onStart()
        initOnStart()
    }

    override fun onResume() {
        super.onResume()
        appUpdateController.resumeIfNeeded()
        onResumePipAction()
    }

    // Your trigger (works for <31)
    @SuppressLint("MissingSuperCall")
    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        enterPiPAndSyncFlag()
    }

    override fun onStop() {
        super.onStop()
        onStopPipAction()
    }

    override fun onDestroy() {
        super.onDestroy()
        // Unregister receiver
        unregisterReceiver(pipActionReceiver)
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

    private fun tunifyEdgeToEdge() {
        // One-liner that works pre- and post-Android 15
        val scrim = 0 // transparent; or use a subtle scrim if contrast is low
        val isDarkTheme = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
                Configuration.UI_MODE_NIGHT_YES

        enableEdgeToEdge(
            statusBarStyle = if (isDarkTheme) SystemBarStyle.dark(scrim) else SystemBarStyle.light(
                scrim, /* dark icons on light bg */ ColorUtils.setAlphaComponent(0x000000, 0)
            ),
            navigationBarStyle = if (isDarkTheme) SystemBarStyle.dark(scrim) else SystemBarStyle.light(
                scrim, ColorUtils.setAlphaComponent(0x000000, 0)
            )
        )
    }

    private fun initOnStart() {

        updateCheck()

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

    private fun updateCheck() {
        val strategy = if (BuildConfig.DEBUG) {
            UpdateStrategy(immediateMinPriority = 0, flexibleMinStalenessDays = 0)
        } else {
            UpdateStrategy(immediateMinPriority = 4, flexibleMinStalenessDays = 5)
        }
        appUpdateController.checkForUpdate(strategy)
    }

    private fun listenToPlayerStates() {
        lifecycleScope.launch {
            playerViewModel.uiState.collect {
                observePipState()
            }
        }
    }

    // <------------------------------------- PIP-Setup ------------------------------------------->
    private fun observePipState() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && isInPictureInPictureMode) {
            updatePipActions()
        }
    }

    private fun enterPiPAndSyncFlag() {
        val isPlaying = playerViewModel.uiState.value.isPlaying

        if ((Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) && (isPlaying)) {
            isInPipMode.value = isInPictureInPictureMode
            val params = PictureInPictureParams.Builder()
                .setActions(getPipActions(playerViewModel.uiState.value.isPlaying))
                .build()
            val entered = enterPictureInPictureMode(params)

            // Fallback: some devices delay or skip the callback—sync immediately
            if (entered) {
                // Post to next frame so the system updates state first
                Handler(Looper.getMainLooper()).post {
                    isInPipMode.value = isInPictureInPictureMode
                }
            }
        }
    }

    private fun onResumePipAction() {
        val isPlaying = playerViewModel.uiState.value.isPlaying
        if(isPlaying){
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                isInPipMode.value = isInPictureInPictureMode
            } else {
                isInPipMode.value = false
            }
        }
    }

    private fun onStopPipAction() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // When entering PiP, Activity usually doesn't stop, but some OEMs do.
            if (isInPictureInPictureMode) isInPipMode.value = true
        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun getPipActions(playing: Boolean): List<RemoteAction> {
        val actions = mutableListOf<RemoteAction>()

        // <-------- Action-1 ------------->
        // Single toggle action - shows pause icon when playing, play icon when paused
        val toggleIntent = Intent(PIP_ACTION__PLAY_PAUSE).apply {
            setPackage(packageName)
        }
        val togglePendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            toggleIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // CORRECTED: Show pause icon when playing, play icon when paused
        val icon = if (playing) {
            Icon.createWithResource(this, android.R.drawable.ic_media_pause)
        } else {
            Icon.createWithResource(this, android.R.drawable.ic_media_play)
        }

        val label = if (playing) "Pause" else "Play"
        val description = if (playing) "Pause playback" else "Play playback"

        val toggleAction = RemoteAction(
            icon,
            label,
            description,
            togglePendingIntent
        )
        // <-------- Action-1 ------------->

        actions.add(toggleAction)

        return actions
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun updatePipActions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && isInPictureInPictureMode) {
            val params = PictureInPictureParams.Builder()
                .setActions(getPipActions(playerViewModel.uiState.value.isPlaying))
                .build()
            setPictureInPictureParams(params)
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    private fun registerPipBroadcast() {
        val pipBroadcastFilter = IntentFilter().apply { addAction(PIP_ACTION__PLAY_PAUSE) }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // For Android 13+ (API 33+)
            registerReceiver(pipActionReceiver, pipBroadcastFilter, RECEIVER_NOT_EXPORTED)
        } else {
            // For older versions
            registerReceiver(pipActionReceiver, pipBroadcastFilter)
        }
    }
    // <------------------------------------- PIP-Setup ------------------------------------------->
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    TunifyAppTheme {
        // In preview, there are no system bars, but NavigationRoot() is fine
        NavigationRoot(
            isInPipMode = false,
            pipSupported = true,
            onPipClick = {}
        )
    }
}