package com.qalladze.keyboard

import android.graphics.Color
import android.graphics.Typeface
import android.inputmethodservice.InputMethodService
import android.text.TextWatcher
import android.text.Editable
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.core.content.ContextCompat

class QalladzeKeyboardService : InputMethodService() {

    private enum class Layer { KURDISH, ARABIC, ENGLISH, SYMBOLS, EMOJI }

    private var layer = Layer.KURDISH
    private var shifted = false
    private var rootView: LinearLayout? = null
    private var bodyContainer: LinearLayout? = null
    private var suggestionBar: LinearLayout? = null

    private val kurdishRows = listOf(
        listOf("خ" to "١", "ح" to "٢", "ت" to "٣", "ه" to "٤", "ع" to "٥", "غ" to "٦", "ف" to "٧", "ق" to "٨", "ص" to "٩", "ض" to "٠"),
        listOf("چ" to "", "ج" to "", "ن" to "", "ا" to "", "ڵ" to "", "ل" to "", "ێ" to "", "ی" to "", "س" to "", "ش" to ""),
        listOf("گ" to "", "ک" to "", "ۆ" to "", "و" to "", "وو" to "", "د" to "", "ڕ" to "", "ر" to "", "ز" to "", "ب" to ""),
        listOf("،" to "", "؟" to "", "م" to "", "ژ" to "", "پ" to "", "ئ" to "", "ـ" to "")
    )

    private val arabicRows = listOf(
        listOf("ض" to "١", "ص" to "٢", "ث" to "٣", "ق" to "٤", "ف" to "٥", "غ" to "٦", "ع" to "٧", "ه" to "٨", "خ" to "٩", "ح" to "٠"),
        listOf("ش" to "", "س" to "", "ي" to "", "ب" to "", "ل" to "", "ا" to "", "ت" to "", "ن" to "", "م" to "", "ك" to ""),
        listOf("ئ" to "", "ء" to "", "ؤ" to "", "ر" to "", "لا" to "", "ى" to "", "ة" to "", "و" to "", "ز" to "", "ظ" to ""),
        listOf("،" to "", "؟" to "", "ذ" to "", "د" to "", "ج" to "", "ط" to "", "؛" to "")
    )

    private val englishRows = listOf(
        listOf("q" to "1", "w" to "2", "e" to "3", "r" to "4", "t" to "5", "y" to "6", "u" to "7", "i" to "8", "o" to "9", "p" to "0"),
        listOf("a" to "", "s" to "", "d" to "", "f" to "", "g" to "", "h" to "", "j" to "", "k" to "", "l" to ""),
        listOf("z" to "", "x" to "", "c" to "", "v" to "", "b" to "", "n" to "", "m" to ""),
        listOf("," to "", "?" to "", "." to "", "'" to "", "-" to "", "/" to "")
    )

    private val symbolRows = listOf(
        listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0"),
        listOf("@", "#", "$", "%", "&", "*", "-", "+", "(", ")"),
        listOf("!", "\"", "'", ":", ";", "/", "?", "~", "`", "|"),
        listOf("=", "_", "<", ">", "[", "]", "{", "}", "\\", "^")
    )

    private val emojis = listOf(
        "😀", "😂", "😍", "🥰", "😎", "🤩", "🙏", "👍", "👏", "🔥",
        "❤️", "💔", "✨", "🎉", "💯", "🤝", "👌", "🫡", "😢", "😡",
        "🤔", "😴", "🥳", "🌹", "☀️", "⚡", "📱", "🛒", "📦", "✅"
    )

