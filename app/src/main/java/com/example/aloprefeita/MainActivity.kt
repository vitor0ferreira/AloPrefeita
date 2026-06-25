package com.example.aloprefeita

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import dagger.hilt.android.AndroidEntryPoint
import com.example.aloprefeita.ui.AloPrefeitaNavigation
import com.example.aloprefeita.ui.theme.AloPrefeitaTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AloPrefeitaTheme {
                AloPrefeitaNavigation()
            }
        }
    }
}