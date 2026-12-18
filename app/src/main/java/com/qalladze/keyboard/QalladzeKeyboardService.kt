package com.qalladze.keyboard

import android.inputmethodservice.InputMethodService
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

class QalladzeKeyboardService : InputMethodService() {

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("qalladze_prefs", MODE_PRIVATE)
        val themeId = prefs.getInt("theme_id", 0)

        val bgColorRes = when (themeId) {
            1 -> R.color.q_theme_1
            2 -> R.color.q_theme_2
            3 -> R.color.q_theme_3
            4 -> R.color.q_theme_4
            5 -> R.color.q_theme_5
            6 -> R.color.q_theme_6
            7 -> R.color.q_theme_7
            8 -> R.color.q_theme_8
            9 -> R.color.q_theme_9
            10 -> R.color.q_theme_10
            else -> R.color.q_default_bg
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(this@QalladzeKeyboardService, bgColorRes))
            setPadding(24, 36, 24, 36)
        }

        val label = TextView(this).apply {
            text = "Qalladze Keyboard Ready"
            setTextColor(ContextCompat.getColor(this@QalladzeKeyboardService, R.color.q_default_text))
            textSize = 16f
        }
        root.addView(label)
        return root
    }
}
