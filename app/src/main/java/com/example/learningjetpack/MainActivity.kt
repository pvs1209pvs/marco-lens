package com.example.learningjetpack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import android.graphics.Color
import com.example.learningjetpack.ui.theme.LearningjetpackTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                Color.TRANSPARENT, // Light mode background (ignored on Android 15+)
                Color.TRANSPARENT  // Dark mode background (ignored on Android 15+)
            )
        )
        setContent {
            LearningjetpackTheme {
                AppRoot()
            }
        }
    }
}


