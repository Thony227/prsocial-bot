package com.prsocial.bot

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.card.MaterialCardView

class MainActivity : AppCompatActivity() {

    private lateinit var logView: TextView
    private lateinit var startBtn: Button
    private var isRunning = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("bot_prefs", Context.MODE_PRIVATE)
        
        val cardAuth = findViewById<MaterialCardView>(R.id.cardAuth)
        val startBtn = findViewById<Button>(R.id.startBtn)
        logView = findViewById(R.id.logView)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val speedBar = findViewById<SeekBar>(R.id.speedBar)
        val browserSpinner = findViewById<Spinner>(R.id.browserSpinner)

        // Configuration du Spinner (Navigateur)
        val browsers = arrayOf("Chrome", "Firefox", "UC Browser", "Défaut")
        val packages = arrayOf("com.android.chrome", "org.mozilla.firefox", "com.UCMobile.intl", "")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, browsers)
        browserSpinner.adapter = adapter
        browserSpinner.setSelection(prefs.getInt("browserIndex", 0))

        browserSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                prefs.edit().putInt("browserIndex", position).apply()
            }
            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Sauvegarde de la vitesse
        speedBar.progress = prefs.getInt("speed", 1)
        speedBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                prefs.edit().putInt("speed", progress).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Clic sur la carte orange
        cardAuth.setOnClickListener {
            logView.append("> Redirection vers les paramètres...\n")
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

        // Clic sur Démarrer
        startBtn.setOnClickListener {
            val service = BotAccessibilityService.instance
            if (service == null) {
                logView.append("❌ ERREUR : Autorise l'automatisation d'abord !\n")
                Toast.makeText(this, "Active le bouton orange d'abord !", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isRunning) {
                isRunning = true
                startBtn.text = "🛑 ARRÊTER LE BOT"
                startBtn.setBackgroundColor(0xFFEF4444.toInt()) // Rouge
                logView.append("✅ Bot démarré !\n")
                
                val browserPkg = packages[browserSpinner.selectedItemPosition]
                service.startBot(urlInput.text.toString(), browserPkg)
                
            } else {
                isRunning = false
                startBtn.text = "▶ 2. DÉMARRER LE BOT"
                startBtn.setBackgroundColor(0xFF22C55E.toInt()) // Vert
                logView.append("🛑 Bot arrêté.\n")
                service.stopBot()
            }
        }
    }
}
