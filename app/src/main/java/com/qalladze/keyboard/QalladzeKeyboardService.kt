package com.qalladze.keyboard

import android.graphics.Color
import android.inputmethodservice.InputMethodService
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat

class QalladzeKeyboardService : InputMethodService() {

    private var mode = 0 // 0: Kurdish Sorani, 1: Arabic, 2: English
    private var keyContainer: LinearLayout? = null
    private var modeLabel: TextView? = null

    private val kurdishRows = listOf(
        listOf("ق", "و", "ە", "ر", "ت", "y", "ئ", "ی", "ۆ", "پ"),
        listOf("ا", "س", "د", "ف", "گ", "ه", "ژ", "ک", "ل", "ڵ"),
        listOf("ز", "خ", "ج", "چ", "ڤ", "ب", "ن", "م", "ێ", "ڕ")
    )

    private val arabicRows = listOf(
        listOf("ض", "ص", "ث", "ق", "ف", "غ", "ع", "ه", "خ", "ح"),
        listOf("ش", "س", "ي", "ب", "ل", "ا", "ت", "ن", "م", "ك"),
        listOf("ئ", "ء", "ؤ", "ر", "لا", "ى", "ة", "و", "ز", "ظ")
    )

    private val englishRows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    override fun onCreateInputView(): View {
        val prefs = getSharedPreferences("qalladze_prefs", MODE_PRIVATE)
        val themeId = prefs.getInt("themeId", 1)
        val bgColorRes = when (themeId) {
            1 -> R.color.q_theme_1
            2 -> R.color.q_theme_2
            3 -> R.color.q_theme_3
            4 -> R.color.q_theme_4
            5 -> R.color.q_theme_5
            6 -> R.color.q_theme_6
            7 -> R.color.q_theme_7
            8 -> R.color.q_theme_8
            else -> R.color.q_theme_1
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setPadding(8, 10, 8, 12)
            setBackgroundColor(ContextCompat.getColor(this@QalladzeKeyboardService, bgColorRes))
        }

        val topBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 2, 8, 8)
        }

        modeLabel = TextView(this).apply {
            text = "Qalladze Keyboard • کوردی"
            setTextColor(Color.WHITE)
            textSize = 13f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }

        val switchBtn = makeActionBtn("زمان") {
            mode = (mode + 1) % 3
            rebuildKeys()
        }

        topBar.addView(modeLabel)
        topBar.addView(switchBtn)
        root.addView(topBar)

        keyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(keyContainer)

        rebuildKeys()
        return root
    }

    private fun rebuildKeys() {
        val container = keyContainer ?: return
        container.removeAllViews()

        val rows = when (mode) {
            1 -> arabicRows
            2 -> englishRows
            else -> kurdishRows
        }
        modeLabel?.text = when (mode) {
            1 -> "Qalladze Keyboard • عربي"
            2 -> "Qalladze Keyboard • EN"
            else -> "Qalladze Keyboard • کوردی"
        }

        for (row in rows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 6 }
            }

            for (ch in row) {
                val btn = Button(this).apply {
                    text = ch
                    textSize = 16f
                    isAllCaps = false
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.parseColor("#2B2F36"))
                    minWidth = 0
                    minimumWidth = 0
                    setPadding(0, 18, 0, 18)
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        marginStart = 3
                        marginEnd = 3
                    }
                    setOnClickListener {
                        currentInputConnection?.commitText(ch, 1)
                    }
                }
                rowLayout.addView(btn)
            }
            container.addView(rowLayout)
        }

        val bottomRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        val delBtn = makeActionBtn("⌫") {
            currentInputConnection?.deleteSurroundingText(1, 0)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f).apply {
                marginEnd = 4
            }
        }

        val spaceBtn = makeActionBtn("بۆشایی") {
            currentInputConnection?.commitText(" ", 1)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 5f).apply {
                marginEnd = 4
            }
        }

        val enterBtn = makeActionBtn("↵") {
            currentInputConnection?.commitText("\n", 1)
        }.apply {
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f)
        }

        bottomRow.addView(delBtn)
        bottomRow.addView(spaceBtn)
        bottomRow.addView(enterBtn)
        container.addView(bottomRow)
    }

    private fun makeActionBtn(label: String, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1B5E20"))
            minWidth = 0
            minimumWidth = 0
            setPadding(16, 18, 16, 18)
            setOnClickListener { onClick() }
        }
    }
}
