package com.istudio.tunify

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.istudio.tunify.core.presentation.designsystem.theme.MaterialAppTheme
import com.istudio.tunify.features.radio.presentation.main.RadioListScreen
import com.istudio.tunify.features.radio.presentation.navigation.NavigationRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install SplashScreen and set custom exit animation
        splashAnimation()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    NavigationRoot(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun splashAnimation() {
        installSplashScreen().setOnExitAnimationListener { splashViewProvider ->
            // Custom animation: scale + fade out
            val splashIcon = splashViewProvider.iconView

            splashIcon.animate()
                .scaleX(2f)
                .scaleY(2f)
                .alpha(0f)
                .setDuration(500)
                .withEndAction {
                    splashViewProvider.remove() // Must remove to continue to MainActivity content
                }.start()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MaterialAppTheme {
        NavigationRoot()
    }
}