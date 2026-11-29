package com.play4u.app.webview

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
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
                    textZoom = 100
                    builtInZoomControls = false
                    displayZoomControls = false
                    setSupportZoom(false)
                    cacheMode = WebSettings.LOAD_DEFAULT
                    mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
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

                    override fun onPageCommitVisible(view: WebView?, url: String?) {
                        super.onPageCommitVisible(view, url)
                        injectAppEnhancements(view)
                    }

                    override fun onPageFinished(view: WebView?, url: String?) {
                        super.onPageFinished(view, url)
                        if (url != null) {
                            controller.currentUrl = url
                        }
                        controller.isLoading = false
                        controller.canGoBack = view?.canGoBack() == true
                        swipeRefresh.isRefreshing = false
                        injectAppEnhancements(view)
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView?,
                        request: WebResourceRequest?
                    ): Boolean {
                        val uri = request?.url ?: return false
                        val scheme = uri.scheme?.lowercase() ?: return false
                        val host = uri.host?.lowercase() ?: ""
                        val fullUrl = uri.toString().lowercase()

                        if (scheme == "tg" ||
                            host.contains("t.me") ||
                            host.contains("telegram.me") ||
                            host.contains("telegram.org") ||
                            fullUrl.contains("telegram")
                        ) {
                            return true
                        }

                        if (scheme !in listOf("http", "https")) {
                            return try {
                                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                true
                            } catch (_: Exception) {
                                true
                            }
                        }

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
                        if (newProgress >= 50) {
                            injectAppEnhancements(view)
                        }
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
                        if (!extraUrl.isNullOrBlank()) {
                            val lower = extraUrl.lowercase()
                            if (lower.contains("t.me") || lower.contains("telegram")) {
                                return true
                            }
                            if (extraUrl.startsWith("http://") || extraUrl.startsWith("https://")) {
                                view.loadUrl(extraUrl)
                                return true
                            }
                        }
                        val tempWebView = WebView(context)
                        tempWebView.webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(v: WebView?, req: WebResourceRequest?): Boolean {
                                val targetUrl = req?.url?.toString() ?: return true
                                val lower = targetUrl.lowercase()
                                if (!lower.contains("t.me") && !lower.contains("telegram")) {
                                    view?.loadUrl(targetUrl)
                                }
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

private fun injectAppEnhancements(view: WebView?) {
    view?.evaluateJavascript(
        """
        (function() {
            var meta = document.querySelector('meta[name="viewport"]');
            if (!meta) {
                meta = document.createElement('meta');
                meta.name = 'viewport';
                document.head && document.head.appendChild(meta);
            }
            if (meta) {
                meta.content = 'width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no, viewport-fit=cover';
            }

            if (!document.getElementById('play4u-app-responsive-style') && document.head) {
                var style = document.createElement('style');
                style.id = 'play4u-app-responsive-style';
                style.textContent = `
                    html, body {
                        width: 100% !important;
                        max-width: 100vw !important;
                        overflow-x: hidden !important;
                        overscroll-behavior-y: contain;
                        -webkit-text-size-adjust: 100%;
                    }
                    *, *::before, *::after {
                        box-sizing: border-box;
                    }
                    img, video, iframe, embed, object, svg {
                        max-width: 100% !important;
                    }
                    a[href*="t.me" i],
                    a[href*="telegram.me" i],
                    a[href*="telegram.org" i],
                    a[href*="telegram" i],
                    button[aria-label*="telegram" i],
                    [class*="telegram" i],
                    [id*="telegram" i] {
                        display: none !important;
                        visibility: hidden !important;
                        pointer-events: none !important;
                    }
                `;
                document.head.appendChild(style);
            }

            function stripTelegramElements() {
                var nodes = document.querySelectorAll('a, button, [role="button"]');
                for (var i = 0; i < nodes.length; i++) {
                    var el = nodes[i];
                    var href = (el.getAttribute('href') || '').toLowerCase();
                    var label = (el.getAttribute('aria-label') || '').toLowerCase();
                    var text = (el.textContent || '').trim().toLowerCase();
                    if (
                        href.indexOf('t.me') !== -1 ||
                        href.indexOf('telegram') !== -1 ||
                        label.indexOf('telegram') !== -1 ||
                        text === 'join telegram' ||
                        text.indexOf('telegram') !== -1
                    ) {
                        el.style.setProperty('display', 'none', 'important');
                        if (el.parentNode) {
                            el.parentNode.removeChild(el);
                        }
                    }
                }
            }

            stripTelegramElements();

            if (!window.__play4uEnhancerInstalled) {
                window.__play4uEnhancerInstalled = true;
                if (document.body) {
                    var obs = new MutationObserver(function() {
                        stripTelegramElements();
                    });
                    obs.observe(document.body, { childList: true, subtree: true });
                }
                var origPush = history.pushState;
                history.pushState = function() {
                    origPush.apply(this, arguments);
                    setTimeout(stripTelegramElements, 100);
                    setTimeout(stripTelegramElements, 500);
                };
                window.addEventListener('popstate', function() {
                    setTimeout(stripTelegramElements, 100);
                });
            }
        })();
        """.trimIndent(),
        null
    )
}
