package com.example.mt5smartoverlay

import android.app.Service
import android.content.Intent
import android.graphics.PixelFormat
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView

class OverlayService : Service() {
    private lateinit var wm: WindowManager
    private var panel: View? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (panel != null) return START_NOT_STICKY
        wm = getSystemService(WINDOW_SERVICE) as WindowManager

        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 14, 18, 14)
            setBackgroundColor(0xEE17212B.toInt())
        }
        val header = TextView(this).apply {
            text = "MT5 SMART OVERLAY   ⋮"
            textSize = 14f
            setTextColor(0xFFFFFFFF.toInt())
            setPadding(4, 4, 4, 12)
        }
        val info = TextView(this).apply {
            text = "XAUUSD: بانتظار مصدر بيانات موثوق\nBOS: --     CHoCH: --\nFVG: لم يتم الحساب\nOrder Block: لم يتم الحساب\nEntry / SL / TP: غير متاح\n\nهذه لوحة تجريبية؛ لا تعرض إشارات تداول."
            textSize = 13f
            setTextColor(0xFFFFFFFF.toInt())
        }
        val close = TextView(this).apply {
            text = "إخفاء ×"
            textSize = 13f
            setTextColor(0xFFFFCC80.toInt())
            setPadding(4, 12, 4, 4)
            setOnClickListener { stopSelf() }
        }
        box.addView(header)
        box.addView(info)
        box.addView(close)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 30
            y = 180
        }

        var startX = 0
        var startY = 0
        var touchX = 0f
        var touchY = 0f
        header.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startX = params.x; startY = params.y
                    touchX = event.rawX; touchY = event.rawY
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    params.x = startX + (event.rawX - touchX).toInt()
                    params.y = startY + (event.rawY - touchY).toInt()
                    wm.updateViewLayout(box, params)
                    true
                }
                else -> false
            }
        }

        wm.addView(box, params)
        panel = box
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        panel?.let { try { wm.removeView(it) } catch (_: Exception) {} }
        panel = null
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null
}
