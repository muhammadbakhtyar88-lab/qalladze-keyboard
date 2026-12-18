package com.qalladze.keyboard

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("qalladze_prefs", MODE_PRIVATE)

        val scroll = ScrollView(this)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 48, 32, 48)
        }

        val title = TextView(this).apply {
            text = "Qalladze keyboard Settings"
            textSize = 20f
            setPadding(0, 0, 0, 24)
        }
        root.addView(title)

        val enableBtn = Button(this).apply {
            text = "چالاککردنی کیبۆرد لە مۆبایل"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
            }
        }
        root.addView(enableBtn)

        val themeLabel = TextView(this).apply {
            text = "هەڵبژاردنی ڕەنگ (Theme):"
            textSize = 16f
            setPadding(0, 32, 0, 12)
        }
        root.addView(themeLabel)

        val themes = listOf(
            0 to "Default (خۆڵەمێشی کاڵ)",
            1 to "Theme 1",
            2 to "Theme 2",
            3 to "Theme 3",
            4 to "Theme 4",
            5 to "Theme 5",
            6 to "Theme 6",
            7 to "Theme 7",
            8 to "Theme 8",
            9 to "Theme 9",
            10 to "Theme 10"
        )

        for ((id, name) in themes) {
            val btn = Button(this).apply {
                text = name
                setOnClickListener {
                    prefs.edit().putInt("theme_id", id).apply()
                }
            }
            root.addView(btn)
        }

        scroll.addView(root)
        setContentView(scroll)
    }
}
