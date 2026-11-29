package com.play4u.app.ui

import android.content.Intent
import android.net.Uri
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.play4u.app.theme.AmoledBlack
import com.play4u.app.theme.Play4uPurple
import com.play4u.app.theme.Play4uPurpleLight
import com.play4u.app.theme.TextMuted
import com.play4u.app.webview.Play4uWebController
import com.play4u.app.webview.Play4uWebView

private enum class Play4uTab(val label: String) {
    HOME("Home"),
    LATEST("Latest"),
    SEARCH("Search"),
    MOVIES("Movies"),
    SERIES("Series")
}

@Composable
fun Play4uAppScreen(
    controller: Play4uWebController,
    startUrl: String = Play4uWebController.HOME_URL,
    onExitApp: () -> Unit
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableStateOf(Play4uTab.HOME) }

    BackHandler(enabled = true) {
        if (!controller.goBack()) {
            onExitApp()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AmoledBlack)
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = AmoledBlack,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (!controller.isFullscreenVideo) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AmoledBlack)
                            .statusBarsPadding()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (controller.canGoBack) {
                                IconButton(onClick = { controller.goBack() }) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                        contentDescription = "Back",
                                        tint = Color.White
                                    )
                                }
                            } else {
                                Spacer(modifier = Modifier.width(12.dp))
                            }

                            Text(
                                text = "PLAY",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "4U",
                                color = Play4uPurple,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Black
                            )

                            if (controller.canGoBack && controller.pageTitle.isNotBlank() && controller.pageTitle != "Play4u") {
                                Text(
                                    text = "  •  ${controller.pageTitle}",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(end = 8.dp)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }

                            IconButton(onClick = {
                                selectedTab = Play4uTab.SEARCH
                                controller.focusSearchBar()
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Search",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }

                            IconButton(onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, controller.pageTitle)
                                    putExtra(Intent.EXTRA_TEXT, controller.currentUrl)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share via"))
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Share",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(onClick = { controller.reload() }) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Reload",
                                    tint = Color.White,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        if (controller.isLoading && controller.loadingProgress in 1..95) {
                            LinearProgressIndicator(
                                progress = { controller.loadingProgress / 100f },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(2.dp),
                                color = Play4uPurple,
                                trackColor = Color(0xFF14141D)
                            )
                        } else {
                            HorizontalDivider(
                                thickness = 0.5.dp,
                                color = Color(0xFF161622)
                            )
                        }
                    }
                }
            },
            bottomBar = {
                if (!controller.isFullscreenVideo) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(AmoledBlack)
                            .navigationBarsPadding()
                    ) {
                        HorizontalDivider(
                            thickness = 0.5.dp,
                            color = Color(0xFF161622)
                        )
                        NavigationBar(
                            containerColor = AmoledBlack,
                            tonalElevation = 0.dp,
                            modifier = Modifier.height(62.dp)
                        ) {
                            val items = listOf(
                                Triple(Play4uTab.HOME, Icons.Default.Home, Play4uWebController.HOME_URL),
                                Triple(Play4uTab.LATEST, Icons.Default.Explore, Play4uWebController.LATEST_URL),
                                Triple(Play4uTab.SEARCH, Icons.Default.Search, Play4uWebController.HOME_URL),
                                Triple(Play4uTab.MOVIES, Icons.Default.Movie, Play4uWebController.MOVIES_URL),
                                Triple(Play4uTab.SERIES, Icons.Default.Tv, Play4uWebController.SERIES_URL)
                            )

                            items.forEach { (tab, icon, targetUrl) ->
                                NavigationBarItem(
                                    selected = selectedTab == tab,
                                    onClick = {
                                        selectedTab = tab
                                        if (tab == Play4uTab.SEARCH) {
                                            if (!controller.currentUrl.startsWith(Play4uWebController.HOME_URL)) {
                                                controller.loadUrl(Play4uWebController.HOME_URL)
                                            }
                                            controller.focusSearchBar()
                                        } else {
                                            controller.loadUrl(targetUrl)
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = tab.label,
                                            modifier = Modifier.size(21.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = Play4uPurple,
                                        selectedTextColor = Play4uPurpleLight,
                                        unselectedIconColor = TextMuted,
                                        unselectedTextColor = TextMuted,
                                        indicatorColor = Color(0xFF1C1430)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(AmoledBlack)
                    .padding(innerPadding)
            ) {
                Play4uWebView(
                    controller = controller,
                    initialUrl = startUrl,
                    modifier = Modifier.fillMaxSize()
                )

                AnimatedVisibility(
                    visible = controller.hasError,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AmoledBlack)
                            .padding(28.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = "Offline",
                                tint = Play4uPurple,
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Connection interrupted",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = controller.errorMessage.ifBlank {
                                    "Check your internet connection and retry loading play4u.org."
                                },
                                color = TextMuted,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(22.dp))
                            Button(
                                onClick = { controller.reload() },
                                colors = ButtonDefaults.buttonColors(containerColor = Play4uPurple),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Try again", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Fullscreen HTML5 Video Overlay
        controller.customView?.let { videoView ->
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black),
                factory = { ctx ->
                    (videoView.parent as? ViewGroup)?.removeView(videoView)
                    FrameLayout(ctx).apply {
                        setBackgroundColor(android.graphics.Color.BLACK)
                        addView(
                            videoView,
                            FrameLayout.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT
                            )
                        )
                    }
                }
            )
        }
    }
}
