package com.impulse.gaming.ui

import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.impulse.gaming.data.GameRepository

data class AppInfo(val name: String, val pkg: String)

@Composable
fun GamePickerScreen() {
    val context = LocalContext.current
    val repo = remember { GameRepository(context) }
    val apps = remember {
        val pm = context.packageManager
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        pm.queryIntentActivities(intent, 0)
            .map { AppInfo(it.loadLabel(pm).toString(), it.activityInfo.packageName) }
            .filter { it.pkg != context.packageName }
            .distinctBy { it.pkg }
            .sortedBy { it.name.lowercase() }
    }
    var selected by remember { mutableStateOf(repo.getGames()) }

    LazyColumn(Modifier.fillMaxSize()) {
        items(apps, key = { it.pkg }) { app ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable {
                        selected = if (app.pkg in selected) selected - app.pkg else selected + app.pkg
                        repo.setGames(selected)
                    }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(checked = app.pkg in selected, onCheckedChange = null)
                Spacer(Modifier.width(12.dp))
                Text(app.name)
            }
        }
    }
}