package com.prsocial.bot

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Switch
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val prefs = getSharedPreferences("bot_prefs", Context.MODE_PRIVATE)

        val maxActions = findViewById<EditText>(R.id.setMaxActions)
        val pauseMin = findViewById<EditText>(R.id.setPauseMin)
        val pauseMax = findViewById<EditText>(R.id.setPauseMax)
        val memory = findViewById<EditText>(R.id.setMemory)
        val proofs = findViewById<Switch>(R.id.setProofs)
        val acceptLike = findViewById<Switch>(R.id.setAcceptLike)
        val saveBtn = findViewById<Button>(R.id.saveSettingsBtn)

        // Charger les valeurs
        maxActions.setText(prefs.getInt("maxActions", 150).toString())
        pauseMin.setText(prefs.getInt("pauseMin", 15).toString())
        pauseMax.setText(prefs.getInt("pauseMax", 30).toString())
        memory.setText(prefs.getInt("memory", 6).toString())
        proofs.isChecked = prefs.getBoolean("proofs", true)
        acceptLike.isChecked = prefs.getBoolean("acceptLike", false)

        saveBtn.setOnClickListener {
            prefs.edit()
                .putInt("maxActions", maxActions.text.toString().toIntOrNull() ?: 150)
                .putInt("pauseMin", pauseMin.text.toString().toIntOrNull() ?: 15)
                .putInt("pauseMax", pauseMax.text.toString().toIntOrNull() ?: 30)
                .putInt("memory", memory.text.toString().toIntOrNull() ?: 6)
                .putBoolean("proofs", proofs.isChecked)
                .putBoolean("acceptLike", acceptLike.isChecked)
                .apply()
            Toast.makeText(this, "Paramètres sauvegardés !", Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
