package com.truelockmc.streambert

import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.webkit.MimeTypeMap
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity
import androidx.webkit.WebViewAssetLoader

/**
 * Single Activity: loads the bundled React frontend from assets through
 * WebViewAssetLoader at the fixed origin https://appassets.androidplatform.net/
 * (no file://, no localhost server for the UI).
 *
 * Stage 1 scope: launch, render, survive rotation without reload, back
 * button, JS bridge, crash guard. Popup/redirect policy arrives Stage 4.
 */
class MainActivity : AppCompatActivity() {
    private lateinit var webView: WebView

    /** Serves bundled frontend files (assets/frontend/) for the fixed origin. */
    private val assetHandler =
        WebViewAssetLoader.PathHandler { uri -> serveAsset(uri) }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CrashGuard.install(this)

        webView = WebView(this)
        setContentView(webView)

        webView.addJavascriptInterface(AndroidBridge(this), "AndroidBridge")

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
        }
        WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)

        val assetLoader = WebViewAssetLoader.Builder()
            .addPathHandler("/", assetHandler)
            .build()

        webView.webViewClient = object : WebViewClient() {
            override fun shouldInterceptRequest(
                view: WebView?,
                request: WebResourceRequest?
            ): WebResourceResponse? =
                request?.url?.let { assetLoader.shouldInterceptRequest(it) }

            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean = false // Stage 4 adds popup/redirect policy here
        }

        webView.loadUrl("https://appassets.androidplatform.net/index.html")
    }

    private fun serveAsset(uri: Uri): WebResourceResponse? {
        val path = uri.path?.trimStart('/') ?: return null
        if (path.isEmpty()) return assetResponse("index.html")
        // extensionless paths fall back to index.html (SPA), missing files → null
        return assetResponse(path) ?: if (!path.contains('.')) assetResponse("index.html") else null
    }

    private fun assetResponse(assetPath: String): WebResourceResponse? = try {
        val stream = assets.open("frontend/$assetPath")
        val ext = assetPath.substringAfterLast('.', "").lowercase()
        val mime = MimeTypeMap.getSingleton().getMimeTypeFromExtension(ext)
            ?: if (ext.isEmpty() || ext == "html") "text/html" else "application/octet-stream"
        val encoding =
            if (mime.startsWith("text/") || mime.contains("javascript") || mime.contains("json"))
                "UTF-8" else ""
        WebResourceResponse(mime, encoding, stream)
    } catch (_: Exception) {
        null
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) webView.goBack()
        else super.onBackPressed()
    }
}
