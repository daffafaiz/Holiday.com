package com.holiday.travel

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableStateOf
import com.holiday.travel.ui.HolidayApp
import com.holiday.travel.ui.theme.HolidayTheme

class MainActivity : ComponentActivity() {
    private val authCallbackUri = mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.WHITE, Color.WHITE)
        )
        super.onCreate(savedInstanceState)
        Device.createChannel(this)
        captureAuthCallback(intent)
        setContent {
            HolidayTheme {
                HolidayApp(
                    authCallback = authCallbackUri.value,
                    onAuthCallbackConsumed = {
                        intent.data = null
                        authCallbackUri.value = null
                    }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        captureAuthCallback(intent)
    }

    private fun captureAuthCallback(intent: Intent?) {
        val uri = intent?.data ?: return
        if (uri.scheme == "holiday" && uri.host == "auth-callback") {
            authCallbackUri.value = uri
        }
    }
}
