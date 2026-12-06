package com.impulse.gaming.overlay

import android.app.NotificationManager
import android.content.Context
import android.graphics.PixelFormat
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.LinearLayout

class OverlayManager(private val context: Context) {

    private val wm = context.getSystemService(WindowManager::class.java)
    private val nm = context.getSystemService(NotificationManager::class.java)
    private var view: View? = null

    fun show() {
        if (view != null || !Settings.canDrawOverlays(context)) return

        val panel = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(0xCC000000.toInt())
            setPadding(12, 12, 12, 12)
        }

        val dndBtn = Button(context).apply {
            text = "DND"
            setOnClickListener {
                if (!nm.isNotificationPolicyAccessGranted) return@setOnClickListener
                val on = nm.currentInterruptionFilter == NotificationManager.INTERRUPTION_FILTER_NONE
                nm.setInterruptionFilter(
                    if (on) NotificationManager.INTERRUPTION_FILTER_ALL
                    else NotificationManager.INTERRUPTION_FILTER_NONE
                )
            }
        }
        val closeBtn = Button(context).apply {
            text = "Hide"
            setOnClickListener { hide() }
        }
        panel.addView(dndBtn)
        panel.addView(closeBtn)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply { gravity = Gravity.START or Gravity.CENTER_VERTICAL }

        wm.addView(panel, params)
        view = panel
    }

    fun hide() {
        view?.let { wm.removeView(it) }
        view = null
    }
}