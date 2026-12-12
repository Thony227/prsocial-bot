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
    private var currentUrl = ""
    private var browserPackage = ""
    private val handler = Handler(Looper.getMainLooper())
    
    // États du bot : 0=Pr.social, 1=Instagram, 2=Retour à Pr.social
    private var etat = 0 

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Toast.makeText(this, "Robot d'automatisation ACTIVÉ !", Toast.LENGTH_LONG).show()
    }

    fun startBot(url: String, browserPkg: String) {
        isRunning = true
        currentUrl = url
        browserPackage = browserPkg
        etat = 0
        
        // Ouvre le navigateur sur pr.social
        ouvrirNavigateur(currentUrl)
    }

    fun stopBot() {
        isRunning = false
        handler.removeCallbacksAndMessages(null)
    }

    private fun ouvrirNavigateur(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        if (browserPackage.isNotEmpty()) {
            intent.setPackage(browserPackage)
        }
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Navigateur introuvable. Ouvre pr.social manuellement.", Toast.LENGTH_LONG).show()
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (!isRunning || event == null) return

        val root = rootInActiveWindow ?: return
        val pkg = event.packageName?.toString() ?: ""

        // ÉTAPE 1 : On est sur le navigateur (pr.social)
        if (pkg != "com.instagram.android") {
            if (etat == 0) {
                // On cherche une tâche à cliquer
                val taskNode = chercherNoeud(root, "Suivre", "Liker", "Instagram")
                if (taskNode != null) {
                    taskNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    etat = 1
                    Toast.makeText(this, "Tâche cliquée ! Attente de la popup...", Toast.LENGTH_SHORT).show()
                    
                    // Attend que la popup s'ouvre, puis cherche le lien Instagram
                    handler.postDelayed({
                        val popupRoot = rootInActiveWindow
                        val linkNode = chercherNoeud(popupRoot, "instagram.com")
                        if (linkNode != null) {
                            val url = linkNode.text?.toString() ?: ""
                            ouvrirInstagram(url)
                        } else {
                            // Parfois le bouton "Commencer" est là
                            val commencer = chercherNoeud(popupRoot, "Commencer")
                            commencer?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                        }
                    }, 3000)
                }
            } else if (etat == 2) {
                // On est revenu sur pr.social, on valide la tâche
                val verifierNode = chercherNoeud(root, "Vérifier")
                if (verifierNode != null) {
                    verifierNode.performAction(AccessibilityNodeInfo.ACTION_CLICK)
                    Toast.makeText(this, "Tâche validée !", Toast.LENGTH_SHORT).show()
                    etat = 0 // Repart à zéro pour la tâche suivante
                    
                    // Recharge la page pour avoir des tâches fraîches
                    handler.postDelayed({ ouvrirNavigateur(currentUrl) }, 3000)
                }
            }
        }

        // ÉTAPE 2 : On est sur Instagram
        if (pkg == "com.instagram.android" && etat == 1) {
            handler.postDelayed({
                val suivreNode = chercherNoeud(rootInActiveWindow, "Suivre", "Follow")
                val aimerNode = chercherNoeud(rootInActiveWindow, "J'aime", "Like")
                
                if (suivreNode != null) {
                    cliquerSurNoeud(suivreNode)
                    Toast.makeText(this, "Action 'Suivre' effectuée !", Toast.LENGTH_SHORT).show()
                } else if (aimerNode != null) {
                    cliquerSurNoeud(aimerNode)
                    Toast.makeText(this, "Action 'J'aime' effectuée !", Toast.LENGTH_SHORT).show()
                }

                // Retourner sur le navigateur
                handler.postDelayed({
                    etat = 2
                    ouvrirNavigateur(currentUrl)
                }, 3000)
            }, 4000) // Laisse 4 secondes à Instagram pour charger
        }
    }

    private fun ouvrirInstagram(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        intent.setPackage("com.instagram.android")
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        try {
            startActivity(intent)
        } catch (e: Exception) {
            Toast.makeText(this, "Instagram n'est pas installé", Toast.LENGTH_SHORT).show()
        }
    }

    // Cherche un nœud contenant l'un des textes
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

    // Remonte les parents pour trouver un élément cliquable
    private fun cliquerSurNoeud(node: AccessibilityNodeInfo) {
        var current = node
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
