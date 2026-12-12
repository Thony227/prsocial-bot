package com.prsocial.bot

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.Toast

class BotAccessibilityService : AccessibilityService() {

    companion object {
        var instance: BotAccessibilityService? = null
    }

    private var isRunning = false
    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Toast.makeText(this, "Robot d'automatisation ACTIVÉ !", Toast.LENGTH_LONG).show()
    }

    fun startBot(url: String) {
        isRunning = true
        // Ouvre l'application Instagram
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.instagram.com/"))
        intent.setPackage("com.instagram.android")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Instagram n'est pas installé", Toast.LENGTH_SHORT).show()
        }
        
        // Simulation d'une action après 5 secondes
        handler.postDelayed({
            if (isRunning) {
                trouverEtCliquerSurSuivre()
            }
        }, 5000) 
    }

    fun stopBot() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun trouverEtCliquerSurSuivre() {
        if (!isRunning) return
        val root = rootInActiveWindow ?: return
        
        // Recherche le bouton "Suivre"
        val boutons = root.findAccessibilityNodeInfosByText("Suivre")
        if (boutons.isNotEmpty()) {
            val btn = boutons[0]
            if (btn.isClickable) {
                btn.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            } else {
                var parent = btn.parent
                while (parent != null && !parent.isClickable) {
                    parent = parent.parent
                }
                parent?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
        instance = null
        isRunning = false
    }
}
