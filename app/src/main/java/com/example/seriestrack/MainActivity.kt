package com.example.seriestrack

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.seriestrack.ui.list.ShowListScreen
import com.example.seriestrack.ui.theme.SeriesTrackTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SeriesTrackTheme {
                // Temporary until the navigation graph replaces it with AppNavHost().
                ShowListScreen(onShowClick = {})
            }
        }
    }
}
