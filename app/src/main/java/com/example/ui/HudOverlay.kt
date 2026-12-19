package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.CatalogData
import com.example.model.*
import com.example.ui.theme.*
import kotlin.math.hypot
import kotlin.math.roundToInt

@Composable
fun HudOverlay(
    state: GameUiState,
    onMoveInput: (x: Float, y: Float) -> Unit,
    onSprintChange: (Boolean) -> Unit,
    onJump: () -> Unit,
    onInteract: () -> Unit,
    onToggleCamera: () -> Unit,
    onOpenPanel: (PanelTab) -> Unit,
    onDismissDialogue: () -> Unit
) {
    val activePcCount = state.computers.count { it.installed && !it.isBroken && it.isOn }
    val claimableQuests = state.quests.count { it.completed && !it.claimed }
    val sheetOpen = state.activePanel != PanelTab.NONE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // ---- TOP FLOATING GLASS PILLS ----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Gold coin pill
                    Surface(
                        color = Color(0xC80D1424),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, StatusAmber.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 5.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(24.dp).clip(CircleShape).background(StatusAmber.copy(alpha = 0.2f))
                            ) {
                                Icon(Icons.Filled.Payments, contentDescription = null, tint = StatusAmber, modifier = Modifier.size(14.dp))
                            }
                            Text(
                                text = CatalogData.formatRupiah(state.gold),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 13.sp),
                                color = TextPrimary
                            )
                        }
                    }

                    // Day / Clock / Rep pill
                    Surface(
                        color = Color(0xC00D1424),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlassRim)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(9.dp)
                        ) {
                            Icon(
                                if (state.weather == WeatherType.RAIN) Icons.Filled.WaterDrop
                                else if (state.timeOfDayHours in 6f..18f) Icons.Filled.WbSunny
                                else Icons.Filled.NightsStay,
                                contentDescription = null,
                                tint = if (state.weather == WeatherType.RAIN) SteelCyan else StatusAmber,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                "H${state.day} • ${CatalogData.formatClock(state.timeOfDayHours)}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(TextMuted))
                            Text(
                                "★ ${state.reputation}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = SteelCyan
                            )
                            Box(modifier = Modifier.size(4.dp).clip(CircleShape).background(TextMuted))
                            Text(
                                "$activePcCount/8 PC",
                                style = MaterialTheme.typography.labelMedium,
                                color = StatusGreen
                            )
                        }
                    }
                }

                // Latest toast or clean zone chip
                val latest = state.notifications.lastOrNull()
                if (latest != null && !sheetOpen) {
                    Surface(
                        color = Color(0xCC0D1424),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, Color(latest.colorHex).copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = latest.message,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color(latest.colorHex),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Top-right status pill + sleek circle icon buttons
            if (!sheetOpen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = Color(0xC00D1424),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlassRim)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusDotIcon(Icons.Filled.Bolt, if (state.electricityOn && state.electricityPaid) StatusGreen else StatusRed, "Listrik")
                            StatusDotIcon(Icons.Filled.Wifi, if (state.internetOn && state.internetPaid) SteelCyan else StatusAmber, "Internet")
                            StatusDotIcon(Icons.Filled.CleaningServices, if (state.cleanliness >= 75f) StatusGreen else StatusAmber, "Bersih")
                            Text("${state.metrics.fps}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = TextSecondary)
                        }
                    }

                    CircleGlassBtn(Icons.Filled.Tune, stringResource(id = R.string.cd_debug_panel), BrandAmber, "debug_button") {
                        onOpenPanel(PanelTab.DEBUG)
                    }
                    CircleGlassBtn(Icons.Filled.Menu, stringResource(id = R.string.cd_menu_button), TextPrimary, "pause_button") {
                        onOpenPanel(PanelTab.PAUSE)
                    }
                }
            }
        }

        // ---- ACTIVE DIALOGUE FLOATING BUBBLE ----
        AnimatedVisibility(
            visible = state.activeDialogue != null && !sheetOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 78.dp, start = 148.dp, end = 148.dp)
        ) {
            state.activeDialogue?.let { dlg ->
                Surface(
                    color = Color(0xDC0D1424),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, SteelCyan.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth()
                        .clickable { onDismissDialogue() }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(36.dp).clip(CircleShape).background(SteelCyan.copy(alpha = 0.18f))
                        ) {
                            Icon(Icons.Filled.ChatBubble, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(16.dp))
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(dlg.speaker, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = SteelCyan)
                            Text(dlg.message, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        }
                        Icon(Icons.Filled.Close, contentDescription = stringResource(id = R.string.cd_close), tint = TextMuted, modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        // ---- CONTEXTUAL INTERACT GRADIENT PILL ----
        state.interactPrompt?.let { prompt ->
            if (state.activeDialogue == null && !sheetOpen) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 80.dp)
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Brush.horizontalGradient(listOf(SteelCyan, StatusGreen)))
                        .testTag("interact_prompt_button")
                        .clickable { onInteract() }
                        .padding(horizontal = 18.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.TouchApp, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(18.dp))
                        Text(prompt.label, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = ObsidianBg)
                        Text("• ${prompt.subLabel}", style = MaterialTheme.typography.labelSmall, color = ObsidianBg.copy(alpha = 0.85f))
                    }
                }
            }
        }

        // ---- MODERN BOTTOM CONTROLS & FLOATING APP DOCK ----
        if (!sheetOpen) {
            if (state.settings.showTouchControls) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 20.dp, bottom = 14.dp)
                ) {
                    ModernJoystick(onMove = onMoveInput)
                }

                // Right ergonomic circular control cluster
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 18.dp, bottom = 18.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    CircleGlassBtn(
                        icon = if (state.cameraMode == CameraMode.FIRST_PERSON) Icons.Filled.Visibility else Icons.Filled.Videocam,
                        contentDesc = stringResource(id = R.string.cd_camera_toggle),
                        tint = TextPrimary,
                        testTag = "camera_toggle_button",
                        sizeDp = 50,
                        onClick = onToggleCamera
                    )
                    SprintGlassBtn(onSprintChange = onSprintChange)
                    Surface(
                        onClick = onJump,
                        shape = CircleShape,
                        color = BrandAmber,
                        shadowElevation = 6.dp,
                        modifier = Modifier.size(56.dp).testTag("jump_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.ArrowUpward, contentDescription = stringResource(id = R.string.action_jump), tint = ObsidianBg, modifier = Modifier.size(24.dp))
                        }
                    }
                }
            }

            // Floating frosted rounded bottom app dock
            val dockItems = listOf(
                DockPill("Toko", Icons.Filled.Storefront, PanelTab.SHOP, BrandAmber),
                DockPill("PC", Icons.Filled.Computer, PanelTab.PC_MANAGE, SteelCyan),
                DockPill("Barang", Icons.Filled.Inventory2, PanelTab.INVENTORY, StatusAmber),
                DockPill("Tim", Icons.Filled.Groups, PanelTab.STAFF, StatusGreen),
                DockPill("Quest", Icons.Filled.EmojiEvents, PanelTab.QUEST, if (claimableQuests > 0) StatusAmber else Color(0xFFA78BFA), badge = claimableQuests),
                DockPill("Peta", Icons.Filled.Map, PanelTab.MAP, SteelBlue),
                DockPill("Save", Icons.Filled.Save, PanelTab.SAVE_LOAD, StatusGreen)
            )
            Surface(
                color = Color(0xC80D1424),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, GlassRim),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    dockItems.forEach { item ->
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(50))
                                .testTag("dock_${item.tab.name.lowercase()}")
                                .clickable { onOpenPanel(item.tab) }
                                .padding(horizontal = 10.dp)
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(1.dp)
                            ) {
                                Icon(item.icon, contentDescription = item.label, tint = item.accent, modifier = Modifier.size(18.dp))
                                Text(item.label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.SemiBold), color = TextPrimary)
                            }
                            if (item.badge > 0) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = 2.dp)
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(StatusRed),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${item.badge}", fontSize = 8.sp, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class DockPill(
    val label: String,
    val icon: ImageVector,
    val tab: PanelTab,
    val accent: Color,
    val badge: Int = 0
)

