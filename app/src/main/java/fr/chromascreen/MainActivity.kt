package fr.chromascreen

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("filter", MODE_PRIVATE) }
    private var hue = 35f
    private var strength = 18
    private lateinit var preview: View
    private lateinit var hueLabel: TextView
    private lateinit var strengthLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hue = prefs.getFloat("hue", 35f)
        strength = prefs.getInt("strength", 18)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 36, 28, 28)
            setBackgroundColor(Color.rgb(248, 247, 252))
        }
        fun label(value: String, size: Float = 16f) = TextView(this).apply {
            text = value; textSize = size; setTextColor(Color.rgb(35, 35, 45))
        }
        layout.addView(label("ChromaScreen", 28f))
        layout.addView(label("Personnalise la teinte de tout l’écran."))
        preview = View(this).apply { background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = 28f; setColor(Color.rgb(255,255,255))
            setStroke(2, Color.LTGRAY)
        } }
        layout.addView(preview, LinearLayout.LayoutParams(-1, 100).apply { topMargin = 24; bottomMargin = 20 })

        hueLabel = label("Teinte : ${hue.toInt()}°")
        layout.addView(hueLabel)
        val hueBar = SeekBar(this).apply { max = 359; progress = hue.toInt() }
        layout.addView(hueBar)
        hueBar.setOnSeekBarChangeListener(listener { value ->
            hue = value.toFloat(); hueLabel.text = "Teinte : ${value}°"; saveAndRefresh()
        })

        strengthLabel = label("Intensité : $strength %")
        layout.addView(strengthLabel)
        val strengthBar = SeekBar(this).apply { max = 35; progress = strength }
        layout.addView(strengthBar)
        strengthBar.setOnSeekBarChangeListener(listener { value ->
            strength = value; strengthLabel.text = "Intensité : $value %"; saveAndRefresh()
        })

        val apply = Button(this).apply { text = "Activer le filtre" }
        layout.addView(apply, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24 })
        apply.setOnClickListener { enableFilter() }

        val stop = Button(this).apply { text = "Désactiver le filtre" }
        layout.addView(stop, LinearLayout.LayoutParams(-1, -2))
        stop.setOnClickListener { stopService(Intent(this, ColorOverlayService::class.java)) }

        layout.addView(label("Le filtre est une surcouche visuelle. Certaines fenêtres sécurisées, vidéos protégées ou éléments système peuvent ne pas être teintés.", 13f),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = 22 })
        setContentView(layout)
        updatePreview()
    }

    private fun listener(onValue: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { if (fromUser) onValue(progress) }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun saveAndRefresh() {
        prefs.edit().putFloat("hue", hue).putInt("strength", strength).apply()
        updatePreview()
        if (Settings.canDrawOverlays(this)) {
            startService(Intent(this, ColorOverlayService::class.java).setAction(ColorOverlayService.ACTION_UPDATE))
        }
    }

    private fun updatePreview() {
        val c = Color.HSVToColor(floatArrayOf(hue, 0.85f, 1f))
        preview.background = android.graphics.drawable.GradientDrawable().apply {
            cornerRadius = 28f; setColor(c); setStroke(2, Color.DKGRAY)
        }
    }

    private fun enableFilter() {
        if (!Settings.canDrawOverlays(this)) {
            val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
            startActivity(intent)
            return
        }
        val intent = Intent(this, ColorOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
    }

    override fun onResume() { super.onResume() }
}
