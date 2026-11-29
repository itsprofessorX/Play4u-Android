package com.play4u.app.webview

import android.app.DownloadManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Environment
import android.view.View
import android.webkit.CookieManager
import android.webkit.URLUtil
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Play4uWebController {
    companion object {
        const val HOME_URL = "https://play4u.org/"
        const val MOVIES_URL = "https://play4u.org/?type=movie"
        const val SERIES_URL = "https://play4u.org/?type=tv"
        const val LATEST_URL = "https://play4u.org/?sort=latest"
    }

    var webView: WebView? = null
    var currentUrl by mutableStateOf(HOME_URL)
    var pageTitle by mutableStateOf("Play4u")
    var loadingProgress by mutableIntStateOf(0)
    var isLoading by mutableStateOf(true)
    var canGoBack by mutableStateOf(false)
    var hasError by mutableStateOf(false)
    var errorMessage by mutableStateOf("")

    // Fullscreen video state
    var customView by mutableStateOf<View?>(null)
    var customViewCallback by mutableStateOf<WebChromeClient.CustomViewCallback?>(null)

    val isFullscreenVideo: Boolean
        get() = customView != null

    fun loadUrl(url: String) {
        hasError = false
        webView?.loadUrl(url)
    }

    fun reload() {
        hasError = false
        webView?.reload()
    }

    fun goBack(): Boolean {
        if (isFullscreenVideo) {
            exitFullscreen()
            return true
        }
        val wv = webView ?: return false
        if (wv.canGoBack()) {
            wv.goBack()
            return true
        }
        return false
    }

    fun exitFullscreen() {
        customViewCallback?.onCustomViewHidden()
        customView = null
        customViewCallback = null
    }

    fun focusSearchBar() {
        val js = """
            (function() {
                var inputs = document.querySelectorAll('input[type="search"], input[type="text"], input[placeholder*="Search" i], input[placeholder*="search" i]');
                if (inputs.length > 0) {
                    inputs[0].scrollIntoView({ behavior: 'smooth', block: 'center' });
                    inputs[0].focus();
                    inputs[0].click();
                    return true;
                }
                var searchBtn = document.querySelector('[aria-label*="search" i], button[class*="search" i], a[href*="search" i]');
                if (searchBtn) {
                    searchBtn.click();
                    return true;
                }
                return false;
            })();
        """.trimIndent()
        webView?.evaluateJavascript(js, null)
    }

    fun enqueueDownload(context: Context, url: String, userAgent: String, contentDisposition: String, mimeType: String) {
        try {
            val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
            val request = DownloadManager.Request(Uri.parse(url)).apply {
                setMimeType(mimeType)
                val cookies = CookieManager.getInstance().getCookie(url)
                if (!cookies.isNullOrEmpty()) {
                    addRequestHeader("Cookie", cookies)
                }
                addRequestHeader("User-Agent", userAgent)
                setDescription("Downloading via Play4u")
                setTitle(fileName)
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }
            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(context, "Downloading $fileName...", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            try {
                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } catch (_: Exception) {
                Toast.makeText(context, "Unable to start download", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
