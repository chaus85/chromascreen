package fr.chromascreen

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.TextView

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("filter", MODE_PRIVATE) }
    private var hue = 35f
    private var strength = 65
    private var dim = 0
    private lateinit var preview: View
    private lateinit var hueLabel: TextView
    private lateinit var strengthLabel: TextView
    private lateinit var dimLabel: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hue = prefs.getFloat("hue", 35f)
        strength = prefs.getInt("strength", 65).coerceIn(0, 100)
        dim = prefs.getInt("dim", 0).coerceIn(0, 85)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(24, 28, 24, 28)
            setBackgroundColor(Color.rgb(248, 247, 252))
        }
        fun label(value: String, size: Float = 16f) = TextView(this).apply {
            text = value; textSize = size; setTextColor(Color.rgb(35, 35, 45))
        }
        fun addSectionTitle(value: String) {
            content.addView(label(value, 18f), LinearLayout.LayoutParams(-1, -2).apply { topMargin = 20 })
        }
        content.addView(label("ChromaScreen", 29f))
        content.addView(label("Filtre de teinte personnalisable", 15f))
        preview = View(this).apply {
            background = GradientDrawable().apply { cornerRadius = 24f; setColor(Color.WHITE); setStroke(2, Color.LTGRAY) }
        }
        content.addView(preview, LinearLayout.LayoutParams(-1, 84).apply { topMargin = 20; bottomMargin = 8 })

        addSectionTitle("Température de couleur")
        hueLabel = label("Teinte : ${hue.toInt()}°")
        content.addView(hueLabel)
        val hueBar = SeekBar(this).apply { max = 359; progress = hue.toInt() }
        content.addView(hueBar)
        hueBar.setOnSeekBarChangeListener(listener { value ->
            hue = value.toFloat(); hueLabel.text = "Teinte : ${value}°"; saveAndRefresh()
        })

        val presets = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; gravity = Gravity.CENTER }
        listOf("Jaune" to 48f, "Ambre" to 32f, "Orange" to 20f, "Rouge" to 5f).forEach { (name, value) ->
            presets.addView(Button(this).apply {
                text = name; textSize = 11f
                setOnClickListener { hue = value; hueBar.progress = value.toInt(); hueLabel.text = "Teinte : ${value.toInt()}°"; saveAndRefresh() }
            }, LinearLayout.LayoutParams(0, -2, 1f))
        }
        content.addView(presets)

        addSectionTitle("Intensité du filtre")
        strengthLabel = label("Intensité : $strength %")
        content.addView(strengthLabel)
        val strengthBar = SeekBar(this).apply { max = 100; progress = strength }
        content.addView(strengthBar)
        strengthBar.setOnSeekBarChangeListener(listener { value ->
            strength = value; strengthLabel.text = "Intensité : $value %"; saveAndRefresh()
        })
        content.addView(label("Léger  •  Moyen  •  Fort  •  Maximum", 12f))

        addSectionTitle("Atténuation supplémentaire")
        dimLabel = label("Assombrissement : $dim %")
        content.addView(dimLabel)
        val dimBar = SeekBar(this).apply { max = 85; progress = dim }
        content.addView(dimBar)
        dimBar.setOnSeekBarChangeListener(listener { value ->
            dim = value; dimLabel.text = "Assombrissement : $value %"; saveAndRefresh()
        })

        val apply = Button(this).apply { text = "Activer le filtre" }
        content.addView(apply, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 24 })
        apply.setOnClickListener { enableFilter() }
        val stop = Button(this).apply { text = "Désactiver le filtre" }
        content.addView(stop)
        stop.setOnClickListener { stopService(Intent(this, ColorOverlayService::class.java)) }

        addSectionTitle("Pour réduire davantage la lumière bleue")
        content.addView(label("Active aussi le réglage natif Confort des yeux de ColorOS dans Paramètres > Écran et luminosité. Il agit au niveau du système et complète ChromaScreen.", 14f))
        val settings = Button(this).apply { text = "Ouvrir les réglages d’affichage" }
        content.addView(settings, LinearLayout.LayoutParams(-1, -2).apply { topMargin = 8 })
        settings.setOnClickListener { startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS)) }

        content.addView(label("Limite Android : certaines barres système (notamment la barre d’état et la navigation), fenêtres sécurisées et certains contenus vidéo sont dessinés au-dessus ou en dehors des surcouches d’applications. Sans privilèges système/root, aucune application classique ne peut garantir une teinte sur chaque pixel. Le curseur agit au maximum permis par la surcouche.", 12f),
            LinearLayout.LayoutParams(-1, -2).apply { topMargin = 20 })
        val scroll = ScrollView(this).apply { addView(content) }
        setContentView(scroll)
        updatePreview()
    }

    private fun listener(onValue: (Int) -> Unit) = object : SeekBar.OnSeekBarChangeListener {
        override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { if (fromUser) onValue(progress) }
        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
    }

    private fun saveAndRefresh() {
        prefs.edit().putFloat("hue", hue).putInt("strength", strength).putInt("dim", dim).apply()
        updatePreview()
        if (Settings.canDrawOverlays(this)) {
            val intent = Intent(this, ColorOverlayService::class.java).setAction(ColorOverlayService.ACTION_UPDATE)
            if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
        }
    }

    private fun updatePreview() {
        val c = Color.HSVToColor(floatArrayOf(hue, 1f, 1f))
        preview.background = GradientDrawable().apply { cornerRadius = 24f; setColor(c); setStroke(2, Color.DKGRAY) }
    }

    private fun enableFilter() {
        if (!Settings.canDrawOverlays(this)) {
            startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName")))
            return
        }
        val intent = Intent(this, ColorOverlayService::class.java)
        if (Build.VERSION.SDK_INT >= 26) startForegroundService(intent) else startService(intent)
    }
}
