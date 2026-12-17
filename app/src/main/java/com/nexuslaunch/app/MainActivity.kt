package com.nexuslaunch.app

import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class StoreSource { STEAM, EPIC }
enum class LaunchMode { LOCAL_WINE, CLOUD_OR_ALT }

data class LauncherGame(
    val id: String,
    val title: String,
    val store: StoreSource,
    val mode: LaunchMode,
    val note: String,
    val altTargetUrl: String? = null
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
    val context = LocalContext.current

    var steamIdInput by remember { mutableStateOf("") }
    var steamConnected by remember { mutableStateOf(false) }
    var epicConnected by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("Hesap bağlayabilir veya örnek Steam & Epic listesini test edebilirsin.") }

    val baseGames = remember {
        mutableStateListOf(
            LauncherGame(
                id = "41310",
                title = "Stardew Valley",
                store = StoreSource.STEAM,
                mode = LaunchMode.LOCAL_WINE,
                note = "Anti-cheat yok • Yerel Wine hattı"
            ),
            LauncherGame(
                id = "105600",
                title = "Terraria",
                store = StoreSource.STEAM,
                mode = LaunchMode.LOCAL_WINE,
                note = "Anti-cheat yok • Yerel Wine hattı"
            ),
            LauncherGame(
                id = "730",
                title = "Counter-Strike 2",
                store = StoreSource.STEAM,
                mode = LaunchMode.CLOUD_OR_ALT,
                note = "VAC korumalı • Bulut / Alternatif",
                altTargetUrl = "https://play.geforcenow.com"
            ),
            LauncherGame(
                id = "rl_epic",
                title = "Rocket League",
                store = StoreSource.EPIC,
                mode = LaunchMode.CLOUD_OR_ALT,
                note = "EAC korumalı • Sideswipe / Bulut",
                altTargetUrl = "https://store.epicgames.com"
            )
        )
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeGame by remember { mutableStateOf<LauncherGame?>(null) }

    val filtered = remember(selectedTab, baseGames.size) {
        when (selectedTab) {
            1 -> baseGames.filter { it.store == StoreSource.STEAM }
            2 -> baseGames.filter { it.store == StoreSource.EPIC }
            3 -> baseGames.filter { it.mode == LaunchMode.LOCAL_WINE }
            4 -> baseGames.filter { it.mode == LaunchMode.CLOUD_OR_ALT }
            else -> baseGames.toList()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0E1117))
            .padding(16.dp)
    ) {
        Text(
            text = "NexusLaunch v0.2",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Steam & Epic Hibrit Başlatıcı",
            color = Color(0xFF9CA3AF),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF161B26)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Hesap Bağlantıları",
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = steamIdInput,
                    onValueChange = { steamIdInput = it.trim() },
                    singleLine = true,
                    label = { Text("SteamID64 (ör. 76561198...)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (steamIdInput.isNotBlank()) {
                                steamConnected = true
                                statusMessage = "SteamID ($steamIdInput) bağlandı. Yerel/Bulut eşleştirmesi aktif."
                                if (baseGames.none { it.id == "steam_custom_1" }) {
                                    baseGames.add(
                                        LauncherGame(
                                            id = "steam_custom_1",
                                            title = "Hades (Steam Kütüphane)",
                                            store = StoreSource.STEAM,
                                            mode = LaunchMode.LOCAL_WINE,
                                            note = "Steam hesabı ($steamIdInput) • Yerel test"
                                        )
                                    )
                                }
                            } else {
                                steamConnected = true
                                statusMessage = "Steam hızlı oturum işaretlendi (örnek liste aktif)."
                            }
                        }
                    ) {
                        Text(if (steamConnected) "Steam Bağlı" else "Steam Bağla")
                    }

                    OutlinedButton(
                        onClick = {
                            epicConnected = !epicConnected
                            statusMessage = if (epicConnected) {
                                "Epic Games oturumu bağlandı. Epic oyunları listeye eklendi."
                            } else {
                                "Epic Games bağlantısı kaldırıldı."
                            }
                            if (epicConnected && baseGames.none { it.id == "epic_custom_1" }) {
                                baseGames.add(
                                    LauncherGame(
                                        id = "epic_custom_1",
                                        title = "Alan Wake Remastered",
                                        store = StoreSource.EPIC,
                                        mode = LaunchMode.LOCAL_WINE,
                                        note = "Epic kütüphane öğesi • Yerel/Bulut kontrol"
                                    )
                                )
                            }
                        }
                    ) {
                        Text(if (epicConnected) "Epic Bağlı" else "Epic Bağla")
                    }
                }

                Text(
                    text = statusMessage,
                    color = Color(0xFF9CA3AF),
                    fontSize = 12.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Tümü", "Steam", "Epic", "Yerel", "Bulut").forEachIndexed { index, label ->
                FilterChip(
                    selected = selectedTab == index,
                    onClick = { selectedTab = index },
                    label = { Text(label, fontSize = 12.sp) }
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(filtered, key = { it.id }) { game ->
                Card(
                    onClick = { activeGame = game },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1F2C)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "${game.store.name} • ${if (game.mode == LaunchMode.LOCAL_WINE) "YEREL (WINE)" else "BULUT / ALTERNATİF"}",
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
                        "${game.store.name} kaynağından geldi. Anti-cheat engeli görünmüyor; yerel/Wine başlatma hattı için uygun."
                    } else {
                        "Anti-cheat (VAC/EAC) veya mobil/donanım sınırları nedeniyle yerel açılmaz. Bulut veya alternatif hedefe yönlendirilebilir."
                    }
                )
            },
            confirmButton = {
                if (game.mode == LaunchMode.CLOUD_OR_ALT && game.altTargetUrl != null) {
                    TextButton(
                        onClick = {
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(game.altTargetUrl))
                            context.startActivity(intent)
                            activeGame = null
                        }
                    ) {
                        Text("Alternatifi Aç")
                    }
                }
                TextButton(onClick = { activeGame = null }) {
                    Text("Kapat")
                }
            }
        )
    }
}
