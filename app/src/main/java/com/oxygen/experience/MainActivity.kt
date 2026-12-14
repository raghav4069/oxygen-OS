package com.oxygen.experience

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.oxygen.experience.ui.home.HomeScreen
import com.oxygen.experience.ui.theme.OxygenExperienceTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            OxygenExperienceTheme {
                HomeScreen(modifier = Modifier.fillMaxSize())
            }
        }
    }

    // A launcher must never let the back button close it.
    override fun onBackPressed() {
        // Intentionally does nothing — mirrors stock launcher behaviour.
    }
}
