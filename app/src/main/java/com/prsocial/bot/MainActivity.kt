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
        val settingsBtn = findViewById<Button>(R.id.settingsBtn)
        val startBtn = findViewById<Button>(R.id.startBtn)
        logView = findViewById(R.id.logView)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val speedBar = findViewById<SeekBar>(R.id.speedBar)
        val speedText = findViewById<TextView>(R.id.speedText)
        val browserSpinner = findViewById<Spinner>(R.id.browserSpinner)

        // Configuration du Spinner de navigateur
        val browsers = arrayOf("Chrome", "Firefox", "UC Browser", "Navigateur par défaut")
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

        speedBar.progress = prefs.getInt("speed", 1)
        updateSpeedText(speedText, speedBar.progress)
        speedBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                updateSpeedText(speedText, progress)
                prefs.edit().putInt("speed", progress).apply()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        settingsBtn.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        cardAuth.setOnClickListener {
            logView.append("> Redirection vers les paramètres...\n")
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
        }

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
                startBtn.setBackgroundColor(0xFFFF3B30.toInt())
                logView.append("✅ Bot démarré !\n")
                
                // Démarrer le service avec l'URL et le package du navigateur choisi
                val browserPkg = packages[browserSpinner.selectedItemPosition]
                service.startBot(urlInput.text.toString(), browserPkg)
                
            } else {
                isRunning = false
                startBtn.text = "▶ LANCER LE BOT"
                startBtn.setBackgroundColor(0xFF00FF66.toInt())
                logView.append("🛑 Bot arrêté.\n")
                service.stopBot()
            }
        }
    }

    private fun updateSpeedText(textView: TextView, progress: Int) {
        val vitesses = arrayOf("Lente", "Normale", "Rapide", "Turbo")
        textView.text = "Vitesse : ${vitesses[progress]}"
    }
}
