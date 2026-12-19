package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.CatalogData
import com.example.core.GameEngine
import com.example.model.*
import com.example.ui.theme.*

/**
 * Modern Floating Frosted Glass Sheet hovering on the right in landscape.
 * Leaves the live 3D Warnet clearly visible on the left side.
 */
@Composable
fun ActivePanelDialog(
    state: GameUiState,
    viewModel: GameViewModel,
    onClose: () -> Unit
) {
    val tab = state.activePanel
    if (tab == PanelTab.NONE) return

    val (title, subtitle, accent) = when (tab) {
        PanelTab.SHOP -> Triple("Toko Hardware", "Upgrade rig & fasilitas warnet", BrandAmber)
        PanelTab.INVENTORY -> Triple("Inventaris", "Pasang & geser furniture", StatusAmber)
        PanelTab.PC_MANAGE -> Triple("Kelola Station", "Tarif, servis & tagihan", SteelCyan)
        PanelTab.STAFF -> Triple("Tim Warnet", "Rekrut kru otomatis", StatusGreen)
        PanelTab.QUEST -> Triple("Misi & Cerita", "Chapter ${state.currentChapter} aktif", Color(0xFFA78BFA))
        PanelTab.MAP -> Triple("Peta Kota", "Fast travel ke 7 lokasi", SteelBlue)
        PanelTab.SAVE_LOAD -> Triple("Simpan & Muat", "Slot JSON lokal", StatusGreen)
        PanelTab.SETTINGS -> Triple("Pengaturan", "Audio, grafis & kontrol", TextPrimary)
        PanelTab.DEBUG -> Triple("Debug Studio", "Telemetri OpenGL ES 3.0", BrandAmber)
        PanelTab.PAUSE -> Triple("Menu Utama", "Ringkasan bisnis hari ini", SteelCyan)
        PanelTab.NONE -> Triple("", "", SteelCyan)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x45050811))
                .clickable { onClose() }
        )

        Surface(
            color = Color(0xE8101727),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, GlassRim),
            shadowElevation = 18.dp,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.End + WindowInsetsSides.Vertical))
                .padding(12.dp)
                .fillMaxHeight()
                .widthIn(min = 320.dp, max = 415.dp)
                .fillMaxWidth(0.47f)
                .clickable(enabled = false) {}
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Sleek header with soft accent glow dot
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 18.dp, end = 8.dp, top = 14.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                        Column {
                            Text(title, style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp), color = TextPrimary)
                            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                    Surface(
                        onClick = onClose,
                        shape = CircleShape,
                        color = SlateSurfaceHigh,
                        modifier = Modifier.size(48.dp).testTag("close_panel_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.Close, contentDescription = stringResource(id = R.string.cd_close), tint = TextSecondary, modifier = Modifier.size(20.dp))
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp)
                ) {
                    when (tab) {
                        PanelTab.SHOP -> ShopPanelContent(state, viewModel.engine)
                        PanelTab.INVENTORY -> InventoryPanelContent(state, viewModel.engine)
                        PanelTab.PC_MANAGE -> PcManagePanelContent(state, viewModel.engine)
                        PanelTab.STAFF -> StaffPanelContent(state, viewModel.engine)
                        PanelTab.QUEST -> QuestPanelContent(state, viewModel.engine)
                        PanelTab.MAP -> MapPanelContent(state, viewModel.engine)
                        PanelTab.SAVE_LOAD -> SaveLoadPanelContent(state, viewModel)
                        PanelTab.SETTINGS -> SettingsPanelContent(state, viewModel.engine)
                        PanelTab.DEBUG -> DebugPanelContent(state, viewModel.engine)
                        PanelTab.PAUSE -> PausePanelContent(state, viewModel, onClose)
                        PanelTab.NONE -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffPanelContent(state: GameUiState, engine: GameEngine) {
    val totalSalary = state.staff.sumOf { it.role.dailySalary }
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            InfoBanner("Aktif ${state.staff.size} kru  •  Gaji ${CatalogData.formatRupiah(totalSalary)}/hari", StatusGreen)
        }
        items(state.staff) { st ->
            PanelCard(borderColor = Color(st.role.colorHex).copy(alpha = 0.45f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(st.role.colorHex).copy(alpha = 0.18f))
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = Color(st.role.colorHex), modifier = Modifier.size(20.dp))
                        }
                        Column {
                            Text(st.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text("${st.role.displayName} • ${CatalogData.formatRupiah(st.role.dailySalary)}/hari", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                    TextButton(onClick = { engine.fireStaff(st.id) }) {
                        Text("Lepas", color = StatusRed, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Rekrut Kru Baru", style = MaterialTheme.typography.labelLarge, color = SteelCyan)
        }
        items(StaffRole.entries) { role ->
            PanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(role.displayName, style = MaterialTheme.typography.titleMedium, color = Color(role.colorHex))
                        Text(role.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        Text("Gaji ${CatalogData.formatRupiah(role.dailySalary)}/hari", style = MaterialTheme.typography.labelSmall, color = StatusAmber)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { engine.hireStaff(role) },
                        enabled = state.gold >= role.hireCost,
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = SteelCyan, contentColor = ObsidianBg)
                    ) {
                        Text(CatalogData.formatRupiah(role.hireCost), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestPanelContent(state: GameUiState, engine: GameEngine) {
    val ch = CatalogData.chapters.firstOrNull { it.number == state.currentChapter }
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ch?.let {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Brush.horizontalGradient(listOf(Color(0xFF2E1065), Color(0xFF1E293B))))
                        .padding(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("CHAPTER ${it.number}: ${it.title.uppercase()}", style = MaterialTheme.typography.labelLarge, color = Color(0xFFC4B5FD))
                        Text(it.introDialogue, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    }
                }
            }
        }
        items(state.quests) { q ->
            val accent = when {
                q.claimed -> StatusGreen
                q.completed -> StatusAmber
                else -> SteelCyan
            }
            PanelCard(borderColor = if (q.completed && !q.claimed) StatusAmber.copy(alpha = 0.65f) else GlassRim) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text("${q.category.label} • Ch.${q.chapter}", style = MaterialTheme.typography.labelSmall, color = accent)
                        Text(q.title, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(q.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                        LinearProgressIndicator(
                            progress = { (q.progress.toFloat() / q.targetValue.coerceAtLeast(1)).coerceIn(0f, 1f) },
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp).height(6.dp).clip(RoundedCornerShape(50)),
                            color = accent,
                            trackColor = ObsidianBg
                        )
                        Text("${CatalogData.formatRupiah(q.rewardGold)}  •  +${q.rewardRep} Rep", style = MaterialTheme.typography.labelSmall, color = StatusAmber)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    when {
                        q.claimed -> Icon(Icons.Filled.CheckCircle, contentDescription = "Selesai", tint = StatusGreen)
                        q.completed -> Button(
                            onClick = { engine.claimQuest(q.id) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianBg)
                        ) { Text("Klaim", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                        else -> Text("${q.progress}/${q.targetValue}", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    }
                }
            }
        }
    }
}

@Composable
private fun MapPanelContent(state: GameUiState, engine: GameEngine) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            InfoBanner("Posisi: ${state.playerZone}", SteelCyan)
        }
        items(CatalogData.landmarks) { lm ->
            PanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(Color(lm.colorHex).copy(alpha = 0.18f))
                        ) {
                            Icon(Icons.Filled.LocationOn, contentDescription = null, tint = Color(lm.colorHex), modifier = Modifier.size(18.dp))
                        }
                        Column {
                            Text(lm.name, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(lm.description, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                        }
                    }
                    Button(
                        onClick = { engine.fastTravel(lm) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = SlateSurfaceHigh, contentColor = SteelCyan),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) { Text("Pergi", style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    }
}

@Composable
private fun SaveLoadPanelContent(state: GameUiState, viewModel: GameViewModel) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { InfoBanner("Autosave JSON aktif tiap 35 detik.", StatusGreen) }
        items(state.saveSlots) { slot ->
            PanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(slot.label, style = MaterialTheme.typography.titleMedium)
                        Text(
                            if (slot.exists) "H${slot.day} • ${CatalogData.formatRupiah(slot.gold)} (${slot.savedAtText})" else "Slot kosong",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(
                            onClick = { viewModel.saveManualSlot(slot.slotIndex) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = SteelCyan, contentColor = ObsidianBg)
                        ) { Text("Simpan", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                        if (slot.exists) {
                            OutlinedButton(
                                onClick = { viewModel.loadManualSlot(slot.slotIndex) },
                                shape = RoundedCornerShape(50)
                            ) { Text("Muat", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsPanelContent(state: GameUiState, engine: GameEngine) {
    val st = state.settings
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        item {
            PanelCard {
                Text("Volume Musik: ${(st.musicVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Slider(value = st.musicVolume, onValueChange = { engine.applySettings(st.copy(musicVolume = it)) })
                Text("Volume Efek Suara: ${(st.sfxVolume * 100).toInt()}%", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Slider(value = st.sfxVolume, onValueChange = { engine.applySettings(st.copy(sfxVolume = it)) })
                Text("Sensitivitas Kamera: %.2f".format(st.lookSensitivity), style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                Slider(value = st.lookSensitivity, valueRange = 0.1f..0.6f, onValueChange = { engine.applySettings(st.copy(lookSensitivity = it)) })
            }
        }
        item {
            PanelCard {
                ToggleRow("Kabut Atmosfer (Fog)", st.fogEnabled) { engine.applySettings(st.copy(fogEnabled = it)) }
                ToggleRow("Efek Bloom Lampu", st.bloomGlowEnabled) { engine.applySettings(st.copy(bloomGlowEnabled = it)) }
                ToggleRow("6 Point Light Dinamis", st.dynamicLightingEnabled) { engine.applySettings(st.copy(dynamicLightingEnabled = it)) }
                ToggleRow("Kontrol Sentuh", st.showTouchControls) { engine.applySettings(st.copy(showTouchControls = it)) }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun DebugPanelContent(state: GameUiState, engine: GameEngine) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            PanelCard {
                Text("FPS ${state.metrics.fps}  •  Draw ${state.metrics.drawCalls}  •  NPC ${state.metrics.npcCount}", style = MaterialTheme.typography.titleMedium, color = SteelCyan)
                Text("Pos: %.1f, %.1f, %.1f".format(state.player.x, state.player.y, state.player.z), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text("Masuk ${CatalogData.formatRupiah(state.dailyIncome)}  |  Keluar ${CatalogData.formatRupiah(state.dailyExpenses)}", style = MaterialTheme.typography.labelSmall, color = StatusGreen)
            }
        }
        item {
            PanelCard {
                Text("Waktu: ${CatalogData.formatClock(state.timeOfDayHours)}", style = MaterialTheme.typography.labelMedium)
                Slider(value = state.timeOfDayHours, valueRange = 0f..23.95f, onValueChange = { hr -> engine.updateState { it.copy(timeOfDayHours = hr) } })
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { engine.toggleWeather() }, shape = RoundedCornerShape(50), modifier = Modifier.weight(1f)) {
                        Text(if (state.weather == WeatherType.RAIN) "Cerah" else "Hujan", style = MaterialTheme.typography.labelSmall)
                    }
                    Button(
                        onClick = { engine.debugAddGold(250_000) },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianBg),
                        modifier = Modifier.weight(1f)
                    ) { Text("+Rp 250rb", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun PausePanelContent(state: GameUiState, viewModel: GameViewModel, onClose: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        InfoBanner("Hari ${state.day}  •  ${state.totalCustomersServed} pelanggan  •  ${CatalogData.formatRupiah(state.dailyIncome)}", SteelCyan)
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .clip(RoundedCornerShape(50))
                .background(Brush.horizontalGradient(listOf(SteelCyan, StatusGreen)))
                .clickable { onClose() }
        ) {
            Text("LANJUTKAN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = ObsidianBg)
        }
        OutlinedButton(onClick = { viewModel.openPanel(PanelTab.SETTINGS) }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Pengaturan") }
        OutlinedButton(onClick = { viewModel.openPanel(PanelTab.SAVE_LOAD) }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Simpan / Muat JSON") }
        TextButton(onClick = { viewModel.returnToMainMenu() }, shape = RoundedCornerShape(50), modifier = Modifier.fillMaxWidth().height(48.dp)) { Text("Kembali ke Menu Utama", color = StatusRed) }
    }
}
