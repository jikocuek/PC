package com.example.ui

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.theme.*

@Composable
fun MainMenuScreen(
    hasAutosave: Boolean,
    onNewGame: () -> Unit,
    onContinue: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val inf = rememberInfiniteTransition(label = "menu_fx")
    val pulse by inf.animateFloat(
        initialValue = 0.72f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(1500, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )
    val heroScale by inf.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(9000, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "hero_pan"
    )

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        // Subtle Ken Burns slow zoom on widescreen hero art
        Image(
            painter = painterResource(id = R.drawable.img_warnet_hero_1797652979619),
            contentDescription = stringResource(id = R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = heroScale
                    scaleY = heroScale
                }
        )

        // Modern soft sapphire-tinted atmospheric gradient
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(
                        colorStops = arrayOf(
                            0.0f to Color(0xEE080D18),
                            0.42f to Color(0xA6080D18),
                            0.74f to Color(0x38080D18),
                            1.0f to Color(0x28080D18)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x55080D18), Color.Transparent, Color(0xCC080D18))
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 28.dp, vertical = 20.dp)
        ) {
            // Top bar: Studio chip + Live status pill
            Row(
                modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color(0x99101727),
                    border = BorderStroke(1.dp, GlassRim)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(StatusGreen.copy(alpha = pulse))
                        )
                        Text(
                            text = "SERVER LOKAL • 24/7",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = TextPrimary
                        )
                    }
                }

                // Round frosted Settings button in top-right
                Surface(
                    onClick = onOpenSettings,
                    shape = CircleShape,
                    color = Color(0x99101727),
                    border = BorderStroke(1.dp, GlassRim),
                    modifier = Modifier.size(48.dp).testTag("menu_settings_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            Icons.Filled.Settings,
                            contentDescription = stringResource(id = R.string.menu_settings),
                            tint = TextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Left floating title + modern pill CTA
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .widthIn(max = 390.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SteelCyan.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, SteelCyan.copy(alpha = 0.45f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Filled.Wifi, contentDescription = null, tint = SteelCyan, modifier = Modifier.size(13.dp))
                        Text(
                            text = "BY JIKO  •  3D TYCOON",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 1.sp),
                            color = SteelCyan
                        )
                    }
                }

                Text(
                    text = "WARNET LIFE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 52.sp,
                        lineHeight = 52.sp,
                        fontWeight = FontWeight.Bold,
                        brush = Brush.horizontalGradient(listOf(Color.White, Color(0xFFBAE6FD), SteelCyan))
                    )
                )

                Text(
                    text = "Bangun warnet impian, upgrade rig gaming, dan layani 12 tipe pelanggan hidup di kota 3D.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextSecondary
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Sleek vibrant gradient pill CTA
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .height(52.dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                Brush.horizontalGradient(listOf(SteelCyan, StatusGreen))
                            )
                            .testTag("new_game_button")
                            .clickable { onNewGame() }
                            .padding(horizontal = 26.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = ObsidianBg, modifier = Modifier.size(22.dp))
                            Text(
                                text = if (hasAutosave) "GAME BARU" else "MAIN SEKARANG",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp),
                                color = ObsidianBg
                            )
                        }
                    }

                    if (hasAutosave) {
                        Surface(
                            onClick = onContinue,
                            shape = RoundedCornerShape(50),
                            color = Color(0xB8101727),
                            border = BorderStroke(1.dp, GlassRim),
                            modifier = Modifier.height(52.dp).testTag("continue_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 20.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Filled.Restore, contentDescription = null, tint = BrandAmber, modifier = Modifier.size(18.dp))
                                Text(
                                    text = "LANJUT",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Bottom-right sleek frosted game stats card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color(0x99101727),
                border = BorderStroke(1.dp, GlassRim),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    MenuMiniStat("12", "TIPE NPC", SteelCyan)
                    Box(modifier = Modifier.width(1.dp).height(22.dp).background(GlassRim))
                    MenuMiniStat("8", "RIG PC", BrandAmber)
                    Box(modifier = Modifier.width(1.dp).height(22.dp).background(GlassRim))
                    MenuMiniStat("5", "CHAPTER", StatusGreen)
                }
            }
        }
    }
}

@Composable
private fun MenuMiniStat(num: String, label: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(num, style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp), color = color)
        Text(label, style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp, letterSpacing = 0.8.sp), color = TextSecondary)
    }
}
