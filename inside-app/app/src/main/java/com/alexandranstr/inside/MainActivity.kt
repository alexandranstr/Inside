package com.alexandranstr.inside

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.alexandranstr.inside.ui.navigation.AppNavHost
import com.alexandranstr.inside.ui.theme.InsideTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as InsideApp).container
        setContent {
            InsideTheme {
                AppNavHost(isLoggedIn = container.authRepository.currentUserId != null)
            }
        }
    }
}
