package com.play4u.app.webview

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Message
import android.view.View
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.FrameLayout
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun Play4uWebView(
    controller: Play4uWebController,
    initialUrl: String,
    modifier: Modifier = Modifier
) {
    AndroidView(
        modifier = modifier,
        factory = { context ->
            val swipeRefresh = SwipeRefreshLayout(context).apply {
                setColorSchemeColors(Color.parseColor("#8957F5"))
                setProgressBackgroundColorSchemeColor(Color.parseColor("#161620"))
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            }

            val webView = WebView(context).apply {
                setBackgroundColor(Color.BLACK)
                overScrollMode = View.OVER_SCROLL_NEVER
                isVerticalScrollBarEnabled = false
                isHorizontalScrollBarEnabled = false

                settings.apply {
                    javaScriptEnabled = true
                    domStorageEnabled = true
                    databaseEnabled = true
                    allowFileAccess = false
                    allowContentAccess = true
                    loadsImagesAutomatically = true
                    mediaPlaybackRequiresUserGesture = false
                    javaScriptCanOpenWindowsAutomatically = true
                    setSupportMultipleWindows(true)
                    useWideViewPort = true
                    loadWithOverviewMode = true
                    builtInZoomControls = false
                    displayZoomControls = false
                    setSupportZoom(false)
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                    // Clean modern mobile Chrome user-agent so embeds and players load natively
                    userAgentString = userAgentString.replace("; wv", "")
                }

                val currentWebView = this
                CookieManager.getInstance().apply {
                    setAcceptCookie(true)
                    setAcceptThirdPartyCookies(currentWebView, true)
                }

                setDownloadListener { url, userAgent, contentDisposition, mimeType, _ ->
                    controller.enqueueDownload(context, url, userAgent, contentDisposition, mimeType)
                }

                webViewClient = object : WebViewClient() {
                    override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                        super.onPageStarted(view, url, favicon)
                        if (url != null) {
                            controller.currentUrl = url
                        }
                        controller.isLoading = true
                        controller.hasError = false
                        controller.canGoBack = view?.canGoBack() == true
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (url != null) {
                            controller.currentUrl = url
                        }
                        controller.isLoading = false
                        controller.canGoBack = view?.canGoBack() == true
                        swipeRefresh.isRefreshing = false

                        // Inject subtle mobile app polish (smooth scroll, no horizontal overflow)
                        view?.evaluateJavascript(
                            """
                            (function() {
                                document.documentElement.style.overscrollBehaviorY = 'contain';
                                document.body.style.overflowX = 'hidden';
                            })();
                            """.trimIndent(),
                            null
                        )
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val scheme = uri.scheme?.lowercase() ?: return false
                        val host = uri.host?.lowercase() ?: ""

                        // Handle Telegram, mailto, tel, intent links externally
                        if (scheme !in listOf("http", "https")) {
                            return try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                true
                            } catch (_: Exception) {
                                true
                            }
                        }

                        if (host.contains("t.me") || host.contains("telegram.me") || host.contains("telegram.org")) {
                            return try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                true
                            } catch (_: Exception) {
                                false
                            }
                        }

                        // Keep play4u.org and embedded video stream players inside the app
                        return false
                    }

                    override fun onReceivedError(
                        view: WebView?,
                        request: WebResourceRequest?,
                        error: WebResourceError?
                    ) {
                        super.onReceivedError(view, request, error)
                        if (request?.isForMainFrame == true) {
                            controller.hasError = true
                            controller.isLoading = false
                            swipeRefresh.isRefreshing = false
                            controller.errorMessage = error?.description?.toString()
                                ?: "Unable to connect to play4u.org"
                        }
                    }
                }

                webChromeClient = object : WebChromeClient() {
                    override fun onProgressChanged(view: WebView?, newProgress: Int) {
                        controller.loadingProgress = newProgress
                        if (newProgress >= 90) {
                            controller.isLoading = false
                            swipeRefresh.isRefreshing = false
                        }
                    }

                    override fun onReceivedTitle(view: WebView?, title: String?) {
                        if (!title.isNullOrBlank()) {
                            controller.pageTitle = title
                        }
                    }

                    override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                        if (controller.customView != null) {
                            callback?.onCustomViewHidden()
                            return
                        }
                        controller.customView = view
                        controller.customViewCallback = callback
                    }

                    override fun onHideCustomView() {
                        controller.exitFullscreen()
                    }

                    override fun onCreateWindow(
                        view: WebView?,
                        isDialog: Boolean,
                        isUserGesture: Boolean,
                        resultMsg: Message?
                    ): Boolean {
                        val hitTestResult = view?.hitTestResult
                        val extraUrl = hitTestResult?.extra
                        if (!extraUrl.isNullOrBlank() && (extraUrl.startsWith("http://") || extraUrl.startsWith("https://"))) {
                            view.loadUrl(extraUrl)
                            return true
                        }
                        // Route window.open calls cleanly in-app
                        val tempWebView = WebView(context)
                        tempWebView.webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean {
                                val targetUrl = req?.url?.toString() ?: return true
                                view?.loadUrl(targetUrl)
                                tempWebView.destroy()
                                return true
                            }
                        }
                        val transport = resultMsg?.obj as? WebView.WebViewTransport
                        transport?.webView = tempWebView
                        resultMsg?.sendToTarget()
                        return true
                    }
                }

                loadUrl(initialUrl)
            }

            swipeRefresh.setOnRefreshListener {
                webView.reload()
            }

            // Disable pull-to-refresh when WebView is scrolled down or inside fullscreen video
            swipeRefresh.setOnChildScrollUpCallback { _, _ ->
                controller.isFullscreenVideo || webView.scrollY > 0
            }

            swipeRefresh.addView(
                webView,
                FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
                )
            )

            controller.webView = webView
            swipeRefresh
        },
        update = { }
    )
}
