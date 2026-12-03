package com.santimattius.basic.skeleton.ui.screens.web

import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.viewinterop.AndroidView
import androidx.web.WebFeature
import androidx.web.compose.WebSurface
import androidx.web.compose.WebViewBridge
import androidx.web.compose.retainWebContent
import com.santimattius.basic.skeleton.R
import com.santimattius.basic.skeleton.ui.component.AppBar
import com.santimattius.basic.skeleton.ui.component.AppBarIconModel

internal const val REPOSITORY_URL = "https://github.com/santimattius/android-dragon-ball"

@Composable
fun WebScreen(
    onBack: () -> Unit,
    url: String = REPOSITORY_URL,
) {
    Scaffold(
        topBar = {
            AppBar(
                title = stringResource(R.string.repository_title),
                navIcon = AppBarIconModel(
                    icon = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = stringResource(R.string.back),
                    action = onBack,
                ),
            )
        },
    ) { padding ->
        val modifier = Modifier
            .fillMaxSize()
            .padding(padding)
        // androidx.web needs a recent WebView; fall back to a plain WebView otherwise.
        if (WebFeature.isFeatureSupported(WebFeature.WEB_CONTENT) &&
            WebFeature.isFeatureSupported(WebFeature.WEB_SURFACE)
        ) {
            AndroidxWebContent(url = url, modifier = modifier)
        } else {
            LegacyWebView(url = url, modifier = modifier)
        }
    }
}

@Composable
private fun AndroidxWebContent(url: String, modifier: Modifier) {
    val content = retainWebContent()
    WebSurface(
        content = content,
        bridgeFactory = ::WebViewBridge,
        modifier = modifier,
        bridgeUpdate = { it.configureAndLoad(url) },
    )
}

@Composable
private fun LegacyWebView(url: String, modifier: Modifier) {
    AndroidView(
        modifier = modifier,
        factory = { context -> WebView(context) },
        update = { it.configureAndLoad(url) },
    )
}

private fun WebView.configureAndLoad(url: String) {
    @Suppress("SetJavaScriptEnabled") // github.com does not render without JavaScript.
    settings.javaScriptEnabled = true
    webViewClient = WebViewClient()
    // Update runs on every recomposition: only load when the target changed.
    if (this.url != url) loadUrl(url)
}
