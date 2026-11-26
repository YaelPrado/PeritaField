package com.personal.peritafield

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.personal.peritafield.core.navigation.MainAppScreen
import com.personal.peritafield.ui.theme.PeritaFieldTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PeritaFieldTheme {
                MainAppScreen()
            }
        }
    }
}
