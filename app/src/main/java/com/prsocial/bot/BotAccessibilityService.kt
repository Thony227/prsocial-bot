package com.prsocial.bot

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.content.Intent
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
    private var currentUrl = ""
    private var browserPackage = ""
    private var logView: TextView? = null
    private val handler = Handler(Looper.getMainLooper())
    
    private var actionEnCours = false

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Toast.makeText(this, "Robot d'automatisation ACTIVÉ !", Toast.LENGTH_LONG).show()
    }

    fun startBot(url: String, browserPkg: String, log: TextView) {
        if (isRunning) return
        isRunning = true
        currentUrl = url
        browserPackage = browserPkg
        logView = log
        actionEnCours = false
        
        logMessage("> Démarrage du robot...")
        lancerBoucle()
    }

    fun stopBot() {
        isRunning = false
        actionEnCours = false
        handler.removeCallbacksAndMessages(null)
        logMessage("> Robot mis en pause.")
    }

    private fun logMessage(msg: String) {
        handler.post { 
            logView?.append("$msg\n")
        }
    }

    private fun ouvrirNavigateur() {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(currentUrl))
        if (browserPackage.isNotEmpty()) intent.setPackage(browserPackage)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            logMessage("❌ Erreur ouverture navigateur.")
            stopBot()
        }
    }

    private fun lancerBoucle() {
        if (!isRunning) return
        logMessage("> Ouverture de PR.Social dans le navigateur...")
        ouvrirNavigateur()
        
        // On attend 5 secondes que la page charge, puis on cherche la première tâche
        handler.postDelayed({ chercherTache() }, 5000)
    }

    private fun chercherTache() {
        if (!isRunning) return
        val root = rootInActiveWindow
        if (root == null) {
            handler.postDelayed({ chercherTache() }, 2000)
            return
        }

        logMessage("> Analyse de l'écran à la recherche d'une tâche...")
        
        // On cherche un texte contenant "@" (pseudo) ou les mots-clés de tâches
        val tousLesNoeuds = mutableListOf<AccessibilityNodeInfo>()
        parcourirArbre(root, tousLesNoeuds)

        var tacheTrouvee: AccessibilityNodeInfo? = null
        
        for (node in tousLesNoeuds) {
            val txt = node.text?.toString()?.lowercase() ?: ""
            val desc = node.contentDescription?.toString()?.lowercase() ?: ""
            
            // Éviter les barres de recherche et les URL
            if (node.className == "android.widget.EditText") continue
            
            // Logique de détection : ressemble à une consigne de pr.social
            if ((txt.contains("instagram") || desc.contains("instagram")) && 
                (txt.contains("@") || txt.contains("suivre") || txt.contains("like") || txt.contains("vue") || txt.contains("commenter"))) {
                
                // On remonte au parent pour trouver l'élément cliquable (la ligne de la tâche)
                var parent = node
                while (parent != null && !parent.isClickable) {
                    parent = parent.parent
                }
                
                if (parent != null) {
                    tacheTrouvee = parent
                    logMessage("> 🎯 Tâche trouvée : ${txt.take(30)}...")
                    break
                }
            }
        }

        if (tacheTrouvee != null) {
            tacheTrouvee.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            logMessage("> Clic sur la tâche. Attente de la popup...")
            // On attend 3 secondes que la popup s'ouvre, puis on cherche le bouton Commencer
            handler.postDelayed({ chercherPopup() }, 3000)
        } else {
            logMessage("> ⚠️ Aucune tâche visible. Nouvel essai dans 10s...")
            handler.postDelayed({ 
                if (isRunning) {
                    ouvrirNavigateur() // Recharge la page
                    handler.postDelayed({ chercherTache() }, 5000)
                }
            }, 10000)
        }
    }

    private fun chercherPopup() {
        if (!isRunning) return
        val root = rootInActiveWindow ?: return
        val tousLesNoeuds = mutableListOf<AccessibilityNodeInfo>()
        parcourirArbre(root, tousLesNoeuds)

        var boutonCommencer: AccessibilityNodeInfo? = null
        var lienInstagram = ""

        for (node in tousLesNoeuds) {
            val txt = node.text?.toString()?.lowercase() ?: ""
            
            if (txt == "commencer" || txt == "continuer" || txt == "vérifier") {
                var parent = node
                while (parent != null && !parent.isClickable) parent = parent.parent
                if (parent != null) boutonCommencer = parent
            }
            
            if (txt.contains("instagram.com/p/") || txt.contains("instagram.com/reel/")) {
                lienInstagram = node.text?.toString() ?: ""
            }
        }

        if (boutonCommencer != null) {
            logMessage("> Popup détectée. Clic sur Commencer...")
            boutonCommencer.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            
            if (lienInstagram.isNotEmpty()) {
                logMessage("> Lien trouvé : $lienInstagram")
                handler.postDelayed({ ouvrirInstagram(lienInstagram) }, 2000)
            } else {
                // Parfois le lien n'est pas encore lisible, on attend et on cherche
                handler.postDelayed({ chercherLienApresCommencer() }, 2000)
            }
        } else {
            logMessage("> ❌ Pas de bouton Commencer trouvé. Retour.")
            lancerBoucle()
        }
    }

    private fun chercherLienApresCommencer() {
        if (!isRunning) return
        val root = rootInActiveWindow ?: return
        val tousLesNoeuds = mutableListOf<AccessibilityNodeInfo>()
        parcourirArbre(root, tousLesNoeuds)

        var lien = ""
        for (node in tousLesNoeuds) {
            val txt = node.text?.toString() ?: ""
            if (txt.contains("instagram.com")) {
                lien = txt
                break
            }
        }

        if (lien.isNotEmpty()) {
            logMessage("> Lien extrait : $lien")
            ouvrirInstagram(lien)
        } else {
            logMessage("> ❌ Impossible de trouver le lien Instagram. On annule.")
            lancerBoucle()
        }
    }

    private fun ouvrirInstagram(url: String) {
        if (!isRunning) return
        logMessage("> Ouverture d'Instagram...")
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.setPackage("com.instagram.android")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
            // On attend 5 secondes que l'app Instagram charge
            handler.postDelayed({ faireActionInstagram() }, 5000)
        } catch (e: Exception) {
            logMessage("❌ Instagram n'est pas installé.")
            lancerBoucle()
        }
    }

    private fun faireActionInstagram() {
        if (!isRunning) return
        val root = rootInActiveWindow
        if (root == null) {
            logMessage("> ❌ Écran Instagram illisible.")
            revenirEtValider()
            return
        }

        val tousLesNoeuds = mutableListOf<AccessibilityNodeInfo>()
        parcourirArbre(root, tousLesNoeuds)

        var boutonSuivre: AccessibilityNodeInfo? = null
        var boutonAimer: AccessibilityNodeInfo? = null

        for (node in tousLesNoeuds) {
            val txt = node.text?.toString()?.lowercase() ?: ""
            val desc = node.contentDescription?.toString()?.lowercase() ?: ""
            
            if ((txt == "suivre" || desc.contains("suivre")) && txt != "suivi") {
                var parent = node
                while (parent != null && !parent.isClickable) parent = parent.parent
                if (parent != null) boutonSuivre = parent
            }
            
            if (desc.contains("j'aime") || desc.contains("like") || txt == "j'aime") {
                var parent = node
                while (parent != null && !parent.isClickable) parent = parent.parent
                if (parent != null) boutonAimer = parent
            }
        }

        if (boutonSuivre != null) {
            logMessage("> Clic sur Suivre (Instagram)...")
            boutonSuivre.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            handler.postDelayed({ revenirEtValider() }, 3000)
        } else if (boutonAimer != null) {
            logMessage("> Clic sur J'aime (Instagram)...")
            boutonAimer.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            handler.postDelayed({ revenirEtValider() }, 3000)
        } else {
            logMessage("> ⚠️ Aucun bouton Suivre/J'aime trouvé.")
            revenirEtValider()
        }
    }

    private fun revenirEtValider() {
        if (!isRunning) return
        logMessage("> Retour sur le navigateur pour valider...")
        ouvrirNavigateur()
        
        // On attend 4 secondes que la page recharge
        handler.postDelayed({
            val root = rootInActiveWindow
            if (root != null) {
                val noeudsVerifier = root.findAccessibilityNodeInfosByText("Vérifier")
                if (noeudsVerifier.isNotEmpty()) {
                    var node = noeudsVerifier[0]
                    while (node != null && !node.isClickable) node = node.parent
                    node?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    logMessage("> ✅ Tâche validée !")
                }
            }
            
            // Pause avant la prochaine tâche
            val prefs = getSharedPreferences("bot_prefs", Context.MODE_PRIVATE)
            val pMin = prefs.getInt("pauseMin", 15)
            val pMax = prefs.getInt("pauseMax", 30)
            val pause = Random.nextInt(pMin, pMax)
            
            logMessage("> ⏳ Pause de ${pause}s avant la prochaine tâche...")
            handler.postDelayed({ chercherTache() }, pause * 1000L)
            
        }, 4000)
    }

    // Fonction utilitaire pour parcourir tout l'arbre
    private fun parcourirArbre(node: AccessibilityNodeInfo?, liste: MutableList<AccessibilityNodeInfo>) {
        if (node == null) return
        liste.add(node)
        for (i in 0 until node.childCount) {
            parcourirArbre(node.getChild(i), liste)
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // On n'utilise plus les événements pour déclencher les actions, 
        // on utilise une boucle avec des délais pour plus de stabilité.
    }

    override fun onInterrupt() {
        instance = null
        isRunning = false
    }
}
