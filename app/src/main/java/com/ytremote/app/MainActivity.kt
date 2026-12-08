package com.ytremote.app

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView
    private val baseUrl = "http://192.168.1.65:5000"

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        webView = WebView(this).apply {
            setBackgroundColor(Color.parseColor("#141414"))
            webViewClient = WebViewClient()
            webChromeClient = WebChromeClient()
            settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                loadWithOverviewMode = true
                useWideViewPort = true
                cacheMode = WebSettings.LOAD_NO_CACHE
                mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            }
        }
        setContentView(webView)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.canGoBack()) {
                    webView.goBack()
                } else {
                    finish()
                }
            }
        })

        openIntentTarget(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        openIntentTarget(intent)
    }

    private fun extractUrl(rawText: String?): String? {
        if (rawText.isNullOrBlank()) return null
        val urlRegex = Regex("""https?://\S+""")
        val found = urlRegex.find(rawText)?.value ?: rawText.trim()
        return found.trimEnd('.', ',', ')', ']', '>')
    }

    private fun openIntentTarget(intent: Intent?) {
        val rawShared = if (intent?.action == Intent.ACTION_SEND && intent.type?.startsWith("text/") == true) {
            intent.getStringExtra(Intent.EXTRA_TEXT) ?: intent.getCharSequenceExtra(Intent.EXTRA_TEXT)?.toString()
        } else {
            null
        }

        val extractedUrl = extractUrl(rawShared)
        if (!extractedUrl.isNullOrBlank()) {
            val encoded = Uri.encode(extractedUrl)
            webView.loadUrl("$baseUrl/?url=$encoded")
        } else if (webView.url.isNullOrBlank()) {
            webView.loadUrl(baseUrl)
        }
    }
}
