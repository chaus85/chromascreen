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

class ColorOverlayService : Service() {
    companion object { const val ACTION_UPDATE = "fr.chromascreen.UPDATE"; private const val CHANNEL = "chromascreen_filter" }
    private lateinit var windowManager: WindowManager
    private var overlay: FrameLayout? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        val notification: Notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, CHANNEL).setContentTitle("ChromaScreen actif")
                .setContentText("Le filtre de couleur est appliqué à l’écran.")
                .setSmallIcon(android.R.drawable.ic_menu_view).setOngoing(true).build()
        } else Notification.Builder(this).setContentTitle("ChromaScreen actif")
            .setSmallIcon(android.R.drawable.ic_menu_view).build()
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7, notification, android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE)
        } else startForeground(7, notification)
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) { stopSelf(); return START_NOT_STICKY }
        if (overlay == null) {
            overlay = FrameLayout(this)
            val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                       else WindowManager.LayoutParams.TYPE_SYSTEM_ALERT
            val params = WindowManager.LayoutParams(
                WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT,
                type,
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
        val strength = prefs.getInt("strength", 18).coerceIn(0, 35)
        val rgb = Color.HSVToColor(floatArrayOf(hue, 0.85f, 1f))
        val tint = Color.argb((strength / 100f * 255).toInt(), Color.red(rgb), Color.green(rgb), Color.blue(rgb))
        overlay?.setBackgroundColor(tint)
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= 26) {
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel(CHANNEL, "Filtre ChromaScreen", NotificationManager.IMPORTANCE_LOW))
        }
    }

    override fun onDestroy() {
        overlay?.let { windowManager.removeView(it) }
        overlay = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
