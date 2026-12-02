package com.example.assistant

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import android.widget.*

class MainActivity : Activity() {
    lateinit var out: TextView
    var tts: TextToSpeech? = null

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = getSharedPreferences("p", 0)
        tts = TextToSpeech(this) {}
        val key = EditText(this).apply { hint = "Claude API key"; setText(p.getString("key", "")) }
        fun btn(t: String, f: () -> Unit) = Button(this).apply { text = t; setOnClickListener { f() } }
        out = TextView(this).apply { textSize = 16f }
        val l = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 64, 32, 32)
            addView(key)
            addView(btn("Key save karo") { p.edit().putString("key", key.text.toString().trim()).apply() })
            addView(btn("Notification access do") {
                startActivity(Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"))
            })
            addView(btn("Bolo (voice)") {
                startActivityForResult(
                    Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
                        .putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM), 1
                )
            })
            addView(btn("Draft bhejo") { MsgListener.send(this@MainActivity) })
            addView(out)
        }
        setContentView(ScrollView(this).apply { addView(l) })
    }

    override fun onResume() {
        super.onResume()
        out.text = getSharedPreferences("p", 0).getString("last", "Abhi koi message nahi aaya")
    }

    override fun onActivityResult(rc: Int, res: Int, d: Intent?) {
        super.onActivityResult(rc, res, d)
        val said = d?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull() ?: return
        val key = getSharedPreferences("p", 0).getString("key", "") ?: ""
        out.text = "Aap: $said\n\nSoch raha hoon..."
        Thread {
            val r = Claude.ask(
                key,
                "Tum mera dostana personal assistant ho. Chhota, natural jawab do, usi zubaan mein jis mein sawal hai.",
                said
            )
            runOnUiThread {
                out.text = "Aap: $said\n\n$r"
                tts?.speak(r, TextToSpeech.QUEUE_FLUSH, null, "x")
            }
        }.start()
    }
}
