package com.holiday.travel

import android.content.Intent
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.toArgb
import com.holiday.travel.ui.theme.HolidayColors
import com.holiday.travel.ui.theme.appTheme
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
        appTheme.load(getSharedPreferences("holiday_ui", MODE_PRIVATE))
        super.onCreate(savedInstanceState)
        Device.createChannel(this)
        captureAuthCallback(intent)
        setContent {
            val colors = HolidayColors
            LaunchedEffect(colors) {
                val bar = colors.Background.toArgb()
                enableEdgeToEdge(
                    statusBarStyle = if (colors.dark) SystemBarStyle.dark(Color.TRANSPARENT)
                        else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
                    navigationBarStyle = if (colors.dark) SystemBarStyle.dark(bar)
                        else SystemBarStyle.light(Color.WHITE, Color.WHITE)
                )
            }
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