    private val kurdishSuggestions = listOf("سڵاو", "سوپاس", "باشە", "چۆنی", "بەڵێ", "نا")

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
            setPadding(6, 6, 6, 8)
            setBackgroundColor(ContextCompat.getColor(this@QalladzeKeyboardService, bgColorRes))
        }
        rootView = root

        suggestionBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(4, 4, 4, 6)
        }
        root.addView(suggestionBar)

        bodyContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        root.addView(bodyContainer)

        root.addView(buildBottomBar())
        renderLayer()
        return root
    }

    private fun renderLayer() {
        val container = bodyContainer ?: return
        container.removeAllViews()
        renderSuggestions()

        when (layer) {
            Layer.KURDISH -> buildLetterGrid(container, kurdishRows, rtl = true)
            Layer.ARABIC -> buildLetterGrid(container, arabicRows, rtl = true)
            Layer.ENGLISH -> buildLetterGrid(container, englishRows, rtl = false)
            Layer.SYMBOLS -> buildSymbolGrid(container)
            Layer.EMOJI -> buildEmojiGrid(container)
        }
    }

    private fun renderSuggestions() {
        val bar = suggestionBar ?: return
        bar.removeAllViews()

        val items = when (layer) {
            Layer.EMOJI -> listOf("ئیمۆجی", "کوردی", "عەرەبی", "EN")
            Layer.SYMBOLS -> listOf("هێما و ژمارە", "کوردی", "عەرەبی", "EN")
            Layer.ENGLISH -> listOf("Hello", "Thanks", "OK", "Yes")
            Layer.ARABIC -> listOf("مرحبا", "شكرا", "تمام", "نعم")
            else -> kurdishSuggestions.take(4)
        }

        for (word in items) {
            val tv = TextView(this).apply {
                text = word
                setTextColor(Color.WHITE)
                textSize = 14f
                gravity = Gravity.CENTER
                setPadding(10, 8, 10, 8)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener {
                    when (word) {
                        "کوردی" -> { layer = Layer.KURDISH; renderLayer() }
                        "عەرەبی" -> { layer = Layer.ARABIC; renderLayer() }
                        "EN" -> { layer = Layer.ENGLISH; renderLayer() }
                        else -> currentInputConnection?.commitText("$word ", 1)
                    }
                }
            }
            bar.addView(tv)
        }
    }

    private fun buildLetterGrid(parent: LinearLayout, rows: List<List<Pair<String, String>>>, rtl: Boolean) {
        for ((rowIndex, row) in rows.withIndex()) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 6 }
            }

            if (rowIndex == rows.lastIndex) {
                rowLayout.addView(makeKeyButton("⇧", "", isAction = true) {
                    shifted = !shifted
                    renderLayer()
                })
            }

            val ordered = if (rtl) row.reversed() else row
            for ((ch, num) in ordered) {
                val displayText = if (layer == Layer.ENGLISH && shifted) ch.uppercase() else ch
                val btn = makeKeyButton(displayText, num, isAction = false) {
                    currentInputConnection?.commitText(displayText, 1)
                    if (shifted && layer == Layer.ENGLISH) {
                        shifted = false
                        renderLayer()
                    }
                }
                rowLayout.addView(btn)
            }

            if (rowIndex == rows.lastIndex) {
                rowLayout.addView(makeKeyButton("⌫", "", isAction = true) {
                    currentInputConnection?.deleteSurroundingText(1, 0)
                })
            }

            parent.addView(rowLayout)
        }
    }

    private fun buildSymbolGrid(parent: LinearLayout) {
        for (row in symbolRows) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 6 }
            }
            for (sym in row) {
                rowLayout.addView(makeKeyButton(sym, "", isAction = false) {
                    currentInputConnection?.commitText(sym, 1)
                })
            }
            parent.addView(rowLayout)
        }
    }

    private fun buildEmojiGrid(parent: LinearLayout) {
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                420
            )
        }
        val grid = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }

        var idx = 0
        while (idx < emojis.size) {
            val rowLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = 6 }
            }
            for (c in 0 until 6) {
                if (idx >= emojis.size) break
                val em = emojis[idx++]
                rowLayout.addView(makeKeyButton(em, "", isAction = false) {
                    currentInputConnection?.commitText(em, 1)
                })
            }
            grid.addView(rowLayout)
        }
        scroll.addView(grid)
        parent.addView(scroll)
    }

    private fun buildBottomBar(): LinearLayout {
        return LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )

            addView(makeBottomBtn("🌐", 1f) {
                layer = when (layer) {
                    Layer.KURDISH -> Layer.ARABIC
                    Layer.ARABIC -> Layer.ENGLISH
                    else -> Layer.KURDISH
                }
                renderLayer()
            })

            addView(makeBottomBtn("😊", 1f) {
                layer = if (layer == Layer.EMOJI) Layer.KURDISH else Layer.EMOJI
                renderLayer()
            })

            addView(makeBottomBtn("?123", 1.3f) {
                layer = if (layer == Layer.SYMBOLS) Layer.KURDISH else Layer.SYMBOLS
                renderLayer()
            })

            addView(makeBottomBtn("بۆشایی", 4.5f) {
                currentInputConnection?.commitText(" ", 1)
            })

            addView(makeBottomBtn("↵", 1.3f) {
                val ic = currentInputConnection ?: return@makeBottomBtn
                val imeAction = currentInputEditorInfo?.imeOptions?.and(android.view.inputmethod.EditorInfo.IME_MASK_ACTION)
                if (imeAction != null && imeAction != android.view.inputmethod.EditorInfo.IME_ACTION_NONE) {
                    ic.performEditorAction(imeAction)
                } else {
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                }
            })
        }
    }

    private fun makeKeyButton(mainText: String, subNum: String, isAction: Boolean, onClick: () -> Unit): Button {
        val label = if (subNum.isNotEmpty()) "$mainText\n$subNum" else mainText
        return Button(this).apply {
            text = label
            textSize = if (subNum.isNotEmpty()) 13f else 16f
            typeface = Typeface.DEFAULT_BOLD
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor(if (isAction) "#1F242D" else "#2B303A"))
            minWidth = 0
            minimumWidth = 0
            minHeight = 0
            minimumHeight = 0
            setPadding(2, 14, 2, 14)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = 2
                marginEnd = 2
            }
            setOnClickListener { onClick() }
        }
    }

    private fun makeBottomBtn(label: String, weight: Float, onClick: () -> Unit): Button {
        return Button(this).apply {
            text = label
            textSize = 14f
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#1B5E20"))
            minWidth = 0
            minimumWidth = 0
            setPadding(6, 16, 6, 16)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, weight).apply {
                marginStart = 2
                marginEnd = 2
            }
            setOnClickListener { onClick() }
        }
    }
}
