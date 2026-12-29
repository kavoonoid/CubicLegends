package com.example.cubiclegends

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.cubiclegends.ui.navigation.CubicLegendsNavGraph
import com.example.cubiclegends.ui.enterImmersiveMode
import com.example.cubiclegends.ui.theme.CubicLegendsTheme
import com.example.cubiclegends.ui.audio.GameAudioProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CubicLegendsTheme {
                val navController = rememberNavController()
                GameAudioProvider(navController) {
                    CubicLegendsNavGraph(navController)
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) enterImmersiveMode()
    }
}