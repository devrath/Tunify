package com.istudio.tunify.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.istudio.tunify.core.presentation.designsystem.theme.MaterialAppTheme
import com.istudio.tunify.features.radio.presentation.navigation.NavigationRoot
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private val viewModel: MainActivityVM by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        splashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            MaterialAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        NavigationRoot()
                    }
                }
            }
        }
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
    MaterialAppTheme {
        NavigationRoot()
    }
}