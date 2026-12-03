package com.metabol.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.metabol.app.ui.dashboard.DashboardScreen
import com.metabol.app.ui.theme.MetabolTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Barras do sistema transparentes, com ícones claros/escuros conforme o modo do sistema.
        enableEdgeToEdge()
        setContent {
            MetabolTheme {
                DashboardScreen()
            }
        }
    }
}
