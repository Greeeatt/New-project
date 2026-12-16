package ru.greeeatt.motog100pro

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs

class FloatingOverlayService : Service() {
    private var windowManager: WindowManager? = null
    private var bubble: TextView? = null
    private var initialX = 0
    private var initialY = 0
    private var downX = 0f
    private var downY = 0f
    private var moved = false

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (!Settings.canDrawOverlays(this)) {
            Toast.makeText(this, "Нет разрешения «Поверх других приложений».", Toast.LENGTH_LONG).show()
            stopSelf()
            return START_NOT_STICKY
        }
        showBubble()
        return START_NOT_STICKY
    }

    private fun showBubble() {
        if (bubble != null) return
        val density = resources.displayMetrics.density
        val size = (58 * density).toInt()
        val view = TextView(this).apply {
            text = "M"; textSize = 22f; setTextColor(Color.rgb(7, 18, 19))
            typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER; elevation = 12f * density
            background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.rgb(101, 214, 178))
                setStroke((2 * density).toInt(), Color.rgb(220, 255, 241))
            }
            contentDescription = "Открыть следующую техническую статью Moto G100 Pro"
        }
        val layout = WindowManager.LayoutParams(
            size, size, WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = (resources.displayMetrics.widthPixels * 0.78f).toInt()
            y = (resources.displayMetrics.heightPixels * 0.38f).toInt()
        }
        view.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    downX = event.rawX; downY = event.rawY
                    initialX = layout.x; initialY = layout.y; moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dx = (event.rawX - downX).toInt()
                    val dy = (event.rawY - downY).toInt()
                    if (abs(dx) + abs(dy) > (8 * density).toInt()) moved = true
                    if (moved) {
                        layout.x = initialX + dx; layout.y = initialY + dy
                        try { windowManager?.updateViewLayout(view, layout) } catch (_: Exception) {}
                    }
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved && abs(event.rawX - downX) + abs(event.rawY - downY) < 12 * density) {
                        openNextArticle()
                    }
                    true
                }
                else -> true
            }
        }
        try {
            windowManager?.addView(view, layout)
            bubble = view
        } catch (_: Exception) {
            stopSelf()
        }
    }

    private fun openNextArticle() {
        val next = ArticlePicker.next(this)
        removeBubble()
        stopForeground(STOP_FOREGROUND_REMOVE)
        val articleIntent = Intent(this, ArticleActivity::class.java)
            .putExtra(ArticleActivity.EXTRA_ID, next.id)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        startActivity(articleIntent)
        stopSelf()
    }

    private fun removeBubble() {
        bubble?.let { try { windowManager?.removeView(it) } catch (_: Exception) {} }
        bubble = null
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(CHANNEL_ID, "Плавающий технический кружок",
                NotificationManager.IMPORTANCE_LOW)
            channel.description = "Уведомление работающего плавающего ярлыка"
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or
            (if (Build.VERSION.SDK_INT >= 23) PendingIntent.FLAG_IMMUTABLE else 0)
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java), flags)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setContentIntent(open).setOngoing(true).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
                .setSmallIcon(android.R.drawable.ic_menu_info_details)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setContentIntent(open).setOngoing(true).build()
        }
    }

    override fun onDestroy() {
        removeBubble()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "moto_reference_overlay"
        private const val NOTIFICATION_ID = 2107
    }
}
