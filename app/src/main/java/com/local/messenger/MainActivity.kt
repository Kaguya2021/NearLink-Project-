package com.local.messenger

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.local.messenger.core.designsystem.theme.LocalColors
import com.local.messenger.core.designsystem.theme.LocalTheme
import com.local.messenger.core.navigation.LocalNavHost
import com.local.messenger.domain.model.ThemeMode
import com.local.messenger.feature.settings.SettingsViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)

        val app = application as LocalApplication

        setContent {
            val settingsViewModel: SettingsViewModel = viewModel(
                factory = SettingsViewModel.Factory(app.settingsStorage, app.mediaStorage),
            )
            val appSettings by settingsViewModel.settings.collectAsStateWithLifecycle()
            val isLight = appSettings.themeMode == ThemeMode.LIGHT

            SideEffect {
                val controller = WindowCompat.getInsetsController(window, window.decorView)
                controller.isAppearanceLightStatusBars = isLight
                controller.isAppearanceLightNavigationBars = isLight
            }

            LocalTheme(
                themeMode = appSettings.themeMode,
                accentColor = appSettings.accentColor,
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = LocalColors.Background,
                ) {
                    LocalNavHost(settingsViewModel = settingsViewModel)
                }
            }
        }
    }
}
