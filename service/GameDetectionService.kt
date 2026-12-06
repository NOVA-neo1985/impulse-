package com.impulse.gaming.service

import android.app.*
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.IBinder
import androidx.core.app.ServiceCompat
import com.impulse.gaming.data.GameRepository
import com.impulse.gaming.overlay.OverlayManager
import kotlinx.coroutines.*

class GameDetectionService : Service() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private lateinit var repo: GameRepository
    private lateinit var overlay: OverlayManager
    private lateinit var nm: NotificationManager
    private var inGame = false
    private var previousFilter = NotificationManager.INTERRUPTION_FILTER_ALL

    override fun onCreate() {
        super.onCreate()
        repo = GameRepository(this)
        overlay = OverlayManager(this)
        nm = getSystemService(NotificationManager::class.java)

        nm.createNotificationChannel(
            NotificationChannel("impulse", "Impulse Gaming", NotificationManager.IMPORTANCE_LOW)
        )
        val notification = Notification.Builder(this, "impulse")
            .setContentTitle("Impulse Gaming is running")
            .setSmallIcon(android.R.drawable.ic_media_play)
            .build()
        ServiceCompat.startForeground(
            this, 1, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
        )

        scope.launch {
            while (isActive) {
                tick()
                delay(1500)
            }
        }
    }

    private fun tick() {
        val fg = getForegroundApp(this) ?: return
        val isGame = fg in repo.getGames()
        if (isGame == inGame) return
        inGame = isGame
        if (isGame) enableGameMode() else disableGameMode()
    }

    private fun enableGameMode() {
        if (nm.isNotificationPolicyAccessGranted) {
            previousFilter = nm.currentInterruptionFilter
            nm.setInterruptionFilter(NotificationManager.INTERRUPTION_FILTER_NONE)
        }
        overlay.show()
    }

    private fun disableGameMode() {
        if (nm.isNotificationPolicyAccessGranted) nm.setInterruptionFilter(previousFilter)
        overlay.hide()
    }

    override fun onDestroy() {
        if (inGame) disableGameMode()
        scope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}

fun getForegroundApp(context: Context): String? {
    val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val now = System.currentTimeMillis()
    val events = usm.queryEvents(now - 5000, now)
    val e = UsageEvents.Event()
    var last: String? = null
    while (events.hasNextEvent()) {
        events.getNextEvent(e)
        if (e.eventType == UsageEvents.Event.ACTIVITY_RESUMED) last = e.packageName
    }
    return last
}