package fr.chromascreen

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.FrameLayout
import android.view.View

class ColorOverlayService : Service() {
    companion object { const val ACTION_UPDATE = "fr.chromascreen.UPDATE"; private const val CHANNEL = "chromascreen_filter" }
    private lateinit var windowManager: WindowManager
    private var overlay: FrameLayout? = null
    private var tintView: View? = null
    private var dimView: View? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification: Notification = Notification.Builder(this, CHANNEL)
            .setContentTitle("ChromaScreen actif")
            .setContentText("Le filtre de couleur est appliqué à l’écran.")
            .setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else startForeground(7, notification)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (overlay == null) {
            overlay = FrameLayout(this)
            tintView = View(this)
            dimView = View(this)
            overlay!!.addView(tintView, FrameLayout.LayoutParams(-1, -1))
            overlay!!.addView(dimView, FrameLayout.LayoutParams(-1, -1))
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                    WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT
            ).apply { gravity = Gravity.TOP or Gravity.START }
            windowManager.addView(overlay, params)
        }
        updateTint()
        return START_STICKY
    }

    private fun updateTint() {
        val prefs = getSharedPreferences("filter", MODE_PRIVATE)
        val hue = prefs.getFloat("hue", 35f)
        val strength = prefs.getInt("strength", 45).coerceIn(0, 100)
        val dim = prefs.getInt("dim", 0).coerceIn(0, 60)
        val rgb = Color.HSVToColor(floatArrayOf(hue, 0.85f, 1f))
        tintView?.setBackgroundColor(Color.argb((strength / 100f * 255).toInt(), Color.red(rgb), Color.green(rgb), Color.blue(rgb)))
        dimView?.setBackgroundColor(Color.argb((dim / 100f * 255).toInt(), 0, 0, 0))
    }

    private fun createNotificationChannel() {
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel(CHANNEL, "Filtre ChromaScreen", NotificationManager.IMPORTANCE_LOW))
    }

    override fun onDestroy() {
        overlay?.let { windowManager.removeView(it) }
        overlay = null; tintView = null; dimView = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
