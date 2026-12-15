package com.baizid.netbalance

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.graphics.drawable.IconCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Foreground service that keeps a persistent notification showing:
 * - Remaining MB in the SIM (manual USSD-checked balance minus measured usage)
 * - MB used since mobile data was turned on (current session)
 * - Live download / upload speed (also drawn into the status-bar icon)
 */
class MonitorService : Service() {

    private val scope = CoroutineScope(Dispatchers.Default)
    private var job: Job? = null
    private var sessionBaseline: Long = 0
    private var sessionStartTime: Long = 0
    private var lastRx: Long = 0
    private var lastTx: Long = 0
    private var paused = false
    private var dataOn = false
    private lateinit var connectivityManager: ConnectivityManager

    private val networkCallback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            // Mobile data turned on: show notification, start new session.
            dataOn = true
            sessionBaseline = Prefs.mobileBytes()
            sessionStartTime = System.currentTimeMillis()
            getSharedPreferences("data_monitor", Context.MODE_PRIVATE)
                .edit().putLong("widget_session_baseline", sessionBaseline).apply()
            lastRx = Prefs.mobileRx()
            lastTx = Prefs.mobileTx()
            startForeground(NOTIFICATION_ID, buildNotification(0, 0))
        }

        override fun onLost(network: Network) {
            // Keep the service in foreground so Android does not kill it;
            // show a small "data off" notification instead of removing it.
            dataOn = false
            val nm = getSystemService(NotificationManager::class.java)
            nm.notify(NOTIFICATION_ID, buildNotification(0, 0))
        }

        override fun onUnavailable() {
            dataOn = false
        }
    }

    private fun isCellularDataOn(): Boolean {
        val network = connectivityManager.activeNetwork ?: return false
        val caps = connectivityManager.getNetworkCapabilities(network) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    override fun onCreate() {
        super.onCreate()
        createChannel()
        connectivityManager =
            getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val request = NetworkRequest.Builder()
            .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
            .build()
        connectivityManager.registerNetworkCallback(request, networkCallback)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_PAUSE -> paused = true
            ACTION_RESUME -> paused = false
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
        }
        if (job == null) {
            sessionBaseline = Prefs.mobileBytes()
            sessionStartTime = System.currentTimeMillis()
            getSharedPreferences("data_monitor", Context.MODE_PRIVATE)
                .edit().putLong("widget_session_baseline", sessionBaseline).apply()
            lastRx = Prefs.mobileRx()
            lastTx = Prefs.mobileTx()
            dataOn = isCellularDataOn()
            startForeground(NOTIFICATION_ID, buildNotification(0, 0))
            job = scope.launch {
                while (true) {
                    delay(1000)
                    val rx = Prefs.mobileRx()
                    val tx = Prefs.mobileTx()
                    val downSpeed = (rx - lastRx).coerceAtLeast(0)
                    val upSpeed = (tx - lastTx).coerceAtLeast(0)
                    lastRx = rx
                    lastTx = tx
                    if (!paused && dataOn) {
                        val nm = getSystemService(NotificationManager::class.java)
                        nm.notify(NOTIFICATION_ID, buildNotification(downSpeed, upSpeed))
                        checkWarnings()
                        NetBalanceWidget.refresh(this@MonitorService)
                    }
                }
            }
        }
        return START_STICKY
    }


    /** 50/75/90% usage warnings and pack-expiry reminder, once each. */
    private fun checkWarnings() {
        val bn = Settings.isBangla(this)
        val entered = Prefs.enteredBalanceMb(this) ?: 0.0
        val remaining = Prefs.remainingMb(this) ?: 0.0
        if (entered > 0 && remaining in 0.0..500.0 &&
            !Settings.warningSent(this, 500)
        ) {
            Settings.markWarningSent(this, 500)
            alert(
                6000,
                if (bn) "ডাটা শেষ হয়ে আসছে" else "Data running low",
                if (bn) "মাত্র ${formatMb(remaining)} বাকি আছে"
                else "Only ${formatMb(remaining)} left"
            )
        }
        if (entered > 0) {
            val usedPercent = ((entered - remaining) / entered * 100).toInt()
            for (threshold in listOf(90, 75, 50)) {
                if (usedPercent >= threshold && !Settings.warningSent(this, threshold)) {
                    Settings.markWarningSent(this, threshold)
                    alert(
                        2000 + threshold,
                        if (bn) "সতর্কতা: $threshold% ডাটা শেষ"
                        else "Data warning: $threshold% used",
                        if (bn) "বাকি ${formatMb(remaining)} / ${formatMb(entered)}"
                        else "Remaining ${formatMb(remaining)} of ${formatMb(entered)}"
                    )
                    break
                }
            }
        }
        // Daily limit warning, once per day.
        val limitMb = Extras.dailyLimitMb(this)
        val todayStart = Stats.startOfToday()
        if (limitMb > 0 && Extras.limitWarnedDay(this) != todayStart) {
            val todayMb = Stats.todayMobile(this) / 1024.0 / 1024.0
            if (todayMb >= limitMb) {
                Extras.markLimitWarned(this, todayStart)
                alert(
                    4000,
                    if (bn) "লিমিট শেষ" else "Limit reached",
                    if (bn) "আজ ${formatMb(todayMb)} ব্যবহার হয়েছে, লিমিট ছিল ${formatMb(limitMb)}"
                    else "Today used ${formatMb(todayMb)} of ${formatMb(limitMb)} limit"
                )
            }
        }
        val expiry = Settings.expiryMillis(this)
        if (expiry > 0 && !Settings.expiryWarned(this)) {
            val oneDay = 24L * 60 * 60 * 1000
            if (expiry - System.currentTimeMillis() in 0..oneDay) {
                Settings.markExpiryWarned(this)
                alert(
                    3000,
                    if (bn) "প্যাকের মেয়াদ শেষ হয়ে আসছে" else "Data pack expires soon",
                    if (bn) "১ দিনের মধ্যে মেয়াদ শেষ। বাকি ${formatMb(remaining)}"
                    else "Your pack expires within 1 day. Remaining ${formatMb(remaining)}"
                )
            }
        }
    }

    private fun alert(id: Int, title: String, text: String) {
        val openIntent = PendingIntent.getActivity(
            this, id,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(this, ALERT_CHANNEL_ID)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()
        getSystemService(NotificationManager::class.java).notify(id, notification)
    }

    private fun buildNotification(downSpeed: Long, upSpeed: Long): Notification {
        val operator = Prefs.loadOperator(this)
        val remaining = Prefs.remainingMb(this)
        val sessionBytes = (Prefs.mobileBytes() - sessionBaseline).coerceAtLeast(0)
        val sessionMinutes = ((System.currentTimeMillis() - sessionStartTime) / 60000)
            .coerceAtLeast(0)

        val bn = Settings.isBangla(this)
        val title = if (!dataOn) {
            if (bn) "NETLO • ডাটা বন্ধ" else "NETLO • Data off"
        } else if (remaining != null) {
            if (bn) "বাকি: ${formatMb(remaining)}  •  সেশন: ${formatBytes(sessionBytes)}"
            else "Remaining: ${formatMb(remaining)}  •  Session: ${formatBytes(sessionBytes)}"
        } else {
            if (bn) "সেশন: ${formatBytes(sessionBytes)}  •  ব্যালেন্স বসানো হয়নি"
            else "Session: ${formatBytes(sessionBytes)}  •  Balance not set"
        }
        val text = "↓ ${formatSpeed(downSpeed)}   ↑ ${formatSpeed(upSpeed)}" +
            "   •   ${operator.displayName}   •   ${sessionMinutes} min"

        val openIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )
        val pauseResumeIntent = PendingIntent.getService(
            this, 1,
            Intent(this, MonitorService::class.java).setAction(
                if (paused) ACTION_RESUME else ACTION_PAUSE
            ),
            PendingIntent.FLAG_IMMUTABLE
        )
        val stopIntent = PendingIntent.getService(
            this, 2,
            Intent(this, MonitorService::class.java).setAction(ACTION_STOP),
            PendingIntent.FLAG_IMMUTABLE
        )

        val entered = Prefs.enteredBalanceMb(this)
        val progressPercent = if (entered != null && entered > 0 && remaining != null) {
            ((remaining / entered) * 100).toInt().coerceIn(0, 100)
        } else 0
        val views = android.widget.RemoteViews(packageName, R.layout.notification_netlo)
        views.setTextViewText(R.id.notif_title, title)
        views.setTextViewText(R.id.notif_text, text)
        views.setProgressBar(R.id.notif_progress, 100, progressPercent, false)
        views.setTextViewText(
            R.id.notif_pause,
            if (bn) {
                if (paused) "চালু করো" else "থামাও"
            } else {
                if (paused) "Resume" else "Pause"
            }
        )
        views.setTextViewText(
            R.id.notif_stop,
            if (bn) "বন্ধ করো" else "Stop"
        )
        views.setOnClickPendingIntent(R.id.notif_pause, pauseResumeIntent)
        views.setOnClickPendingIntent(R.id.notif_stop, stopIntent)
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(IconCompat.createWithBitmap(speedIcon(downSpeed)))
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.DecoratedCustomViewStyle())
            .setCustomContentView(views)
            .setCustomBigContentView(views)
            .setColor(0xFF0B3D2E.toInt())
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(openIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    /** Draws the download speed as the status-bar icon text. */
    private fun speedIcon(bytesPerSec: Long): Bitmap {
        val label = when {
            bytesPerSec >= 1024 * 1024 ->
                String.format("%.1fM", bytesPerSec / (1024.0 * 1024.0))
            bytesPerSec >= 1024 ->
                String.format("%.0fK", bytesPerSec / 1024.0)
            else -> "0K"
        }
        val bitmap = Bitmap.createBitmap(96, 96, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textAlign = Paint.Align.CENTER
            textSize = if (label.length > 4) 34f else 42f
            isFakeBoldText = true
        }
        canvas.drawText(label, 48f, 62f, paint)
        return bitmap
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Data Monitor",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Remaining data, session usage and live speed"
                setShowBadge(false)
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(channel)
            val alertChannel = NotificationChannel(
                ALERT_CHANNEL_ID,
                "Data Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Limit and low data alerts with sound"
                val sound = android.media.RingtoneManager.getDefaultUri(
                    android.media.RingtoneManager.TYPE_NOTIFICATION
                )
                setSound(
                    sound,
                    android.media.AudioAttributes.Builder()
                        .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                        .setContentType(
                            android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION
                        )
                        .build()
                )
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 500, 200, 500, 200, 500)
            }
            getSystemService(NotificationManager::class.java)
                .createNotificationChannel(alertChannel)
        }
    }

    override fun onDestroy() {
        job?.cancel()
        job = null
        connectivityManager.unregisterNetworkCallback(networkCallback)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val CHANNEL_ID = "data_monitor"
        const val ALERT_CHANNEL_ID = "netlo_alerts_v2"
        private const val NOTIFICATION_ID = 1001
        const val ACTION_PAUSE = "com.baizid.netbalance.PAUSE"
        const val ACTION_RESUME = "com.baizid.netbalance.RESUME"
        const val ACTION_STOP = "com.baizid.netbalance.STOP"

        fun start(context: Context) {
            val intent = Intent(context, MonitorService::class.java)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }

        fun stop(context: Context) {
            context.stopService(Intent(context, MonitorService::class.java))
        }
    }
}
