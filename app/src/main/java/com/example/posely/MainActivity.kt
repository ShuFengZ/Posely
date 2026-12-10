package com.example.posely

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.posely.nav.PoselyNavHost
import com.example.posely.ui.theme.PoselyTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PoselyTheme {
                PoselyNavHost()
            }
        }
    }
}
