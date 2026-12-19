package com.example.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.OpenWith
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.core.CatalogData
import com.example.core.GameEngine
import com.example.model.*
import com.example.ui.theme.*

@Composable
fun ShopPanelContent(state: GameUiState, engine: GameEngine) {
    var tab by remember { mutableIntStateOf(0) }
    val emptySlots = state.computers.filter { !it.installed }

    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(50))
                .background(ObsidianBg)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf("Unit PC", "Furniture").forEachIndexed { idx, label ->
                val selected = tab == idx
                Surface(
                    onClick = { tab = idx },
                    shape = RoundedCornerShape(50),
                    color = if (selected) SteelCyan else Color.Transparent,
                    modifier = Modifier.weight(1f).height(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(label, style = MaterialTheme.typography.labelLarge, color = if (selected) ObsidianBg else TextSecondary)
                    }
                }
            }
        }

        if (tab == 0) {
            if (emptySlots.isEmpty()) {
                InfoBanner("Semua 8 slot PC terisi!", StatusGreen)
            } else {
                Text("Slot kosong: ${emptySlots.joinToString { it.label }}", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
            }
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(PcTier.entries) { tier ->
                    val targetSlot = emptySlots.firstOrNull()
                    val canBuy = state.gold >= tier.basePrice && targetSlot != null
                    PanelCard(borderColor = Color(tier.accentHex).copy(alpha = 0.4f)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(Color(tier.accentHex).copy(alpha = 0.16f))
                                ) {
                                    Icon(Icons.Filled.Computer, contentDescription = null, tint = Color(tier.accentHex), modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(tier.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(tier.specLabel, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                    Text("Saran ${CatalogData.formatRupiah(tier.suggestedRate)}/jam", style = MaterialTheme.typography.labelSmall, color = StatusGreen)
                                }
                            }
                            Button(
                                onClick = { targetSlot?.let { engine.buyAndInstallPc(it.id, tier) } },
                                enabled = canBuy,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianBg),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text(CatalogData.formatRupiah(tier.basePrice), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FurnitureType.entries) { item ->
                    PanelCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.size(38.dp).clip(CircleShape).background(BrandAmber.copy(alpha = 0.16f))
                                ) {
                                    Icon(Icons.Filled.Weekend, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(item.displayName, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text("${item.category} • +${item.repBonus} Rep", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                                    Text(item.description, style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                                }
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Button(
                                onClick = { engine.buyFurniture(item) },
                                enabled = state.gold >= item.price,
                                shape = RoundedCornerShape(50),
                                colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianBg),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) { Text(CatalogData.formatRupiah(item.price), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InventoryPanelContent(state: GameUiState, engine: GameEngine) {
    LazyColumn(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Siap Dipasang (${state.inventoryFurniture.size})", style = MaterialTheme.typography.labelLarge, color = StatusAmber) }
        if (state.inventoryFurniture.isEmpty()) {
            item { InfoBanner("Inventaris kosong. Beli furniture di Toko.", TextSecondary) }
        } else {
            itemsIndexed(state.inventoryFurniture) { idx, type ->
                PanelCard(borderColor = StatusAmber.copy(alpha = 0.45f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(type.displayName, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Button(
                            onClick = { engine.placeFurnitureFromInventory(idx) },
                            shape = RoundedCornerShape(50),
                            colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianBg)
                        ) { Text("Pasang", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text("Terpasang (${state.furniture.size})", style = MaterialTheme.typography.labelLarge, color = SteelCyan)
        }
        items(state.furniture) { f ->
            PanelCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(f.type.displayName, style = MaterialTheme.typography.titleMedium)
                        Text("Posisi %.1f, %.1f • ${f.rotationDeg.toInt()}°".format(f.x, f.z), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    }
                    OutlinedButton(onClick = { engine.moveFurnitureToPlayer(f.id) }, shape = RoundedCornerShape(50)) {
                        Icon(Icons.Filled.OpenWith, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Pindah", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }
    }
}

@Composable
fun PcManagePanelContent(state: GameUiState, engine: GameEngine) {
    Column(modifier = Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            BillMiniCard("Listrik", state.electricityBill, state.electricityPaid, Modifier.weight(1f)) { engine.payElectricity() }
            BillMiniCard("Internet", state.internetBill, state.internetPaid, Modifier.weight(1f)) { engine.payInternet() }
        }

        PanelCard {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Tarif Global %.1fx".format(state.globalRateMultiplier), style = MaterialTheme.typography.labelMedium, color = TextPrimary)
                    Slider(value = state.globalRateMultiplier, onValueChange = { engine.setGlobalRateMultiplier(it) }, valueRange = 0.6f..1.8f)
                }
                Button(
                    onClick = { engine.cleanWarnet() },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusGreen, contentColor = ObsidianBg),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Filled.CleaningServices, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("${state.cleanliness.toInt()}%", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }
        }

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items(state.computers) { slot ->
                PanelCard(
                    borderColor = when {
                        slot.isBroken -> StatusRed
                        slot.occupiedByNpcId != null -> StatusGreen.copy(alpha = 0.55f)
                        else -> GlassRim
                    }
                ) {
                    if (!slot.installed) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${slot.label} • Kosong", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                            Text("Beli di Toko", style = MaterialTheme.typography.labelSmall, color = SteelCyan)
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${slot.label} • ${slot.tier.displayName}", style = MaterialTheme.typography.titleMedium, color = if (slot.isBroken) StatusRed else TextPrimary)
                                    Text("${slot.condition.toInt()}% • ${CatalogData.formatRupiah(slot.hourlyRate)}/jam", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Switch(checked = slot.isOn, onCheckedChange = { engine.toggleComputerPower(slot.id) })
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { engine.adjustPcRate(slot.id, -1_000) }, shape = RoundedCornerShape(50)) { Text("-1rb", style = MaterialTheme.typography.labelSmall) }
                                OutlinedButton(onClick = { engine.adjustPcRate(slot.id, 1_000) }, shape = RoundedCornerShape(50)) { Text("+1rb", style = MaterialTheme.typography.labelSmall) }
                                if (slot.isBroken || slot.condition < slot.tier.maxCondition * 0.9f) {
                                    Button(
                                        onClick = { engine.repairComputer(slot.id) },
                                        shape = RoundedCornerShape(50),
                                        colors = ButtonDefaults.buttonColors(containerColor = if (slot.isBroken) StatusRed else StatusAmber, contentColor = ObsidianBg)
                                    ) { Text(if (slot.isBroken) "Perbaiki" else "Servis", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BillMiniCard(title: String, amount: Int, paid: Boolean, modifier: Modifier, onPay: () -> Unit) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = SlateSurfaceHigh,
        border = BorderStroke(1.dp, if (paid) StatusGreen.copy(alpha = 0.45f) else StatusAmber.copy(alpha = 0.7f))
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(title, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                Text(if (paid) "LUNAS" else CatalogData.formatRupiah(amount), style = MaterialTheme.typography.labelMedium, color = if (paid) StatusGreen else StatusAmber, fontWeight = FontWeight.Bold)
            }
            if (!paid) {
                Button(
                    onClick = onPay,
                    shape = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = StatusAmber, contentColor = ObsidianBg),
                    modifier = Modifier.heightIn(min = 48.dp)
                ) { Text("Bayar", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold) }
            }
        }
    }
}

@Composable
fun PanelCard(
    borderColor: Color = GlassRim,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SlateSurfaceHigh.copy(alpha = 0.85f),
        border = BorderStroke(0.9.dp, borderColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), content = content)
    }
}

@Composable
fun InfoBanner(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(0.9.dp, color.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(text, style = MaterialTheme.typography.labelMedium, color = color, modifier = Modifier.padding(10.dp))
    }
}
