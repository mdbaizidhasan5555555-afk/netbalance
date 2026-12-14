package com.baizid.netbalance

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SimCard
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlinx.coroutines.delay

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
                    Dashboard(
                        darkTheme = useDark,
                        onToggleTheme = { darkTheme = !useDark }
                    )
                }
            }
        }
    }
}

@Composable
fun Dashboard(darkTheme: Boolean, onToggleTheme: () -> Unit) {
    val context = LocalContext.current
    var operator by remember { mutableStateOf(Prefs.loadOperator(context)) }
    var monitoring by remember { mutableStateOf(false) }
    var showBalanceDialog by remember { mutableStateOf(false) }

    // Live values, refreshed every second.
    var remainingMb by remember { mutableStateOf(Prefs.remainingMb(context)) }
    var enteredMb by remember { mutableStateOf(Prefs.enteredBalanceMb(context)) }
    var downSpeed by remember { mutableLongStateOf(0) }
    var upSpeed by remember { mutableLongStateOf(0) }
    var sessionBytes by remember { mutableLongStateOf(0) }
    val sessionBaseline = remember { Prefs.mobileBytes() }

    LaunchedEffect(Unit) {
        var lastRx = Prefs.mobileRx()
        var lastTx = Prefs.mobileTx()
        while (true) {
            delay(1000)
            val rx = Prefs.mobileRx()
            val tx = Prefs.mobileTx()
            downSpeed = (rx - lastRx).coerceAtLeast(0)
            upSpeed = (tx - lastTx).coerceAtLeast(0)
            lastRx = rx
            lastTx = tx
            sessionBytes = (Prefs.mobileBytes() - sessionBaseline).coerceAtLeast(0)
            remainingMb = Prefs.remainingMb(context)
            enteredMb = Prefs.enteredBalanceMb(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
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
                Text("NetBalance", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(
                    "Data usage dashboard",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onToggleTheme) {
                Icon(
                    imageVector = if (darkTheme) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle theme"
                )
            }
        }

        OperatorSelector(selected = operator, onSelect = {
            operator = it
            Prefs.saveOperator(context, it)
        })

        RemainingDataCard(
            operator = operator,
            remainingMb = remainingMb,
            enteredMb = enteredMb,
            onSetBalance = { showBalanceDialog = true },
            onDialUssd = {
                val intent = Intent(
                    Intent.ACTION_DIAL,
                    Uri.parse("tel:" + Uri.encode(operator.ussdBalanceCode))
                )
                context.startActivity(intent)
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            UsageCard(
                title = "Session Usage",
                value = formatBytes(sessionBytes),
                modifier = Modifier.weight(1f)
            )
            UsageCard(
                title = "Remaining",
                value = remainingMb?.let { formatMb(it) } ?: "Not set",
                modifier = Modifier.weight(1f)
            )
        }

        SpeedCard(downSpeed = downSpeed, upSpeed = upSpeed)

        Button(
            onClick = {
                if (monitoring) {
                    MonitorService.stop(context)
                    monitoring = false
                } else {
                    MonitorService.start(context)
                    monitoring = true
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = operator.brandColor)
        ) {
            Text(
                if (monitoring) "Stop Notification Monitor"
                else "Start Notification Monitor",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Text(
            "The notification shows remaining MB, MB used since data was " +
                "turned on, and live speed. Status bar shows download speed.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }

    if (showBalanceDialog) {
        BalanceDialog(
            operator = operator,
            onDismiss = { showBalanceDialog = false },
            onSave = { mb ->
                Prefs.saveBalanceMb(context, mb)
                remainingMb = Prefs.remainingMb(context)
                enteredMb = Prefs.enteredBalanceMb(context)
                showBalanceDialog = false
            }
        )
    }
}

@Composable
fun BalanceDialog(
    operator: Operator,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    var gbText by remember { mutableStateOf("") }
    var mbText by remember { mutableStateOf("") }
    val gb = gbText.toDoubleOrNull() ?: 0.0
    val mb = mbText.toDoubleOrNull() ?: 0.0
    val totalMb = gb * 1024 + mb
    val valid = (gbText.isNotBlank() || mbText.isNotBlank()) && totalMb > 0
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Set Remaining Data") },
        text = {
            Column {
                Text(
                    "Dial ${operator.ussdBalanceCode} to check your " +
                        "${operator.displayName} balance, then enter it here."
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
                Spacer(Modifier.height(8.dp))
                Text(
                    "Example: 2 GB 350 MB. Total: ${formatMb(totalMb)}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(totalMb) },
                enabled = valid
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun OperatorSelector(selected: Operator, onSelect: (Operator) -> Unit) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.SimCard, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.size(8.dp))
                Text("Operator / SIM", fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(12.dp))
            Operator.entries.forEach { op ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onSelect(op) }
                        .background(
                            if (op == selected) op.brandColor.copy(alpha = 0.15f)
                            else Color.Transparent
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(op.brandColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            op.shortName,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.size(12.dp))
                    Text(op.displayName, modifier = Modifier.weight(1f))
                    Text(
                        op.ussdBalanceCode,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun RemainingDataCard(
    operator: Operator,
    remainingMb: Double?,
    enteredMb: Double?,
    onSetBalance: () -> Unit,
    onDialUssd: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = operator.brandColor)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Remaining Data", color = Color.White.copy(alpha = 0.85f), fontSize = 14.sp)
            Spacer(Modifier.height(6.dp))
            Text(
                remainingMb?.let { formatMb(it) } ?: "Not set yet",
                color = Color.White,
                fontSize = 30.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            val progress = if (remainingMb != null && enteredMb != null && enteredMb > 0) {
                (remainingMb / enteredMb).toFloat().coerceIn(0f, 1f)
            } else 0f
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.3f)
            )
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = onDialUssd,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = operator.brandColor
                    ),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Check ${operator.ussdBalanceCode}", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onSetBalance,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text("Set Balance")
                }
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
            Text(
                title,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SpeedCard(downSpeed: Long, upSpeed: Long) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.ArrowDownward, contentDescription = null)
                Text("Download", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatSpeed(downSpeed), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.ArrowUpward, contentDescription = null)
                Text("Upload", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatSpeed(upSpeed), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
