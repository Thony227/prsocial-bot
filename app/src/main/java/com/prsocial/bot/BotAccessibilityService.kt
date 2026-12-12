package com.prsocial.bot

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.widget.Toast

class BotAccessibilityService : AccessibilityService() {

    companion object {
        var instance: BotAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        Toast.makeText(this, "Robot d'automatisation ACTIVÉ !", Toast.LENGTH_LONG).show()
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // C'est ici qu'on mettra la magie plus tard (cliquer sur suivre, aimer, etc.)
    }

    override fun onInterrupt() {
        instance = null
    }
}
