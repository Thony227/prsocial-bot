package com.prsocial.bot

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var logView: TextView
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val cardAuth = findViewById<MaterialCardView>(R.id.cardAuth)
        val startBtn = findViewById<Button>(R.id.startBtn)
        logView = findViewById(R.id.logView)
        val settingsBtn = findViewById<TextView>(R.id.settingsBtn)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val browserSpinner = findViewById<Spinner>(R.id.browserSpinner)

        // Demande la permission d'afficher la bulle flottante
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Veuillez autoriser l'affichage par-dessus les autres applis", Toast.LENGTH_LONG).show()
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
        }

        // Spinner
        val browsers = arrayOf("Chrome", "Firefox", "Défaut")
        val packages = arrayOf("com.android.chrome", "org.mozilla.firefox", "")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, browsers)
        browserSpinner.adapter = adapter

        settingsBtn.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        cardAuth.setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        startBtn.setOnClickListener {
            val service = BotAccessibilityService.instance
            if (service == null) {
                logView.append("❌ Autorise l'automatisation d'abord !\n")
                return@setOnClickListener
            }

            if (!isRunning) {
                isRunning = true
                startBtn.text = "🛑 ARRÊTER LE BOT"
                startBtn.setBackgroundColor(0xFFEF4444.toInt())
                logView.append("✅ Bot prêt !\n> Ouvrez PR.Social manuellement dans Chrome.\n")
                
                // Lancer la bulle flottante
                val intentBulle = Intent(this, FloatingWindowService::class.java)
                startService(intentBulle)
                
                service.startBot(logView)
                
                // Ouvre Chrome sur l'URL
                val browserPkg = packages[browserSpinner.selectedItemPosition]
                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(urlInput.text.toString()))
                if (browserPkg.isNotEmpty()) intent.setPackage(browserPkg)
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                
            } else {
                isRunning = false
                startBtn.text = "▶ 2. DÉMARRER LE BOT"
                startBtn.setBackgroundColor(0xFF22C55E.toInt())
                logView.append("🛑 Bot arrêté.\n")
                service.stopBot()
                stopService(Intent(this, FloatingWindowService::class.java))
            }
        }
    }
}
