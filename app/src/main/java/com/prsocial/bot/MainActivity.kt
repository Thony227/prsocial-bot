package com.prsocial.bot

import android.app.Activity
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val titre = TextView(this).apply {
            text = "PR.Social Bot"
            textSize = 28f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        val statut = TextView(this).apply {
            text = "Build OK ✅\n\nPrêt pour la Phase 2"
            textSize = 20f
            setTextColor(Color.rgb(0, 130, 0))
            gravity = Gravity.CENTER
            setPadding(0, 60, 0, 0)
        }

        val racine = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.WHITE)
            setPadding(60, 300, 60, 60)
            addView(titre)
            addView(statut)
        }

        setContentView(racine)
    }
}
