package com.impulse.gaming.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.impulse.gaming.service.GameDetectionService

@Composable
fun PermissionsScreen() {
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PermButton("1. Usage Access") {
            context.open(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
        }
        PermButton("2. Overlay Permission") {
            context.open(
                Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
            )
        }
        PermButton("3. Do Not Disturb Access") {
            context.open(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))
        }
        PermButton("Start Game Mode service") {
            context.startForegroundService(Intent(context, GameDetectionService::class.java))
        }
        PermButton("Stop service") {
            context.stopService(Intent(context, GameDetectionService::class.java))
        }
    }
}

@Composable
private fun PermButton(text: String, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = Modifier.fillMaxWidth()) { Text(text) }
}

private fun Context.open(intent: Intent) = startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))