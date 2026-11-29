package com.play4u.app

import android.app.PictureInPictureParams
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.util.Rational
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.play4u.app.theme.Play4uTheme
import com.play4u.app.ui.Play4uAppScreen
import com.play4u.app.webview.Play4uWebController

class MainActivity : ComponentActivity() {

    private val webController = Play4uWebController()

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.BLACK),
            navigationBarStyle = SystemBarStyle.dark(Color.BLACK)
        )
        super.onCreate(savedInstanceState)

        val initialUrl = extractUrlFromIntent(intent) ?: Play4uWebController.HOME_URL

        setContent {
            val isFullscreen = webController.isFullscreenVideo
            LaunchedEffect(isFullscreen) {
                applyFullscreenSystemUi(isFullscreen)
            }

            Play4uTheme {
                Play4uAppScreen(
                    controller = webController,
                    startUrl = initialUrl,
                    onExitApp = { finish() }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractUrlFromIntent(intent)?.let { url ->
            webController.loadUrl(url)
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (webController.isFullscreenVideo && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            try {
                val params = PictureInPictureParams.Builder()
                    .setAspectRatio(Rational(16, 9))
                    .build()
                enterPictureInPictureMode(params)
            } catch (_: Exception) {
            }
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
    }

    private fun applyFullscreenSystemUi(fullscreen: Boolean) {
        val insetsController = WindowCompat.getInsetsController(window, window.decorView)
        if (fullscreen) {
            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        } else {
            insetsController.show(WindowInsetsCompat.Type.systemBars())
            requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    private fun extractUrlFromIntent(intent: Intent?): String? {
        val data = intent?.data ?: return null
        val host = data.host?.lowercase() ?: return null
        return if (host == "play4u.org" || host == "www.play4u.org") {
            data.toString()
        } else {
            null
        }
    }
}
