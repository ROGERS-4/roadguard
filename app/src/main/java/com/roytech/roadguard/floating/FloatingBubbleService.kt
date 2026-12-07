package com.roytech.roadguard.floating

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.roytech.roadguard.MainActivity
import com.roytech.roadguard.R
import com.roytech.roadguard.statistics.StatisticsManager
import com.roytech.roadguard.vpn.AdFilterVpnService

class FloatingBubbleService : Service() {

    private lateinit var windowManager: WindowManager
    private var bubbleView: View? = null
    private var panelView: View? = null
    private var isPanelOpen = false
    private var isProtectionActive = false

    private var initialX = 0
    private var initialY = 0
    private var initialTouchX = 0f
    private var initialTouchY = 0f

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(1002, buildNotification())
        setupBubble()
    }

    private fun setupBubble() {
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 100
            y = 200
        }

        // 1. Create the bubble programmatically (Circular & Translucent)
        val bubble = TextView(this).apply {
            text = "🛡️"
            textSize = 24f
            gravity = Gravity.CENTER
            setPadding(20, 20, 20, 20)
            
            // Set a translucent red background
            val drawable = GradientDrawable()
            drawable.shape = GradientDrawable.OVAL
            drawable.setColor(Color.parseColor("#CCFF263D")) // CC means 80% opacity
            drawable.setStroke(2, Color.WHITE) // White border
            background = drawable
        }

        // Drag logic
        bubble.setOnTouchListener(object : View.OnTouchListener {
            override fun onTouch(v: View, event: MotionEvent): Boolean {
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager.updateViewLayout(bubble, params)
                        return true
                    }
                    MotionEvent.ACTION_UP -> {
                        // If it wasn't a drag, treat as a click
                        if (Math.abs(event.rawX - initialTouchX) < 10 && Math.abs(event.rawY - initialTouchY) < 10) {
                            togglePanel()
                        }
                        return true
                    }
                }
                return false
            }
        })

        bubbleView = bubble
        windowManager.addView(bubbleView, params)
    }

    private fun togglePanel() {
        if (isPanelOpen) {
            closePanel()
        } else {
            openPanel()
        }
    }

    private fun openPanel() {
        isPanelOpen = true
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        // Create Panel Layout programmatically
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(60, 60, 60, 60)
            
            // Rounded corners for the panel
            val drawable = GradientDrawable()
            drawable.shape = GradientDrawable.RECTANGLE
            drawable.cornerRadius = 40f
            drawable.setColor(Color.parseColor("#EE15171D")) // Mostly solid dark
            drawable.setStroke(2, Color.parseColor("#FF263D"))
            background = drawable
        }

        val title = TextView(this).apply {
            text = "ROADGUARD CONTROLLER"
            setTextColor(Color.WHITE)
            textSize = 16f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val status = TextView(this).apply {
            text = if (isProtectionActive) "PROTECTION ACTIVE" else "PROTECTION INACTIVE"
            setTextColor(if (isProtectionActive) Color.parseColor("#27D17C") else Color.parseColor("#FF263D"))
            textSize = 14f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 30)
        }

        val toggleBtn = Button(this).apply {
            text = if (isProtectionActive) "DISABLE PROTECTION" else "ENABLE PROTECTION"
            setBackgroundColor(if (isProtectionActive) Color.parseColor("#FF263D") else Color.parseColor("#27D17C"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                toggleProtection()
                closePanel()
            }
        }

        val openBtn = Button(this).apply {
            text = "OPEN DASHBOARD"
            setBackgroundColor(Color.parseColor("#1C1F27"))
            setTextColor(Color.WHITE)
            setOnClickListener {
                openApp()
            }
        }

        val hideBtn = Button(this).apply {
            text = "HIDE CONTROLLER"
            setBackgroundColor(Color.TRANSPARENT)
            setTextColor(Color.parseColor("#A8ADB8"))
            setOnClickListener {
                // Completely stop the service and remove the bubble
                stopSelf()
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(toggleBtn)
        layout.addView(openBtn)
        layout.addView(hideBtn)

        panelView = layout
        windowManager.addView(panelView, params)
    }

    private fun closePanel() {
        isPanelOpen = false
        panelView?.let {
            windowManager.removeView(it)
            panelView = null
        }
    }

    private fun toggleProtection() {
        isProtectionActive = !isProtectionActive
        val intent = Intent(this, AdFilterVpnService::class.java).apply {
            action = if (isProtectionActive) AdFilterVpnService.ACTION_START else AdFilterVpnService.ACTION_STOP
        }
        if (isProtectionActive) startForegroundService(intent) else startService(intent)
        
        Toast.makeText(this, if (isProtectionActive) "Protection Enabled" else "Protection Disabled", Toast.LENGTH_SHORT).show()
    }

    private fun openApp() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
        closePanel()
    }

    override fun onDestroy() {
        super.onDestroy()
        bubbleView?.let { windowManager.removeView(it) }
        closePanel()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel("floating_channel", "Floating Controller", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        return Notification.Builder(this, "floating_channel")
            .setContentTitle("ROADGUARD Controller")
            .setContentText("Floating controller is active")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
    }

    override fun onBind(intent: Intent): IBinder? {
        return null
    }
}