package com.example.learningjetpack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.example.learningjetpack.ui.theme.LearningjetpackTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LearningjetpackTheme {
                AppRoot()
            }
        }
    }
}


@Composable
fun DailyMetric(label: String, value: String) {
    Column {
        Text(label)
        Text(value)
    }
}