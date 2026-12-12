package com.prsocial.bot

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val urlInput = findViewById<EditText>(R.id.urlInput)
        val startBtn = findViewById<Button>(R.id.startBtn)
        val logView = findViewById<TextView>(R.id.logView)
        val webView = findViewById<WebView>(R.id.webView)

        // Configuration du navigateur intégré
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webViewClient = WebViewClient()

        var isRunning = false

        startBtn.setOnClickListener {
            if (!isRunning) {
                val url = urlInput.text.toString()
                logView.append("\nLancement du bot sur : $url\n")
                webView.loadUrl(url)
                startBtn.text = "Arrêter le Bot"
                isRunning = true
                Toast.makeText(this, "Bot démarré !", Toast.LENGTH_SHORT).show()
            } else {
                logView.append("Arrêt du bot.\n")
                startBtn.text = "Démarrer le Bot"
                isRunning = false
            }
        }
    }
}
