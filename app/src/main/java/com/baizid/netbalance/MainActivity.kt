package com.baizid.netbalance

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings as AndroidSettings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Dialpad
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.AutoMode
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** UI texts in Bangla / English. */
class Texts(private val bn: Boolean) {
    val dashboard get() = if (bn) "ডেটা ব্যবহারের ড্যাশবোর্ড" else "Data usage dashboard"
    val operatorSim get() = if (bn) "অপারেটর / সিম" else "Operator / SIM"
    val remainingData get() = if (bn) "অবশিষ্ট ডেটা" else "Remaining Data"
    val notSetYet get() = if (bn) "এখনো বসানো হয়নি" else "Not set yet"
    val notSet get() = if (bn) "বসানো হয়নি" else "Not set"
    val check get() = if (bn) "চেক" else "Check"
    val offers get() = if (bn) "অফার" else "Offers"
    val setBalance get() = if (bn) "ব্যালেন্স বসাও" else "Set Balance"
    val sessionUsage get() = if (bn) "সেশন খরচ" else "Session Usage"
    val remaining get() = if (bn) "অবশিষ্ট" else "Remaining"
    val download get() = if (bn) "ডাউনলোড" else "Download"
    val upload get() = if (bn) "আপলোড" else "Upload"
    val speedTest get() = if (bn) "স্পিড টেস্ট" else "Speed Test"
    val testing get() = if (bn) "মাপা হচ্ছে..." else "Testing..."
    val usageHistory get() = if (bn) "ব্যবহারের হিসাব" else "Usage History"
    val today get() = if (bn) "আজ" else "Today"
    val thisWeek get() = if (bn) "এই সপ্তাহ" else "This Week"
    val thisMonth get() = if (bn) "এই মাস" else "This Month"
    val wifiToday get() = if (bn) "আজ Wi-Fi" else "Wi-Fi Today"
    val last7Days get() = if (bn) "শেষ ৭ দিন (মোবাইল ডেটা)" else "Last 7 days (mobile data)"
    val topApps get() = if (bn) "সব অ্যাপের হিসাব (আজ)" else "All apps usage (today)"
    val grantUsage get() = if (bn) "হিসাব দেখতে Usage Access অনুমতি দাও" else "Grant Usage Access to see history"
    val grant get() = if (bn) "অনুমতি দাও" else "Grant"
    val startMonitor get() = if (bn) "নোটিফিকেশন মনিটর চালু করো" else "Start Notification Monitor"
    val stopMonitor get() = if (bn) "নোটিফিকেশন মনিটর বন্ধ করো" else "Stop Notification Monitor"
    val startFloating get() = if (bn) "Floating স্পিড চালু করো" else "Start Floating Speed"
    val stopFloating get() = if (bn) "Floating স্পিড বন্ধ করো" else "Stop Floating Speed"
    val expiry get() = if (bn) "মেয়াদ" else "Expires"
    val home get() = if (bn) "হোম" else "Home"
    val history get() = if (bn) "হিসাব" else "History"
    val speed get() = if (bn) "স্পিড" else "Speed"
    val note get() = if (bn)
        "নোটিফিকেশনে অবশিষ্ট MB, ডাটা অন করার পরের খরচ আর লাইভ স্পিড দেখাবে।"
    else
        "The notification shows remaining MB, session usage and live speed."
}

class MainActivity : ComponentActivity() {

