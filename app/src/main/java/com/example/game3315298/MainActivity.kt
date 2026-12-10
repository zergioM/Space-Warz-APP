package com.example.game3315298

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.game3315298.ui.GameScreen
import com.example.game3315298.ui.theme.Game3315298Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Game3315298Theme {
                GameScreen()
            }
        }
    }
}