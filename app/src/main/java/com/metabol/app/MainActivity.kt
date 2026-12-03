package com.metabol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.ui.graphics.toArgb
import com.metabol.app.ui.dashboard.DashboardScreen
import com.metabol.app.ui.theme.MetabolColors
import com.metabol.app.ui.theme.MetabolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(MetabolColors.Background.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(MetabolColors.Background.toArgb()),
        )
        setContent {
            MetabolTheme {
                DashboardScreen()
            }
        }
    }
}
