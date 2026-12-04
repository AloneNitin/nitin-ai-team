package com.mybrows.app

import android.app.DownloadManager
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.speech.RecognizerIntent
import android.view.View
import android.webkit.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity() {

    lateinit var webView: WebView
    lateinit var urlBar: EditText
    lateinit var progressBar: ProgressBar
    lateinit var mainLayout: LinearLayout

    var isDark = false
    var isIncognito = false
    var isDesktop = false
    var tabCount = 1
    val historyList = mutableListOf<String>()
    val bookmarkList = mutableListOf<String>()
    val adBlockList = listOf("doubleclick", "ads.", "googlesyndication", "popads", "adservice")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webView)
        urlBar = findViewById(R.id.urlBar)
        progressBar = findViewById(R.id.progressBar)
        mainLayout = findViewById(R.id.mainLayout)

        setupWebView()
        loadHomePage()

        // SEARCH / GO
        findViewById<Button>(R.id.btnGo).setOnClickListener { loadUrlFromBar() }
        urlBar.setOnEditorActionListener { _, _, _ -> loadUrlFromBar(); true }

        // BACK FORWARD RELOAD
        findViewById<Button>(R.id.btnBack).setOnClickListener { if (webView.canGoBack()) webView.goBack() }
        findViewById<Button>(R.id.btnForward).setOnClickListener { if (webView.canGoForward()) webView.goForward() }
        findViewById<Button>(R.id.btnReload).setOnClickListener { webView.reload() }

        // HOME - APNA HOME PAGE
        findViewById<Button>(R.id.btnHome).setOnClickListener { loadHomePage() }

        // TABS
        findViewById<Button>(R.id.btnTabs).setOnClickListener {
            tabCount++
            Toast.makeText(this, "Nava Tab $tabCount khul gaya! Home te aa gaye", Toast.LENGTH_SHORT).show()
            loadHomePage()
        }

        // BOOKMARK
        findViewById<Button>(R.id.btnBookmark).setOnClickListener {
            val url = webView.url ?: ""
            if (!bookmarkList.contains(url)) {
                bookmarkList.add(url)
                Toast.makeText(this, "⭐ Bookmark Save Ho Gaya!", Toast.LENGTH_SHORT).show()
            } else Toast.makeText(this, "Pehla to Save hai!", Toast.LENGTH_SHORT).show()
        }

        // HISTORY
        findViewById<Button>(R.id.btnHistory).setOnClickListener { showList("History", historyList) }

        // INCOGNITO
        findViewById<Button>(R.id.btnIncognito).setOnClickListener {
            isIncognito = !isIncognito
            if (isIncognito) {
                webView.clearHistory(); webView.clearCache(true)
                Toast.makeText(this, "🕶️ Incognito ON - Hun History Save Nahi Hovegi", Toast.LENGTH_LONG).show()
                loadHomePage()
            } else Toast.makeText(this, "Incognito OFF", Toast.LENGTH_SHORT).show()
        }

        // DARK MODE
        findViewById<Button>(R.id.btnDark).setOnClickListener {
            isDark = !isDark
            if (isDark) {
                webView.settings.forceDark = WebSettings.FORCE_DARK_ON
                Toast.makeText(this, "🌙 Dark Mode ON", Toast.LENGTH_SHORT).show()
            } else {
                webView.settings.forceDark = WebSettings.FORCE_DARK_OFF
                Toast.makeText(this, "Dark Mode OFF", Toast.LENGTH_SHORT).show()
            }
        }

        // DESKTOP MODE
        findViewById<Button>(R.id.btnDesktop).setOnClickListener {
            isDesktop = !isDesktop
            if (isDesktop) {
                webView.settings.userAgentString = "Mozilla/5.0 (Windows NT 10.0; Win64; x64) Chrome/120 Safari/537.36"
                Toast.makeText(this, "💻 Desktop Mode ON", Toast.LENGTH_SHORT).show()
            } else {
                webView.settings.userAgentString = WebSettings.getDefaultUserAgent(this)
                Toast.makeText(this, "Mobile Mode", Toast.LENGTH_SHORT).show()
            }
            webView.reload()
        }

        // VOICE SEARCH
        findViewById<Button>(R.id.btnVoice).setOnClickListener {
            try {
                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
                startActivityForResult(intent, 100)
            } catch (e: Exception) { Toast.makeText(this, "Voice nahi challeya", Toast.LENGTH_SHORT).show() }
        }

        // DOWNLOADS
        findViewById<Button>(R.id.btnDownloads).setOnClickListener {
            startActivity(Intent(DownloadManager.ACTION_VIEW_DOWNLOADS))
        }
    }

    fun setupWebView() {
        val s = webView.settings
        s.javaScriptEnabled = true
        s.domStorageEnabled = true
        s.loadWithOverviewMode = true
        s.useWideViewPort = true
        s.builtInZoomControls = true
        s.displayZoomControls = false
        s.mediaPlaybackRequiresUserGesture = false

        // DOWNLOAD MANAGER
        webView.setDownloadListener { url, userAgent, contentDisposition, mimetype, contentLength ->
            val req = DownloadManager.Request(Uri.parse(url))
            req.setMimeType(mimetype)
            req.addRequestHeader("User-Agent", userAgent)
            req.setTitle(URLUtil.guessFileName(url, contentDisposition, mimetype))
            req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
            req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, URLUtil.guessFileName(url, contentDisposition, mimetype))
            val dm = getSystemService(DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(req)
            Toast.makeText(this, "⬇️ Download Shuru Ho Gayi!", Toast.LENGTH_SHORT).show()
        }

        webView.webViewClient = object : WebViewClient() {
            // AD BLOCKER
            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): WebResourceResponse? {
                val url = request?.url.toString()
                for (ad in adBlockList) {
                    if (url.contains(ad)) return WebResourceResponse("text/plain", "utf-8", null)
                }
                return super.shouldInterceptRequest(view, request)
            }
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                urlBar.setText(url)
                if (!isIncognito && url != null && !url.contains("mybrows_home")) {
                    if (!historyList.contains(url)) historyList.add(url)
                }
            }
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBar.progress = newProgress
                progressBar.visibility = if (newProgress == 100) View.GONE else View.VISIBLE
            }
        }
    }

    fun loadUrlFromBar() {
        var text = urlBar.text.toString().trim()
        if (text.isEmpty()) return
        if (!text.startsWith("http")) {
            if (text.contains(".") && !text.contains(" ")) text = "https://$text"
            else text = "https://www.google.com/search?q=" + text.replace(" ", "+")
        }
        webView.loadUrl(text)
    }

    fun loadHomePage() {
        val homeHtml = """
        <html><body style="background:#111;color:white;font-family:sans-serif;text-align:center;padding:20px">
        <h1 style="font-size:32px">🔥 MyBrows 🔥</h1>
        <p>Apna Browser - Fast + Safe + No Ads</p>
        <div style="display:flex;flex-wrap:wrap;justify-content:center;gap:12px;margin-top:20px">
        <a href="https://www.youtube.com" style="background:red;color:white;padding:15px 20px;border-radius:12px;text-decoration:none;font-size:18px">▶ YouTube</a>
        <a href="https://www.instagram.com" style="background:#E1306C;color:white;padding:15px 20px;border-radius:12px;text-decoration:none;font-size:18px">📸 Instagram</a>
        <a href="https://web.whatsapp.com" style="background:green;color:white;padding:15px 20px;border-radius:12px;text-decoration:none;font-size:18px">💬 WhatsApp</a>
        <a href="https://www.google.com" style="background:white;color:black;padding:15px 20px;border-radius:12px;text-decoration:none;font-size:18px">🔍 Google</a>
        <a href="https://music.youtube.com" style="background:#222;color:white;padding:15px 20px;border-radius:12px;text-decoration:none;font-size:18px">🎵 Songs</a>
        <a href="https://www.wikipedia.org" style="background:#555;color:white;padding:15px 20px;border-radius:12px;text-decoration:none;font-size:18px">📚 Wiki</a>
        </div>
        <p style="margin-top:30px;color:#888">Tabs: $tabCount | Bookmarks: ${bookmarkList.size} | Incognito: ${if(isIncognito) "ON" else "OFF"}</p>
        </body></html>
        """.trimIndent()
        webView.loadDataWithBaseURL("mybrows_home", homeHtml, "text/html", "UTF-8", null)
        urlBar.setText("MyBrows Home")
    }

    fun showList(title: String, list: List<String>) {
        if (list.isEmpty()) { Toast.makeText(this, "$title Khali Hai", Toast.LENGTH_SHORT).show(); return }
        AlertDialog.Builder(this).setTitle(title).setItems(list.toTypedArray()) { _, which ->
            webView.loadUrl(list[which])
        }.setPositiveButton("Band", null).show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK && data != null) {
            val result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.get(0) ?: ""
            urlBar.setText(result)
            loadUrlFromBar()
        }
    }

    override fun onBackPressed() {
        if (webView.canGoBack()) webView.goBack() else super.onBackPressed()
    }
}