    private val notificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                this, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            var darkTheme by remember { mutableStateOf<Boolean?>(null) }
            val useDark = darkTheme ?: isSystemInDarkTheme()
            MaterialTheme(colorScheme = if (useDark) darkColorScheme() else lightColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var showSplash by remember { mutableStateOf(true) }
                    LaunchedEffect(Unit) {
                        delay(1500)
                        showSplash = false
                    }
                    if (showSplash) {
                        SplashScreen()
                    } else {
                        Dashboard(
                            darkTheme = useDark,
                            onToggleTheme = { darkTheme = !useDark }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        autoSetupPermissions()
    }

    private fun autoSetupPermissions() {
        val prefs = getSharedPreferences("netlo_setup", MODE_PRIVATE)
        if (prefs.getBoolean("setup_done", false)) return
        val usageOk = Stats.hasUsageAccess(this)
        val listenerOk = try {
            val enabled = android.provider.Settings.Secure.getString(
                contentResolver, "enabled_notification_listeners"
            ) ?: ""
            enabled.contains(packageName)
        } catch (e: Exception) {
            false
        }
        val overlayOk = android.provider.Settings.canDrawOverlays(this)
        val batteryOk = try {
            val pm = getSystemService(POWER_SERVICE) as android.os.PowerManager
            pm.isIgnoringBatteryOptimizations(packageName)
        } catch (e: Exception) {
            true
        }
        if (usageOk && listenerOk && overlayOk && batteryOk) {
            prefs.edit().putBoolean("setup_done", true).apply()
            return
        }
        val now = System.currentTimeMillis()
        val lastAsk = prefs.getLong("last_ask", 0L)
        if (now - lastAsk < 4000) return
        fun ask(key: String, intent: Intent): Boolean {
            if (prefs.getBoolean(key, false)) return false
            prefs.edit().putBoolean(key, true).putLong("last_ask", now).apply()
            return try {
                startActivity(intent)
                true
            } catch (e: Exception) {
                false
            }
        }
        when {
            !usageOk -> ask(
                "asked_usage",
                Intent(android.provider.Settings.ACTION_USAGE_ACCESS_SETTINGS)
            )
            !listenerOk -> ask(
                "asked_listener",
                Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
            )
            !overlayOk -> ask(
                "asked_overlay",
                Intent(
                    android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )
            )
            !batteryOk -> ask(
                "asked_battery",
                Intent(
                    android.provider.Settings
                        .ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                    Uri.parse("package:$packageName")
                )
            )
        }
        if (prefs.getBoolean("asked_usage", false) &&
            prefs.getBoolean("asked_listener", false) &&
            prefs.getBoolean("asked_overlay", false) &&
            prefs.getBoolean("asked_battery", false)
        ) {
            prefs.edit().putBoolean("setup_done", true).apply()
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Dashboard(darkTheme: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var bangla by remember { mutableStateOf(Settings.isBangla(context)) }
    val t = Texts(bangla)
    var operator by remember { mutableStateOf(Prefs.loadOperator(context)) }
    var monitoring by remember { mutableStateOf(false) }
    var floating by remember { mutableStateOf(false) }
    var showBalanceDialog by remember { mutableStateOf(false) }
    var speedTestResult by remember { mutableStateOf<String?>(null) }
    var speedTesting by remember { mutableStateOf(false) }
    var usageAccess by remember { mutableStateOf(Stats.hasUsageAccess(context)) }
    var tab by remember { mutableStateOf(0) }
    var speedHistory by remember { mutableStateOf<List<Long>>(emptyList()) }
    var showLimitDialog by remember { mutableStateOf(false) }
    var showHelp by remember { mutableStateOf(false) }
    var showCodes by remember { mutableStateOf(false) }

    var remainingMb by remember { mutableStateOf(Prefs.remainingMb(context)) }
    var enteredMb by remember { mutableStateOf(Prefs.enteredBalanceMb(context)) }
    var downSpeed by remember { mutableLongStateOf(0) }
    var upSpeed by remember { mutableLongStateOf(0) }
    var sessionBytes by remember { mutableLongStateOf(0) }
    val sessionBaseline = remember { Prefs.mobileBytes() }

    LaunchedEffect(Unit) {
        MonitorService.start(context)
        var lastRx = Prefs.totalRx()
        var lastTx = Prefs.totalTx()
        while (true) {
            delay(2000)
            val rx = Prefs.totalRx()
            val tx = Prefs.totalTx()
            downSpeed = (rx - lastRx).coerceAtLeast(0)
            upSpeed = (tx - lastTx).coerceAtLeast(0)
            lastRx = rx
            lastTx = tx
            sessionBytes = (Prefs.mobileBytes() - sessionBaseline).coerceAtLeast(0)
            remainingMb = Prefs.remainingMb(context)
            enteredMb = Prefs.enteredBalanceMb(context)
            usageAccess = Stats.hasUsageAccess(context)
            speedHistory = (speedHistory + downSpeed).takeLast(30)
        }
    }

    fun openOperatorApp(op: Operator) {
        val pkg = when (op) {
            Operator.GRAMEENPHONE -> "com.portonics.mygp"
            Operator.ROBI -> "net.omobio.robisc"
            Operator.AIRTEL -> "net.omobio.airtelsc"
            Operator.BANGLALINK -> "com.arena.banglalinkmela.app"
            Operator.TELETALK -> "teletalk.teletalkcustomerapp"
        }
        val launch = context.packageManager.getLaunchIntentForPackage(pkg)
        if (launch != null) {
            context.startActivity(launch)
        } else {
            try {
                context.startActivity(
                    Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg"))
                )
            } catch (e: Exception) {
                context.startActivity(
                    Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
                    )
                )
            }
        }
    }

    fun dial(code: String) {
        context.startActivity(
            Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode(code)))
        )
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = Color(0xFF0B3D2E),
                contentColor = Color.White
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFFFC107),
                    selectedTextColor = Color(0xFFFFC107),
                    unselectedIconColor = Color.White.copy(alpha = 0.75f),
                    unselectedTextColor = Color.White.copy(alpha = 0.75f),
                    indicatorColor = Color.White.copy(alpha = 0.15f)
                )
                NavigationBarItem(
                    selected = tab == 0,
                    onClick = { tab = 0 },
                    icon = { Icon(Icons.Filled.Home, contentDescription = t.home) },
                    label = { Text(t.home, fontWeight = FontWeight.Bold) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = tab == 1,
                    onClick = { tab = 1 },
                    icon = { Icon(Icons.Filled.BarChart, contentDescription = t.history) },
                    label = { Text(t.history, fontWeight = FontWeight.Bold) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = tab == 2,
                    onClick = { tab = 2 },
                    icon = { Icon(Icons.Filled.Speed, contentDescription = t.speed) },
                    label = { Text(t.speed, fontWeight = FontWeight.Bold) },
                    colors = navColors
                )
            }
        }
    ) { padding ->
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                var showSecret by remember { mutableStateOf(false) }
                Text(
                    buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                color = if (darkTheme) Color.White else Color.Black
                            )
                        ) { append("NETLO") }
                    },
                    fontSize = 38.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp,
                    modifier = Modifier.combinedClickable(
                        onClick = {},
                        onLongClick = { showSecret = true }
                    )
                )
                if (showSecret) {
                    AlertDialog(
                        onDismissRequest = { showSecret = false },
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF0B3D2E)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        listOf(8, 13, 18, 23).forEachIndexed { i, h ->
                                            Box(
                                                modifier = Modifier
                                                    .size(width = 5.dp, height = h.dp)
                                                    .clip(RoundedCornerShape(2.dp))
                                                    .background(
                                                        if (i == 3) Color(0xFFFFC107)
                                                        else Color.White
                                                    )
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.size(12.dp))
                                Column {
                                    Text(
                                        "NETLO",
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Black,
                                        letterSpacing = 1.sp
                                    )
                                    Text(
                                        "Mobile Data Monitor",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        text = {
                            Column {
                                Text(
                                    "DEVELOPER BAIZID HASAN",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    letterSpacing = 1.sp,
                                    color = Color(0xFF0B3D2E)
                                )
                            }
                        },
                        confirmButton = {
                            TextButton(onClick = { showSecret = false }) {
                                Text("OK")
                            }
                        }
                    )
                }
                Text(
                    t.dashboard,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            var menuOpen by remember { mutableStateOf(false) }
            var showAbout by remember { mutableStateOf(false) }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.Menu, contentDescription = "Menu")
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(vertical = 8.dp)
                ) {
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.Language, contentDescription = null)
                        },
                        text = { Text(if (bangla) "English" else "বাংলা") },
                        onClick = {
                            bangla = !bangla
                            Settings.setBangla(context, bangla)
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                if (darkTheme) Icons.Filled.LightMode
                                else Icons.Filled.DarkMode,
                                contentDescription = null
                            )
                        },
                        text = {
                            Text(
                                if (darkTheme) {
                                    if (bangla) "লাইট মোড" else "Light Mode"
                                } else {
                                    if (bangla) "ডার্ক মোড" else "Dark Mode"
                                }
                            )
                        },
                        onClick = {
                            onToggleTheme()
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(
                                Icons.Filled.AccountBalanceWallet,
                                contentDescription = null
                            )
                        },
                        text = { Text(t.setBalance) },
                        onClick = {
                            showBalanceDialog = true
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.Dialpad, contentDescription = null)
                        },
                        text = {
                            Text(if (bangla) "কোডসমূহ" else "Codes")
                        },
                        onClick = {
                            showCodes = true
                            menuOpen = false
                        }
                    )
                    var autoStart by remember { mutableStateOf(Settings.autoStart(context)) }
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.Notifications, contentDescription = null)
                        },
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(
                                            if (autoStart) Color(0xFF2E7D32)
                                            else Color(0xFFC62828)
                                        )
                                )
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    (if (bangla) "অটো মনিটর: " else "Auto monitor: ") +
                                        if (autoStart) {
                                            if (bangla) "চালু" else "On"
                                        } else {
                                            if (bangla) "বন্ধ" else "Off"
                                        },
                                    color = if (autoStart) Color(0xFF2E7D32)
                                    else Color(0xFFC62828),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        },
                        onClick = {
                            autoStart = !autoStart
                            Settings.setAutoStart(context, autoStart)
                            if (autoStart) {
                                MonitorService.start(context)
                                monitoring = true
                            }
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.Timer, contentDescription = null)
                        },
                        text = { Text(if (bangla) "লিমিট বসাও" else "Set Limit") },
                        onClick = {
                            showLimitDialog = true
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.AutoMode, contentDescription = null)
                        },
                        text = {
                            Text(
                                if (bangla) "অটো ব্যালেন্স"
                                else "Auto Balance"
                            )
                        },
                        onClick = {
                            context.startActivity(
                                Intent(
                                    "android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS"
                                )
                            )
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.HelpOutline, contentDescription = null)
                        },
                        text = {
                            Text(
                                if (bangla) "ব্যবহারের নিয়ম" else "How to Use"
                            )
                        },
                        onClick = {
                            showHelp = true
                            menuOpen = false
                        }
                    )
                    DropdownMenuItem(
                        leadingIcon = {
                            Icon(Icons.Filled.Info, contentDescription = null)
                        },
                        text = { Text(if (bangla) "অ্যাপ সম্পর্কে" else "About") },
                        onClick = {
                            showAbout = true
                            menuOpen = false
                        }
                    )
                }
            }
            if (showAbout) {
                AlertDialog(
                    onDismissRequest = { showAbout = false },
                    title = { Text("NETLO") },
                    text = {
                        Text(
                            if (bangla)
                                "বাংলাদেশের সব অপারেটরের জন্য মোবাইল ডেটা মনিটর। " +
                                    "অবশিষ্ট MB, সেশন খরচ আর লাইভ স্পিড নোটিফিকেশনে দেখায়।"
                            else
                                "Mobile data monitor for all Bangladesh operators. " +
                                    "Shows remaining MB, session usage and live speed."
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = { showAbout = false }) { Text("OK") }
                    }
                )
            }
        }

        if (showCodes) {
            val codeRows = listOf(
                Triple("Grameenphone", "*566#", "*121*1*4#"),
                Triple("Robi", "*222*3#", "*8444*88#"),
                Triple("Airtel", "*778*0#", "*778*39#"),
                Triple("Banglalink", "*124#", "*5000*500#"),
                Triple("Teletalk", "*152#", "*152#")
            )
            val minuteRows = listOf(
                "Grameenphone" to "*121*1*2#",
                "Robi" to "*222*2#",
                "Airtel" to "*778*8#",
                "Banglalink" to "*121*4#",
                "Teletalk" to "*152#"
            )
            val numberRows = listOf(
                "Grameenphone" to "*2#",
                "Robi" to "*140*2*4#",
                "Airtel" to "*121*6*3#",
                "Banglalink" to "*511#",
                "Teletalk" to "*551#"
            )
            AlertDialog(
                onDismissRequest = { showCodes = false },
                title = { Text(if (bangla) "কোডসমূহ" else "Codes") },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            if (bangla) "ব্যালেন্স চেক" else "Balance check",
                            fontWeight = FontWeight.Bold
                        )
                        codeRows.forEach { (name, balance, _) ->
                            TextButton(onClick = { dial(balance) }) {
                                Text("$name  $balance")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (bangla) "ইন্টারনেট চেক" else "Internet check",
                            fontWeight = FontWeight.Bold
                        )
                        codeRows.forEach { (name, _, internet) ->
                            TextButton(onClick = { dial(internet) }) {
                                Text("$name  $internet")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (bangla) "মিনিট চেক" else "Minute check",
                            fontWeight = FontWeight.Bold
                        )
                        minuteRows.forEach { (name, code) ->
                            TextButton(onClick = { dial(code) }) {
                                Text("$name  $code")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (bangla) "নাম্বার চেক" else "Number check",
                            fontWeight = FontWeight.Bold
                        )
                        numberRows.forEach { (name, code) ->
                            TextButton(onClick = { dial(code) }) {
                                Text("$name  $code")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            if (bangla) "অফার চেক" else "Offer check",
                            fontWeight = FontWeight.Bold
                        )
                        Operator.entries.forEach { op ->
                            TextButton(onClick = { dial(op.ussdOfferCode) }) {
                                Text("${op.displayName}  ${op.ussdOfferCode}")
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showCodes = false }) { Text("OK") }
                }
            )
        }

        if (showHelp) {
            AlertDialog(
                onDismissRequest = { showHelp = false },
                title = {
                    Text(if (bangla) "ব্যবহারের নিয়ম" else "How to Use")
                },
                text = {
                    Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Text(
                            if (bangla)
                                "১. অ্যাপ প্রথম খুললেই সব ঠিক হয়ে যাবে।\n\n" +
                                "২. তোমার অপারেটর সিলেক্ট করো। যেটা সিলেক্ট, তার উপরে \u2713 থাকবে।\n\n" +
                                "৩. \u201Cচেক\u201D বাটনে অপারেটরের অ্যাপ খুলবে, ব্যালেন্স দেখে \u201Cব্যালেন্স বসাও\u201D-তে GB/MB বসাও। অটো ব্যালেন্স চালু থাকলে SMS থেকে নিজে নিজেই বসবে।\n\n" +
                                "৪. \u201Cঅফার\u201D বাটনেও অপারেটরের অ্যাপ খুলবে।\n\n" +
                                "৫. ডাটা অন করলে নোটিফিকেশন আসবে, অফ করলে চলে যাবে।\n\n" +
                                "৬. মেনুতে \u201Cলিমিট বসাও\u201D-তে MB লিখলে, তত শেষ হলেই সাউন্ডসহ নোটিফিকেশন যাবে। ৫০০ MB বাকি থাকলেও সতর্ক করবে।\n\n" +
                                "৭. মেনুতে \u201Cকোডসমূহ\u201D-তে সব অপারেটরের ব্যালেন্স, ইন্টারনেট, মিনিট, নাম্বার আর অফার চেকের কোড পাবে।\n\n" +
                                "৮. \u201Cহিসাব\u201D পেজে ফোনের সব অ্যাপের ডেটা খরচ, গ্রাফ আর প্যাকের হিসাব পাবে।\n\n" +
                                "৯. \u201Cস্পিড\u201D পেজে লাইভ স্পিড, স্পিড টেস্ট আর গ্রাফ পাবে।\n\n" +
                                "১০. নতুন প্যাক কিনলে আবার ব্যালেন্স বসিয়ে দিও, দামসহ লিখলে হিসাব থাকবে।"
                            else
                                "1. Setup finishes by itself on first open.\n\n" +
                                "2. Select your operator. The selected one has a tick mark.\n\n" +
                                "3. Check button opens your operator app. See balance there, then set GB/MB. With Auto Balance on, SMS sets it by itself.\n\n" +
                                "4. Offers button also opens your operator app.\n\n" +
                                "5. Notification comes with data on, goes with data off.\n\n" +
                                "6. Set Limit in the menu: write MB, get a sound alert when it is used. Also warns at 500 MB left.\n\n" +
                                "7. Codes in the menu has balance, internet, minute, number and offer codes for all operators.\n\n" +
                                "8. History page has all phone apps usage, graph and pack records.\n\n" +
                                "9. Speed page has live speed, speed test and graph.\n\n" +
                                "10. After buying a new pack, set the balance again with price to keep records."
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showHelp = false }) { Text("OK") }
                }
            )
        }

        if (tab == 0) {
        OperatorSelector(t = t, selected = operator, onSelect = {
            operator = it
            Prefs.saveOperator(context, it)
        })

        RemainingDataCard(
            t = t,
            operator = operator,
            remainingMb = remainingMb,
            enteredMb = enteredMb,
            expiryMillis = Settings.expiryMillis(context),
            daysLeft = run {
                val rem = remainingMb
                if (usageAccess && rem != null) {
                    val avgDailyMb = Stats.weekMobile(context) / 7.0 / 1024 / 1024
                    if (avgDailyMb > 0) rem / avgDailyMb else null
                } else null
            },
            onSetBalance = { showBalanceDialog = true },
            onDialBalance = { openOperatorApp(operator) },
            onDialOffers = { openOperatorApp(operator) }
        )

        SimInfoCard(t = t)

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UsageCard(
                title = t.sessionUsage,
                value = formatBytes(sessionBytes),
                modifier = Modifier.weight(1f)
            )
            UsageCard(
                title = t.remaining,
                value = remainingMb?.let { formatMb(it) } ?: t.notSet,
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    if (bangla) "আজকের খরচ" else "Today usage",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    formatBytes(
                        remember(usageAccess) {
                            if (usageAccess) Stats.todayMobile(context) else 0L
                        }
                    ),
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black
                )
                val topApps by produceState(
                    initialValue = emptyList<Stats.AppUsage>(), usageAccess
                ) {
                    value = if (usageAccess) {
                        kotlinx.coroutines.withContext(Dispatchers.IO) {
                            Stats.topAppsToday(context, 3)
                        }
                    } else emptyList()
                }
                if (topApps.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    Text(
                        if (bangla) "বেশি খরচ করা অ্যাপ" else "Top apps",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    topApps.forEach { app ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val iconBitmap = remember(app.packageName) {
                                try {
                                    val drawable = context.packageManager
                                        .getApplicationIcon(app.packageName ?: "")
                                    val bitmap = android.graphics.Bitmap.createBitmap(
                                        96, 96, android.graphics.Bitmap.Config.ARGB_8888
                                    )
                                    val canvas = android.graphics.Canvas(bitmap)
                                    drawable.setBounds(0, 0, 96, 96)
                                    drawable.draw(canvas)
                                    bitmap
                                } catch (e: Exception) {
                                    null
                                }
                            }
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap.asImageBitmap(),
                                    contentDescription = app.label,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.size(10.dp))
                            }
                            Text(
                                app.label,
                                modifier = Modifier.weight(1f),
                                maxLines = 1
                            )
                            Text(
                                formatBytes(app.bytes),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        UsageCard(
            title = t.wifiToday,
            value = formatBytes(
                remember(usageAccess) {
                    if (usageAccess) Stats.todayWifi(context) else 0L
                }
            ),
            modifier = Modifier.fillMaxWidth()
        )

        }

        if (tab == 2) {
        SpeedCard(
            t = t,
            downSpeed = downSpeed,
            upSpeed = upSpeed,
            testing = speedTesting,
            result = speedTestResult,
            onSpeedTest = {
                if (!speedTesting) {
                    speedTesting = true
                    speedTestResult = null
                    scope.launch {
                        speedTestResult = runSpeedTest()
                        speedTesting = false
                    }
                }
            }
        )

        SpeedGraphCard(t = t, history = speedHistory)
        }

        if (tab == 1) {
        UsageHistoryCard(t = t, usageAccess = usageAccess, onGrant = {
            context.startActivity(
                Intent(AndroidSettings.ACTION_USAGE_ACCESS_SETTINGS)
            )
        })

        PackHistoryCard(t = t)
        DataSaverTipsCard(t = t)
        }

        if (tab == 2) {
        OutlinedButton(
            onClick = {
                if (floating) {
                    FloatingService.stop(context)
                    floating = false
                } else if (AndroidSettings.canDrawOverlays(context)) {
                    FloatingService.start(context)
                    floating = true
                } else {
                    context.startActivity(
                        Intent(
                            AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:" + context.packageName)
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (floating) t.stopFloating else t.startFloating)
        }

        }

    }
    }

    if (showLimitDialog) {
        var limitText by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showLimitDialog = false },
            title = { Text(if (bangla) "লিমিট বসাও (MB)" else "Set Limit (MB)") },
            text = {
                Column {
                    Text(
                        if (bangla) "দিনে এই MB-এর বেশি খরচ হলে সতর্ক করবে। 0 দিলে বন্ধ।"
                        else "Warn when daily usage passes this MB. 0 = off."
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = limitText,
                        onValueChange = { limitText = it },
                        label = { Text("MB") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    Extras.setDailyLimitMb(context, limitText.toDoubleOrNull() ?: 0.0)
                    showLimitDialog = false
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showLimitDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showBalanceDialog) {
        BalanceDialog(
            t = t,
            operator = operator,
            onDismiss = { showBalanceDialog = false },
            onSave = { mb, expiryDays, price ->
                Prefs.saveBalanceMb(context, mb)
                Extras.addPackEntry(context, mb, price, expiryDays)
                if (expiryDays > 0) {
                    Settings.setExpiryMillis(
                        context,
                        System.currentTimeMillis() + expiryDays * 24L * 60 * 60 * 1000
                    )
                }
                remainingMb = Prefs.remainingMb(context)
                enteredMb = Prefs.enteredBalanceMb(context)
                showBalanceDialog = false
            }
        )
    }
}

/** Downloads a test file and reports the measured speed. */
suspend fun runSpeedTest(): String = withContext(Dispatchers.IO) {
    try {
        val url = URL("https://speed.cloudflare.com/__down?bytes=25000000")
        val connection = url.openConnection() as HttpURLConnection
        connection.connectTimeout = 10000
        connection.readTimeout = 30000
        val start = System.currentTimeMillis()
        var total = 0L
        connection.inputStream.use { input ->
            val buffer = ByteArray(64 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                total += read
                if (System.currentTimeMillis() - start > 15000) break
            }
        }
        val seconds = (System.currentTimeMillis() - start) / 1000.0
        if (seconds <= 0 || total == 0L) "Failed"
        else {
            val mbps = total * 8 / seconds / 1_000_000
            String.format("%.1f Mbps", mbps)
        }
    } catch (e: Exception) {
        "Failed: check internet"
    }
}

@Composable
fun BalanceDialog(
    t: Texts,
    operator: Operator,
    onDismiss: () -> Unit,
    onSave: (Double, Int, Int) -> Unit
) {
    var gbText by remember { mutableStateOf("") }
    var mbText by remember { mutableStateOf("") }
    var daysText by remember { mutableStateOf("") }
    var priceText by remember { mutableStateOf("") }
    val gb = gbText.toDoubleOrNull() ?: 0.0
    val mb = mbText.toDoubleOrNull() ?: 0.0
    val totalMb = gb * 1024 + mb
    val valid = (gbText.isNotBlank() || mbText.isNotBlank()) && totalMb > 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(t.setBalance) },
        text = {
            Column {
                Text(
                    "${t.check} ${operator.ussdBalanceCode} — ${operator.displayName}"
                )
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = gbText,
                        onValueChange = { gbText = it },
                        label = { Text("GB") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = mbText,
                        onValueChange = { mbText = it },
                        label = { Text("MB") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = daysText,
                    onValueChange = { daysText = it },
                    label = { Text("মেয়াদ (দিন) / Validity (days)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it },
                    label = { Text("দাম (টাকা) / Price (BDT)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Total: ${formatMb(totalMb)}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(totalMb, daysText.toIntOrNull() ?: 0, priceText.toIntOrNull() ?: 0) },
                enabled = valid
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun OperatorSelector(t: Texts, selected: Operator, onSelect: (Operator) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SimCard, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text(t.operatorSim, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Operator.entries.forEach { op ->
                    val selectedOp = op == selected
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selectedOp) op.brandColor.copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surface
                            )
                            .clickable { onSelect(op) }
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .background(Color.White)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = remember(op) { LogoData.logoFor(op) },
                                    contentDescription = op.displayName,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            if (selectedOp) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(Color(0xFF2E7D32)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        "\u2713",
                                        color = Color.White,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(5.dp))
                        Text(
                            op.shortName,
                            fontWeight = if (selectedOp) FontWeight.Bold
                            else FontWeight.Normal,
                            fontSize = 12.sp,
                            maxLines = 1
                        )
                        if (selectedOp) {
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .size(width = 26.dp, height = 3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(op.brandColor)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RemainingDataCard(
    t: Texts,
    operator: Operator,
    remainingMb: Double?,
    enteredMb: Double?,
    expiryMillis: Long,
    daysLeft: Double?,
    onSetBalance: () -> Unit,
    onDialBalance: () -> Unit,
    onDialOffers: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = operator.brandColor)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(t.remainingData, color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                remainingMb?.let { formatMb(it) } ?: t.notSetYet,
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            if (expiryMillis > 0) {
                val date = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                    .format(Date(expiryMillis))
                Text(
                    "${t.expiry}: $date",
                    color = Color.White.copy(alpha = 0.85f),
                    fontSize = 13.sp
                )
            }
            if (daysLeft != null) {
                Text(
                    if (t.home == "হোম")
                        "এই হারে চলবে আরও প্রায় ${daysLeft.toInt()} দিন"
                    else
                        "About ${daysLeft.toInt()} days left at this rate",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Spacer(Modifier.height(12.dp))
            val progress = if (remainingMb != null && enteredMb != null && enteredMb > 0) {
                (remainingMb / enteredMb).toFloat().coerceIn(0f, 1f)
            } else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth().height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onDialBalance,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = operator.brandColor
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.4f)
                ) {
                    Text(
                        t.check,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
                OutlinedButton(
                    onClick = onDialOffers,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(t.offers, maxLines = 1)
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = onSetBalance,
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(t.setBalance, maxLines = 1)
            }
        }
    }
}

@Composable
fun UsageCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SpeedCard(
    t: Texts,
    downSpeed: Long,
    upSpeed: Long,
    testing: Boolean,
    result: String?,
    onSpeedTest: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.ArrowDownward, contentDescription = null)
                    Text(t.download, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatSpeed(downSpeed), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.ArrowUpward, contentDescription = null)
                    Text(t.upload, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(formatSpeed(upSpeed), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    result ?: "",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Button(onClick = onSpeedTest, shape = RoundedCornerShape(10.dp)) {
                    Text(if (testing) t.testing else t.speedTest)
                }
            }
        }
    }
}

@Composable
fun UsageHistoryCard(t: Texts, usageAccess: Boolean, onGrant: () -> Unit) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(t.usageHistory, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            Spacer(Modifier.height(12.dp))
            if (!usageAccess) {
                Text(
                    t.grantUsage,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(onClick = onGrant, shape = RoundedCornerShape(10.dp)) {
                    Text(t.grant)
                }
            } else {
                val today = remember { Stats.todayMobile(context) }
                val week = remember { Stats.weekMobile(context) }
                val month = remember { Stats.monthMobile(context) }
                val wifi = remember { Stats.todayWifi(context) }
                val days = remember { Stats.last7DaysMobile(context) }
                val topApps by produceState(initialValue = emptyList<Stats.AppUsage>()) {
                    value = kotlinx.coroutines.withContext(Dispatchers.IO) {
                        Stats.topAppsToday(context, 60)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StatItem(t.today, formatBytes(today))
                    StatItem(t.thisWeek, formatBytes(week))
                    StatItem(t.thisMonth, formatBytes(month))
                    StatItem(t.wifiToday, formatBytes(wifi))
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    t.last7Days,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))
                UsageBarChart(days = days, barColor = MaterialTheme.colorScheme.primary)
                if (topApps.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text(
                        t.topApps,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    var showCount by remember { mutableStateOf(5) }
                    topApps.take(showCount).forEach { app ->
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val iconBitmap = remember(app.packageName) {
                                try {
                                    val drawable = context.packageManager
                                        .getApplicationIcon(app.packageName ?: "")
                                    val bitmap = android.graphics.Bitmap.createBitmap(
                                        96, 96, android.graphics.Bitmap.Config.ARGB_8888
                                    )
                                    val canvas = android.graphics.Canvas(bitmap)
                                    drawable.setBounds(0, 0, 96, 96)
                                    drawable.draw(canvas)
                                    bitmap
                                } catch (e: Exception) {
                                    null
                                }
                            }
                            if (iconBitmap != null) {
                                Image(
                                    bitmap = iconBitmap.asImageBitmap(),
                                    contentDescription = app.label,
                                    modifier = Modifier.size(32.dp)
                                )
                                Spacer(Modifier.size(10.dp))
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(app.label, fontSize = 14.sp)
                                if (app.timeMs > 0) {
                                    val mins = app.timeMs / 60000
                                    val timeText = when {
                                        mins >= 60 -> "${mins / 60} ঘণ্টা ${mins % 60} মিনিট"
                                        mins >= 1 -> "$mins মিনিট"
                                        else -> "১ মিনিটের কম"
                                    }
                                    Text(
                                        if (t.home == "হোম") "ব্যবহার: $timeText"
                                        else "Used: $timeText",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(formatBytes(app.bytes), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (showCount < topApps.size) {
                        TextButton(onClick = { showCount += 5 }) {
                            Text(
                                if (t.home == "হোম") "আরো দেখাও"
                                else "Show more"
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun UsageBarChart(days: List<Long>, barColor: Color) {
    val max = (days.maxOrNull() ?: 1L).coerceAtLeast(1L)
    Canvas(
        modifier = Modifier.fillMaxWidth().height(90.dp)
    ) {
        val barWidth = size.width / (days.size * 2f)
        days.forEachIndexed { index, value ->
            val barHeight = (value.toFloat() / max) * size.height
            val x = index * barWidth * 2 + barWidth / 2
            drawRect(
                color = barColor,
                topLeft = Offset(x, size.height - barHeight),
                size = Size(barWidth, barHeight)
            )
        }
    }
}

/** 2-second loading page: the app icon bars grow one by one, name fades in. */
@Composable
fun SplashScreen() {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    val barHeights = listOf(0.35f, 0.55f, 0.75f, 1.0f)
    val barColors = listOf(Color.White, Color.White, Color.White, Color(0xFFFFD21F))

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0B3D2E)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Row(
                modifier = Modifier.height(110.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                barHeights.forEachIndexed { index, target ->
                    val fraction by animateFloatAsState(
                        targetValue = if (started) target else 0f,
                        animationSpec = tween(
                            durationMillis = 500,
                            delayMillis = index * 250
                        ),
                        label = "bar$index"
                    )
                    Box(
                        modifier = Modifier
                            .size(width = 26.dp, height = (110 * fraction).dp)
                            .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                            .background(barColors[index])
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            val nameAlpha by animateFloatAsState(
                targetValue = if (started) 1f else 0f,
                animationSpec = tween(durationMillis = 800, delayMillis = 700),
                label = "nameAlpha"
            )
            Text(
                buildAnnotatedString {
                    withStyle(SpanStyle(color = Color.White.copy(alpha = nameAlpha))) {
                        append("NET")
                    }
                    withStyle(SpanStyle(color = Color(0xFFFFD21F).copy(alpha = nameAlpha))) {
                        append("LO")
                    }
                },
                fontSize = 62.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 2.sp
            )
            Spacer(Modifier.height(28.dp))
            val progress by animateFloatAsState(
                targetValue = if (started) 1f else 0f,
                animationSpec = tween(durationMillis = 1900),
                label = "progress"
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .size(width = 180.dp, height = 5.dp)
                    .clip(RoundedCornerShape(3.dp)),
                color = Color(0xFFFFD21F),
                trackColor = Color.White.copy(alpha = 0.25f)
            )
        }
    }
}


@Composable
fun SimInfoCard(t: Texts) {
    val context = LocalContext.current
    val sims = remember {
        try {
            val sm = context.getSystemService(
                android.content.Context.TELEPHONY_SUBSCRIPTION_SERVICE
            ) as android.telephony.SubscriptionManager
            sm.activeSubscriptionInfoList?.map {
                "SIM ${it.simSlotIndex + 1}: ${it.carrierName}"
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }
    if (sims.isNotEmpty()) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    if (t.home == "হোম") "আমার সিম" else "My SIMs",
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(6.dp))
                sims.forEach { Text(it, fontSize = 14.sp) }
            }
        }
    }
}

@Composable
fun PackHistoryCard(t: Texts) {
    val context = LocalContext.current
    val history = remember { Extras.packHistory(context) }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                if (t.home == "হোম") "প্যাক কেনার হিসাব" else "Pack Purchases",
                fontWeight = FontWeight.SemiBold, fontSize = 16.sp
            )
            Spacer(Modifier.height(10.dp))
            if (history.isEmpty()) {
                Text(
                    if (t.home == "হোম")
                        "ব্যালেন্স বসানোর সময় দাম লিখলে এখানে হিসাব থাকবে।"
                    else
                        "Enter price when setting balance to keep records here.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                history.take(10).forEach { entry ->
                    val date = SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH)
                        .format(Date(entry.time))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(date, fontSize = 14.sp)
                        Text(
                            "${formatMb(entry.mb)}" +
                                if (entry.price > 0) "  •  ৳${entry.price}" else "",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DataSaverTipsCard(t: Texts) {
    val context = LocalContext.current
    val topApp = remember {
        if (Stats.hasUsageAccess(context))
            Stats.topAppsToday(context, 1).firstOrNull() else null
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                if (t.home == "হোম") "ডেটা সেভার টিপস" else "Data Saver Tips",
                fontWeight = FontWeight.SemiBold, fontSize = 16.sp
            )
            Spacer(Modifier.height(8.dp))
            if (topApp != null && topApp.label != "System") {
                Text(
                    if (t.home == "হোম")
                        "আজ সবচেয়ে বেশি ডেটা খেয়েছে ${topApp.label} (${formatBytes(topApp.bytes)})। " +
                            "ওই অ্যাপের সেটিংসে ভিডিও কোয়ালিটি কমিয়ে দাও।"
                    else
                        "${topApp.label} used the most today (${formatBytes(topApp.bytes)}). " +
                            "Lower its video quality in settings.",
                    fontSize = 14.sp
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(
                if (t.home == "হোম")
                    "• YouTube/Facebook-এ ভিডিও 360p-তে দেখো\n" +
                        "• অটো-প্লে ভিডিও বন্ধ রাখো\n" +
                        "• বড় download Wi-Fi-তে করো"
                else
                    "• Watch videos at 360p\n" +
                        "• Turn off auto-play videos\n" +
                        "• Do big downloads on Wi-Fi",
                fontSize = 14.sp
            )
        }
    }
}

@Composable
fun SpeedGraphCard(t: Texts, history: List<Long>) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                if (t.home == "হোম") "স্পিড গ্রাফ" else "Speed Graph",
                fontWeight = FontWeight.SemiBold, fontSize = 16.sp
            )
            Spacer(Modifier.height(10.dp))
            val lineColor = MaterialTheme.colorScheme.primary
            Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                if (history.size > 1) {
                    val max = (history.maxOrNull() ?: 1L).coerceAtLeast(1L)
                    val stepX = size.width / (history.size - 1)
                    for (i in 0 until history.size - 1) {
                        val x1 = i * stepX
                        val y1 = size.height - (history[i].toFloat() / max) * size.height
                        val x2 = (i + 1) * stepX
                        val y2 = size.height - (history[i + 1].toFloat() / max) * size.height
                        drawLine(
                            color = lineColor,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 4f
                        )
                    }
                }
            }
        }
    }
}



@Composable
fun PermissionSetupCard(t: Texts) {
    val context = LocalContext.current
    var refresh by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(2000)
            refresh++
        }
    }
    val bangla = t.home == "হোম"
    val tick = refresh
    val notifOk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context, Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    } else true
    val usageOk = Stats.hasUsageAccess(context)
    val overlayOk = AndroidSettings.canDrawOverlays(context)
    val listenerOk = try {
        val enabled = AndroidSettings.Secure.getString(
            context.contentResolver, "enabled_notification_listeners"
        ) ?: ""
        enabled.contains(context.packageName)
    } catch (e: Exception) {
        false
    }
    val batteryOk = try {
        val pm = context.getSystemService(android.content.Context.POWER_SERVICE)
            as android.os.PowerManager
        pm.isIgnoringBatteryOptimizations(context.packageName)
    } catch (e: Exception) {
        true
    }
    if (notifOk && usageOk && overlayOk && listenerOk && batteryOk) return
    Button(
        onClick = {
            when {
                !notifOk -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        (context as? android.app.Activity)?.requestPermissions(
                            arrayOf(Manifest.permission.POST_NOTIFICATIONS), 1
                        )
                    }
                }
                !usageOk -> context.startActivity(
                    Intent(AndroidSettings.ACTION_USAGE_ACCESS_SETTINGS)
                )
                !listenerOk -> context.startActivity(
                    Intent("android.settings.ACTION_NOTIFICATION_LISTENER_SETTINGS")
                )
                !overlayOk -> context.startActivity(
                    Intent(
                        AndroidSettings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + context.packageName)
                    )
                )
                !batteryOk -> try {
                    context.startActivity(
                        Intent(
                            AndroidSettings
                                .ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS,
                            Uri.parse("package:" + context.packageName)
                        )
                    )
                } catch (e: Exception) {
                    context.startActivity(
                        Intent(
                            AndroidSettings
                                .ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS
                        )
                    )
                }
            }
        },
        modifier = Modifier.fillMaxWidth().height(54.dp),
        shape = RoundedCornerShape(14.dp)
    ) {
        Text(
            if (bangla) "শুরু করো" else "Get Started",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}


@Composable
fun CleanerCard(t: Texts, bangla: Boolean) {
    val context = LocalContext.current
    val storage = remember {
        try {
            val stat = android.os.StatFs(
                android.os.Environment.getDataDirectory().path
            )
            val total = stat.totalBytes
            val free = stat.availableBytes
            total to free
        } catch (e: Exception) {
            0L to 0L
        }
    }
    val apps = remember {
        try {
            val pm = context.packageManager
            pm.getInstalledApplications(0).map { info ->
                val size = try {
                    java.io.File(info.sourceDir).length()
                } catch (e: Exception) {
                    0L
                }
                Triple(
                    pm.getApplicationLabel(info).toString(),
                    info.packageName,
                    size
                )
            }.sortedByDescending { it.third }.take(5)
        } catch (e: Exception) {
            emptyList()
        }
    }
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                if (bangla) "আবর্জনা পরিষ্কার" else "Junk Cleaner",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )
            Spacer(Modifier.height(8.dp))
            Text(
                (if (bangla) "খালি জায়গা: " else "Free space: ") +
                    formatBytes(storage.second) +
                    " / " + formatBytes(storage.first),
                fontSize = 15.sp
            )
            Spacer(Modifier.height(6.dp))
            Text(
                if (bangla)
                    "বড় অ্যাপগুলো নিচে। ট্যাপ করলে সেটিংস খুলবে, সেখান থেকে Clear Cache করো।"
                else
                    "Big apps below. Tap to open settings, then Clear Cache.",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            apps.forEach { (label, pkg, size) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                context.startActivity(
                                    Intent(
                                        AndroidSettings
                                            .ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.parse("package:$pkg")
                                    )
                                )
                            } catch (e: Exception) {
                            }
                        }
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val iconBitmap = remember(pkg) {
                        try {
                            val drawable =
                                context.packageManager.getApplicationIcon(pkg)
                            val bitmap = android.graphics.Bitmap.createBitmap(
                                96, 96, android.graphics.Bitmap.Config.ARGB_8888
                            )
                            val canvas = android.graphics.Canvas(bitmap)
                            drawable.setBounds(0, 0, 96, 96)
                            drawable.draw(canvas)
                            bitmap
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (iconBitmap != null) {
                        Image(
                            bitmap = iconBitmap.asImageBitmap(),
                            contentDescription = label,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.size(10.dp))
                    }
                    Text(label, modifier = Modifier.weight(1f), maxLines = 1)
                    Text(formatBytes(size), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
