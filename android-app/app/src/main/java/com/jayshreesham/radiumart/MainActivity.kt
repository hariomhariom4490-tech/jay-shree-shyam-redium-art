package com.jayshreesham.radiumart

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.view.WindowCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.MobileAds

class MainActivity : Activity() {
    private lateinit var webView: WebView
    private var adView: AdView? = null
    private lateinit var splashImage: ImageView
    private val mainHandler = Handler(Looper.getMainLooper())

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Draw edge-to-edge, then apply the real system-bar insets to the app root.
        // This explicitly keeps the WebView and splash below the phone status bar.
        WindowCompat.setDecorFitsSystemWindows(window, false)
        window.statusBarColor = android.graphics.Color.BLACK

        val root = FrameLayout(this).apply {
            setBackgroundColor(android.graphics.Color.BLACK)
        }
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(0, bars.top, 0, bars.bottom)
            insets
        }

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.WHITE)
        }

        webView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.loadsImagesAutomatically = true
            addJavascriptInterface(object {
                @JavascriptInterface
                fun getVersionCode(): Int {
                    @Suppress("DEPRECATION")
                    return packageManager.getPackageInfo(packageName, 0).versionCode
                }
            }, "AndroidApp")
            webViewClient = object : WebViewClient() {
                override fun shouldOverrideUrlLoading(view: WebView?, request: android.webkit.WebResourceRequest?): Boolean {
                    val uri = request?.url ?: return false
                    val scheme = uri.scheme ?: return false
                    if (scheme == "http" || scheme == "https") {
                        val host = uri.host.orEmpty()
                        if (host != "hariomhariom4490-tech.github.io") {
                            startActivity(Intent(Intent.ACTION_VIEW, uri))
                            return true
                        }
                    }
                    return false
                }

                override fun onPageFinished(view: WebView?, url: String?) {
                    super.onPageFinished(view, url)
                    hideSplash()
                }
            }
            webChromeClient = WebChromeClient()
            loadUrl("https://hariomhariom4490-tech.github.io/jay-shree-shyam-redium-art/")
        }
        content.addView(webView, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        ))
        root.addView(content, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))

        splashImage = ImageView(this).apply {
            setImageResource(com.jayshreesham.radiumart.R.drawable.splash_photo)
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(android.graphics.Color.BLACK)
            contentDescription = "Jai Shri Shyam"
        }
        root.addView(splashImage, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT
        ))

        setContentView(root)

        // Keep the full photo visible while the website loads, with a fallback
        // so a slow or offline connection cannot leave the splash screen stuck.
        mainHandler.postDelayed({ hideSplash() }, 8000)

        MobileAds.initialize(this) {
            runOnUiThread { addTestBanner(content) }
        }
    }

    private fun hideSplash() {
        if (::splashImage.isInitialized && splashImage.visibility == View.VISIBLE) {
            splashImage.visibility = View.GONE
        }
    }

    private fun addTestBanner(root: LinearLayout) {
        if (adView != null) return
        val banner = AdView(this).apply {
            adUnitId = "ca-app-pub-3940256099942544/6300978111"
            setAdSize(AdSize.BANNER)
        }
        adView = banner
        root.addView(banner, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        ))
        banner.loadAd(AdRequest.Builder().build())
    }

    override fun onBackPressed() {
        if (::webView.isInitialized) {
            if (webView.canGoBack()) {
                webView.goBack()
            } else {
                val homeUrl = "https://hariomhariom4490-tech.github.io/jay-shree-shyam-redium-art/"
                val currentUrl = webView.url.orEmpty()
                if (currentUrl != homeUrl && currentUrl != homeUrl.removeSuffix("/")) {
                    webView.loadUrl(homeUrl)
                } else {
                    webView.evaluateJavascript("window.scrollTo({top:0,behavior:'smooth'});", null)
                }
            }
        } else {
            super.onBackPressed()
        }
    }

    override fun onPause() {
        adView?.pause()
        webView.onPause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView?.resume()
        webView.onResume()
    }

    override fun onDestroy() {
        mainHandler.removeCallbacksAndMessages(null)
        adView?.destroy()
        webView.destroy()
        super.onDestroy()
    }
}
