package com.impulse.gaming

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.impulse.gaming.ui.GamePickerScreen
import com.impulse.gaming.ui.PermissionsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize()) {
                    var tab by remember { mutableIntStateOf(0) }
                    Column(Modifier.statusBarsPadding()) {
                        TabRow(selectedTabIndex = tab) {
                            Tab(tab == 0, { tab = 0 }, text = { Text("Setup") })
                            Tab(tab == 1, { tab = 1 }, text = { Text("Games") })
                        }
                        if (tab == 0) PermissionsScreen() else GamePickerScreen()
                    }
                }
            }
        }
    }
}