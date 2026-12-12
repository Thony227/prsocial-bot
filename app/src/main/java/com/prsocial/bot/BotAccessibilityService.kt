package com.prsocial.bot

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.content.Intent
import android.graphics.Path
import android.graphics.Rect
import android.net.Uri
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import android.widget.Toast
import kotlin.random.Random

class BotAccessibilityService : AccessibilityService() {

    companion object {
        var instance: BotAccessibilityService? = null
    }

    private var isRunning = false
    private var logView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Toast.makeText(this, "Robot ACTIVÉ !", Toast.LENGTH_LONG).show()
    }

    fun startBot(log: TextView) {
        isRunning = true
        logView = log
        logMessage("> Démarrage du robot...")
    }

    fun stopBot() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun logMessage(msg: String) {
        handler.post { logView?.append("$msg\n") }
    }

    // SIMULATION DU CLIC PHYSIQUE (Comme adb input tap)
    fun simulerClic(x: Int, y: Int) {
        val path = Path()
        path.moveTo(x.toFloat(), y.toFloat())
        val gesture = GestureDescription.Builder()
            .addStroke(GestureDescription.StrokeDescription(path, 0, 50))
            .build()
        dispatchGesture(gesture, null, null)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isRunning || event == null) return
        val pkg = event.packageName?.toString() ?: ""
        val root = rootInActiveWindow ?: return

        // On laisse le navigateur tranquille, on attend que l'utilisateur lance manuellement
        // On se concentre sur Instagram
        if (pkg == "com.instagram.android") {
            handler.postDelayed({
                val tousLesNoeuds = mutableListOf<AccessibilityNodeInfo>()
                parcourirArbre(rootInActiveWindow, tousLesNoeuds)

                var boutonSuivre: AccessibilityNodeInfo? = null
                var boutonAimer: AccessibilityNodeInfo? = null

                for (node in tousLesNoeuds) {
                    val txt = node.text?.toString()?.lowercase() ?: ""
                    val desc = node.contentDescription?.toString()?.lowercase() ?: ""
                    
                    if ((txt == "suivre" || desc.contains("suivre")) && txt != "suivi") {
                        boutonSuivre = node
                    }
                    if (desc.contains("j'aime") || desc.contains("like") || txt == "j'aime") {
                        boutonAimer = node
                    }
                }

                val cible = boutonSuivre ?: boutonAimer
                if (cible != null) {
                    val rect = Rect()
                    cible.getBoundsInScreen(rect)
                    val cx = rect.centerX()
                    val cy = rect.centerY()
                    
                    logMessage("> Clic détecté sur Instagram. Envoi du curseur...")
                    
                    // On demande à la bulle de se déplacer et de cliquer
                    FloatingWindowService.instance?.afficherCurseurEtCliquer(cx, cy)
                    
                    // On attend et on revient
                    handler.postDelayed({ retourApp() }, 2500)
                } else {
                    logMessage("> Aucun bouton trouvé sur Instagram.")
                    retourApp()
                }
            }, 3000) // Laisse le temps à Instagram de charger
        }
    }

    private fun retourApp() {
        if (!isRunning) return
        logMessage("> Retour à l'application.")
        val intent = Intent(this, MainActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
        startActivity(intent)
    }

    private fun parcourirArbre(node: AccessibilityNodeInfo?, liste: MutableList<AccessibilityNodeInfo>) {
        if (node == null) return
        liste.add(node)
        for (i in 0 until node.childCount) {
            parcourirArbre(node.getChild(i), liste)
        }
    }

    override fun onInterrupt() {
        instance = null
        isRunning = false
    }
}