@Composable
private fun StatusDotIcon(icon: ImageVector, tint: Color, desc: String) {
    Icon(icon, contentDescription = desc, tint = tint, modifier = Modifier.size(15.dp))
}

@Composable
private fun CircleGlassBtn(
    icon: ImageVector,
    contentDesc: String,
    tint: Color,
    testTag: String,
    sizeDp: Int = 48,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color(0xC00D1424),
        border = BorderStroke(1.dp, GlassRim),
        modifier = Modifier.size(sizeDp.dp).testTag(testTag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ModernJoystick(onMove: (Float, Float) -> Unit) {
    val maxRadiusPx = 78f
    var knobX by remember { mutableFloatStateOf(0f) }
    var knobY by remember { mutableFloatStateOf(0f) }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(100.dp)
            .clip(CircleShape)
            .background(Color(0x550D1424))
            .border(1.5.dp, GlassRim, CircleShape)
            .testTag("virtual_joystick")
            .pointerInput(Unit) {
                detectDragGestures(
                    onDragEnd = { knobX = 0f; knobY = 0f; onMove(0f, 0f) },
                    onDragCancel = { knobX = 0f; knobY = 0f; onMove(0f, 0f) }
                ) { change, dragAmount ->
                    change.consume()
                    val nx = knobX + dragAmount.x
                    val ny = knobY + dragAmount.y
                    val d = hypot(nx, ny)
                    if (d > maxRadiusPx) {
                        knobX = (nx / d) * maxRadiusPx
                        knobY = (ny / d) * maxRadiusPx
                    } else {
                        knobX = nx; knobY = ny
                    }
                    onMove(knobX / maxRadiusPx, -knobY / maxRadiusPx)
                }
            }
    ) {
        Box(
            modifier = Modifier
                .offset { IntOffset(knobX.roundToInt(), knobY.roundToInt()) }
                .size(40.dp)
                .clip(CircleShape)
                .background(Brush.radialGradient(listOf(Color.White, SteelCyan)))
                .border(2.dp, Color(0x990D1424), CircleShape)
        )
    }
}

@Composable
private fun SprintGlassBtn(onSprintChange: (Boolean) -> Unit) {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    LaunchedEffect(pressed) { onSprintChange(pressed) }

    Surface(
        onClick = {},
        interactionSource = src,
        shape = CircleShape,
        color = if (pressed) StatusGreen else Color(0xC00D1424),
        border = BorderStroke(1.dp, if (pressed) StatusGreen else GlassRim),
        modifier = Modifier.size(50.dp).testTag("sprint_button")
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.AutoMirrored.Filled.DirectionsRun,
                contentDescription = stringResource(id = R.string.action_sprint),
                tint = if (pressed) ObsidianBg else StatusGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}
