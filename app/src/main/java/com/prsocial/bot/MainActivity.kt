package com.prsocial.bot

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.SeekBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val authBtn = findViewById<Button>(R.id.authBtn)
        val startBtn = findViewById<Button>(R.id.startBtn)
        val logView = findViewById<TextView>(R.id.logView)
        val urlInput = findViewById<EditText>(R.id.urlInput)
        val speedBar = findViewById<SeekBar>(R.id.speedBar)
        val speedText = findViewById<TextView>(R.id.speedText)

        // Gérer la vitesse (1 = Lent, 2 = Normal, 3 = Rapide)
        speedBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                val vitesses = arrayOf("Lente", "Normale", "Rapide")
                speedText.text = "Vitesse d'action : ${vitesses[progress]}"
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Bouton pour ouvrir les paramètres d'accessibilité
        authBtn.setOnClickListener {
            logView.append("Redirection vers les paramètres...\n")
            val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
            startActivity(intent)
            Toast.makeText(this, "Cherchez 'PRSocial Bot' et activez-le !", Toast.LENGTH_LONG).show()
        }

        // Bouton Démarrer
        startBtn.setOnClickListener {
            val service = BotAccessibilityService.instance
            if (service == null) {
                logView.append("❌ ERREUR : L'automatisation n'est pas autorisée !\nClique sur le bouton orange.\n")
                Toast.makeText(this, "Autorise d'abord l'automatisation !", Toast.LENGTH_SHORT).show()
            } else {
                if (startBtn.text == "2. Démarrer le Bot") {
                    logView.append("✅ Bot démarré !\nURL : ${urlInput.text}\n")
                    startBtn.text = "Arrêter le Bot"
                    startBtn.setBackgroundColor(0xFFF44336.toInt()) // Rouge
                } else {
                    logView.append("🛑 Bot arrêté.\n")
                    startBtn.text = "2. Démarrer le Bot"
                    startBtn.setBackgroundColor(0xFF4CAF50.toInt()) // Vert
                }
            }
        }
    }
}
