package com.example.pawhome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.rememberNavController
import com.example.pawhome.ui.navigation.NavGraph
import com.example.pawhome.ui.theme.PawHomeTheme

class MainActivity : ComponentActivity() {
    companion object {
        lateinit var instance: MainActivity
            private set
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        instance = this
        enableEdgeToEdge()
        setContent {
            PawHomeTheme {
                val navController = rememberNavController()
                NavGraph(navController = navController)
            }
        }
    }
}