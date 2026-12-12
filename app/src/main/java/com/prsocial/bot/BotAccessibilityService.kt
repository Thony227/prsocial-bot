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
    
    private var etat = 0 
    private var actionsFaites = 0

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Toast.makeText(this, "Robot d'automatisation ACTIVÉ !", Toast.LENGTH_LONG).show()
    }

    fun startBot(url: String, browserPkg: String, log: TextView) {
        isRunning = true
        currentUrl = url
        browserPackage = browserPkg
        logView = log
        etat = 0
        actionsFaites = 0
        logMessage("> Initialisation du robot...")
        ouvrirNavigateur(currentUrl)
    }

    fun stopBot() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun logMessage(msg: String) {
        handler.post { logView?.append("$msg\n") }
    }

    private fun ouvrirNavigateur(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        if (browserPackage.isNotEmpty()) intent.setPackage(browserPackage)
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            logMessage("❌ Navigateur introuvable.")
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isRunning || event == null) return
        val root = rootInActiveWindow ?: return
        val pkg = event.packageName?.toString() ?: ""

        // --- SUR LE NAVIGATEUR (PR.SOCIAL) ---
        if (pkg != "com.instagram.android") {
            if (etat == 0) {
                // Chercher une tâche
                val taskNode = chercherNoeud(root, "Suivre", "Liker", "Instagram", "Tâche")
                if (taskNode != null) {
                    logMessage("> Tâche trouvée, ouverture...")
                    cliquerSurNoeud(taskNode)
                    etat = 1
                    
                    // Attendre la popup et chercher le bouton Commencer
                    handler.postDelayed({
                        val popupRoot = rootInActiveWindow
                        val commencerNode = chercherNoeud(popupRoot, "Commencer", "Continuer")
                        if (commencerNode != null) {
                            logMessage("> Clic sur Commencer...")
                            cliquerSurNoeud(commencerNode)
                        }
                        
                        // Chercher le lien Instagram dans la popup
                        handler.postDelayed({
                            val linkNode = chercherNoeud(rootInActiveWindow, "instagram.com")
                            if (linkNode != null && linkNode.text != null) {
                                ouvrirInstagram(linkNode.text.toString())
                            } else {
                                logMessage("❌ Lien introuvable. Tâche suivante.")
                                etat = 0
                            }
                        }, 2000)
                    }, 2000)
                } else {
                    // Pas de tâche visible, on recharge après une pause
                    val pause = Random.nextInt(5, 10)
                    logMessage("> Aucune tâche. Nouvelle tentative dans ${pause}s...")
                    handler.postDelayed({ ouvrirNavigateur(currentUrl) }, pause * 1000L)
                }
            } else if (etat == 2) {
                // Validation de la tâche
                val verifierNode = chercherNoeud(root, "Vérifier", "Valider")
                if (verifierNode != null) {
                    logMessage("> Tâche validée !")
                    cliquerSurNoeud(verifierNode)
                    actionsFaites++
                    
                    // Pause entre les tâches
                    val prefs = getSharedPreferences("bot_prefs", Context.MODE_PRIVATE)
                    val pMin = prefs.getInt("pauseMin", 15)
                    val pMax = prefs.getInt("pauseMax", 30)
                    val pause = Random.nextInt(pMin, pMax)
                    
                    logMessage("> Pause de ${pause}s avant la prochaine...")
                    etat = 0 
                    handler.postDelayed({ ouvrirNavigateur(currentUrl) }, pause * 1000L)
                } else {
                    // Si on ne trouve pas Vérifier, on recharge
                    handler.postDelayed({ ouvrirNavigateur(currentUrl) }, 5000)
                }
            }
        }

        // --- SUR INSTAGRAM ---
        if (pkg == "com.instagram.android" && etat == 1) {
            handler.postDelayed({
                val rootInsta = rootInActiveWindow
                val suivreNode = chercherNoeud(rootInsta, "Suivre", "Follow")
                val aimerNode = chercherNoeud(rootInsta, "J'aime", "Like")
                
                if (suivreNode != null) {
                    logMessage("> Clic sur Suivre...")
                    cliquerSurNoeud(suivreNode)
                } else if (aimerNode != null) {
                    logMessage("> Clic sur J'aime...")
                    cliquerSurNoeud(aimerNode)
                }

                // Retour au navigateur
                handler.postDelayed({
                    etat = 2
                    ouvrirNavigateur(currentUrl)
                }, 3000)
            }, 4000)
        }
    }

    private fun ouvrirInstagram(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.setPackage("com.instagram.android")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            logMessage("❌ Instagram non installé.")
            etat = 0
        }
    }

    private fun chercherNoeud(root: AccessibilityNodeInfo?, vararg textes: String): AccessibilityNodeInfo? {
        if (root == null) return null
        for (texte in textes) {
            val nodes = root.findAccessibilityNodeInfosByText(texte)
            if (nodes.isNotEmpty()) {
                for (node in nodes) {
                    if (node.isVisibleToUser) return node
                }
            }
        }
        return null
    }

    private fun cliquerSurNoeud(node: AccessibilityNodeInfo) {
        var current: AccessibilityNodeInfo? = node
        while (current != null && !current.isClickable) {
            current = current.parent
        }
        current?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    override fun onInterrupt() {
        instance = null
        isRunning = false
    }
}
