package com.nexuslaunch.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class StoreSource { STEAM, EPIC }
enum class LaunchMode { LOCAL_WINE, CLOUD_OR_ALT }

data class LauncherGame(
    val title: String,
    val store: StoreSource,
    val mode: LaunchMode,
    val note: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NexusLaunchRoot()
        }
    }
}

@Composable
fun NexusLaunchRoot() {
    val sampleGames = remember {
        listOf(
            LauncherGame("Stardew Valley", StoreSource.STEAM, LaunchMode.LOCAL_WINE, "Anti-cheat yok • Yerel test"),
            LauncherGame("Terraria", StoreSource.STEAM, LaunchMode.LOCAL_WINE, "Anti-cheat yok • Yerel test"),
            LauncherGame("Counter-Strike 2", StoreSource.STEAM, LaunchMode.CLOUD_OR_ALT, "VAC korumalı • Bulut/Alternatif"),
            LauncherGame("Rocket League", StoreSource.EPIC, LaunchMode.CLOUD_OR_ALT, "EAC korumalı • Sideswipe / Bulut")
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeGame by remember { mutableStateOf<LauncherGame?>(null) }

    val filtered = when (selectedTab) {
        1 -> sampleGames.filter { it.mode == LaunchMode.LOCAL_WINE }
        2 -> sampleGames.filter { it.mode == LaunchMode.CLOUD_OR_ALT }
        else -> sampleGames
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .padding(16.dp)
    ) {
        Text(
            text = "NexusLaunch v0.1",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Steam & Epic Hibrit Başlatıcı (Kotlin)",
            color = Color(0xFF9CA3AF),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Tümü", "Yerel", "Bulut / Alt.").forEachIndexed { index, label ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = { Text(label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered) { game ->
                Card(
                    onClick = { activeGame = game },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2C)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${game.store.name} • ${if (game.mode == LaunchMode.LOCAL_WINE) "YEREL" else "BULUT / ALT."}",
                            color = if (game.mode == LaunchMode.LOCAL_WINE) Color(0xFF34D399) else Color(0xFFFBBF24),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = game.title,
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = game.note,
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }

    activeGame?.let { game ->
        AlertDialog(
            onDismissRequest = { activeGame = null },
            title = { Text(game.title) },
            text = {
                Text(
                    if (game.mode == LaunchMode.LOCAL_WINE) {
                        "Bu oyun yerel başlatma hattı için işaretlendi. Bir sonraki adımda yerel/Wine tetikleyicisini bağlayacağız."
                    } else {
                        "VAC / EAC veya donanım sınırları nedeniyle yerel açılmaz. Bulut (GAME+ / GeForce NOW) veya mobil alternatif (ör. Sideswipe) akışına yönlendirilir."
                    }
                )
            },
            confirmButton = {
                TextButton(onClick = { activeGame = null }) {
                    Text("Tamam")
                }
            }
        )
    }
}

