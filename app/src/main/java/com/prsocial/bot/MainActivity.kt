package com.prsocial.bot

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val prefs = getSharedPreferences("bot_prefs", Context.MODE_PRIVATE)
        
        val cardAuth = findViewById<com.google.android.material.card.MaterialCardView>(R.id.cardAuth)
        val settingsBtn = findViewById<Button>(R.id.settingsBtn)
        val startBtn = findViewById<Button>(R.id.startBtn)
        val logView = findViewById<TextView>(R.id.logView)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val speedBar = findViewById<SeekBar>(R.id.speedBar)
        val speedText = findViewById<TextView>(R.id.speedText)

        // Vitesse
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

        // Bouton Paramètres
        settingsBtn.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        // Bouton Autorisation
        cardAuth.setOnClickListener {
            logView.append("> Redirection vers les paramètres...\n")
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Cherchez 'PR.Social Bot' et activez-le !", Toast.LENGTH_LONG).show()
        }

        // Bouton Démarrer
        startBtn.setOnClickListener {
            val service = BotAccessibilityService.instance
            if (service == null) {
                logView.append("❌ ERREUR : L'automatisation n'est pas autorisée !\n")
                Toast.makeText(this, "Autorise d'abord l'automatisation (Bouton orange) !", Toast.LENGTH_SHORT).show()
            } else {
                if (startBtn.text.contains("DÉMARRER")) {
                    logView.append("✅ Bot démarré !\n> URL : ${urlInput.text}\n")
                    startBtn.text = "🛑 ARRÊTER LE BOT"
                    startBtn.setBackgroundColor(0xFFF44336.toInt()) // Rouge
                    service.startBot(urlInput.text.toString()) // LANCE LE VRAI BOT
                } else {
                    logView.append("🛑 Bot arrêté.\n")
                    startBtn.text = "▶ 2. DÉMARRER LE BOT"
                    startBtn.setBackgroundColor(0xFF00C853.toInt()) // Vert
                    service.stopBot()
                }
            }
        }
    }

    private fun updateSpeedText(textView: TextView, progress: Int) {
        val vitesses = arrayOf("Lente", "Normale (1x)", "Rapide", "Turbo")
        textView.text = "Vitesse d'action : ${vitesses[progress]}"
    }
}
