package com.prsocial.bot

import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.ImageView
import android.widget.TextView

class FloatingWindowService : Service() {

    companion object {
        var instance: FloatingWindowService? = null
        var isRunning = false
    }

    private lateinit var windowManager: WindowManager
    private lateinit var floatingView: View
    private lateinit var bubbleView: View
    private val handler = Handler(Looper.getMainLooper())

    override fun onCreate() {
        super.onCreate()
        instance = this
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager

        // Création de la vue flottante (une petite bulle verte et un curseur)
        floatingView = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, null) // Vue temporaire pour simplifier
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        )
        params.gravity = Gravity.TOP or Gravity.START
        params.x = 100
        params.y = 200

        // On utilise un TextView simple pour faire le "curseur"
        val cursor = TextView(this)
        cursor.text = "🖱️"
        cursor.textSize = 30f
        cursor.visibility = View.GONE // Caché par défaut

        // On ajoute un fond pour la bulle
        val bubble = TextView(this)
        bubble.text = "BOT"
        bubble.setBackgroundColor(0xFF00FF66.toInt())
        bubble.setTextColor(0xFF000000.toInt())
        bubble.setPadding(20, 20, 20, 20)

        // Un conteneur pour les deux
        val container = android.widget.FrameLayout(this)
        container.addView(bubble)
        container.addView(cursor, android.widget.FrameLayout.LayoutParams(80, 80))

        floatingView = container
        windowManager.addView(floatingView, params)
        bubbleView = floatingView
    }

    // Fait bouger le curseur à des coordonnées précises et clique
    fun afficherCurseurEtCliquer(x: Int, y: Int) {
        handler.post {
            val params = floatingView.layoutParams as WindowManager.LayoutParams
            params.x = x - 40
            params.y = y - 40
            windowManager.updateViewLayout(floatingView, params)
            
            // On simule le clic après un petit délai pour que le curseur soit visible
            handler.postDelayed({
                BotAccessibilityService.instance?.simulerClic(x, y)
            }, 500)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        instance = null
        if (::floatingView.isInitialized) {
            windowManager.removeView(floatingView)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
