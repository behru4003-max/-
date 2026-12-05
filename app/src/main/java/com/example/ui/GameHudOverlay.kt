package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.FlightLand
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.HudState
import com.example.game.NumberFormatter
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicEmerald
import com.example.ui.theme.CosmicFuchsia
import com.example.ui.theme.CosmicIndigo
import com.example.ui.theme.CosmicOrange
import com.example.ui.theme.CosmicPurple
import com.example.ui.theme.CosmicRose
import com.example.ui.theme.CosmicSky
import com.example.ui.theme.CosmicSkyLight
import com.example.ui.theme.CosmicSkyPale
import com.example.ui.theme.CosmicYellow
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SpaceObsidian
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import kotlin.math.abs

@Composable
fun GameHudOverlay(
    hud: HudState,
    onBoostTap: () -> Unit,
    onOpenHangar: () -> Unit,
    onToggleSound: () -> Unit,
    onReturnToBase: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxSize()) {
        // TOP HUD: Cosmic Header Badge + Stats + Controls
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Top glowing badge: "легендарный некруз 11а"
            CosmicHeaderPill()

            Spacer(modifier = Modifier.height(6.dp))

            // Main HUD Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                // Left column: Diamonds & Record
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.widthIn(min = 96.dp, max = 128.dp)
                ) {
                    GlassCard(
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.testTag("diamonds_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(text = "💎", fontSize = 18.sp)
                            Column {
                                Text(
                                    text = stringResource(R.string.label_diamonds),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CosmicSkyLight,
                                    maxLines = 1
                                )
                                Text(
                                    text = NumberFormatter.formatNumber(hud.diamonds),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    GlassCard(
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("record_card")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "🏆", fontSize = 12.sp)
                            Text(
                                text = NumberFormatter.formatAltitude(hud.maxAltitude),
                                style = MaterialTheme.typography.labelMedium,
                                color = CosmicAmber,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Center panel: Zone, Altitude, Speed, CPS, Progress Bar
                GlassCard(
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("altitude_hud_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Zone Pill
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(CosmicSky.copy(alpha = 0.25f))
                                .border(1.dp, CosmicSky.copy(alpha = 0.38f), CircleShape)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = hud.zoneName,
                                style = MaterialTheme.typography.labelSmall,
                                color = CosmicSkyPale,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }

                        Spacer(modifier = Modifier.height(3.dp))

                        // Current Altitude
                        Text(
                            text = NumberFormatter.formatAltitude(hud.altitude),
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Black),
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        // Speed & CPS row
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val isDescending = hud.velocity < -0.05
                            val speedText = if (isDescending) {
                                "⚡ ↓ ${NumberFormatter.formatNumber(abs(hud.velocity))} км/с"
                            } else {
                                "⚡ ${NumberFormatter.formatNumber(hud.velocity)} км/с"
                            }
                            Text(
                                text = speedText,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isDescending) CosmicRose else CosmicEmerald,
                                maxLines = 1
                            )
                            Text(
                                text = "🔥 ${hud.cps} кл/с",
                                style = MaterialTheme.typography.labelSmall,
                                color = CosmicAmber,
                                maxLines = 1
                            )
                        }

                        Spacer(modifier = Modifier.height(5.dp))

                        // Zone progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(Color(0xE61E293B))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(hud.zoneProgress.coerceIn(0f, 1f))
                                    .height(6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(CosmicSky, CosmicIndigo, CosmicFuchsia)
                                        )
                                    )
                            )
                        }
                    }
                }

                // Right column: Sound Toggle + Return to Launchpad
                Column(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    horizontalAlignment = Alignment.End
                ) {
                    val soundCd = stringResource(R.string.cd_sound_toggle)
                    Surface(
                        onClick = onToggleSound,
                        shape = RoundedCornerShape(16.dp),
                        color = GlassPanelBg,
                        border = BorderStroke(1.dp, GlassPanelBorder),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("sound_toggle_button")
                            .semantics { contentDescription = soundCd }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (hud.soundEnabled) {
                                    Icons.AutoMirrored.Filled.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                },
                                contentDescription = null,
                                tint = if (hud.soundEnabled) CosmicSkyLight else TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    AnimatedVisibility(
                        visible = hud.showReturnBtn,
                        enter = fadeIn() + slideInVertically { -it / 2 },
                        exit = fadeOut() + slideOutVertically { -it / 2 }
                    ) {
                        val landCd = stringResource(R.string.cd_return_base)
                        Surface(
                            onClick = onReturnToBase,
                            shape = RoundedCornerShape(12.dp),
                            color = GlassPanelBg,
                            border = BorderStroke(1.dp, CosmicRose.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("return_base_button")
                                .semantics { contentDescription = landCd }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.FlightLand,
                                    contentDescription = null,
                                    tint = CosmicRose,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_return_base),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CosmicRose,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }

            // Milestone Toast Banner
            Spacer(modifier = Modifier.height(10.dp))
            AnimatedVisibility(
                visible = hud.banner != null,
                enter = fadeIn(tween(260)) + slideInVertically(tween(260)) { -24 },
                exit = fadeOut(tween(300)) + slideOutVertically(tween(300)) { -24 }
            ) {
                hud.banner?.let { banner ->
                    GlassCard(
                        shape = RoundedCornerShape(18.dp),
                        borderColor = CosmicAmber.copy(alpha = 0.6f),
                        modifier = Modifier
                            .fillMaxWidth(0.92f)
                            .widthIn(max = 420.dp)
                            .testTag("milestone_banner")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = banner.sub,
                                style = MaterialTheme.typography.labelMedium,
                                color = CosmicAmber,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = banner.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                                color = MaterialTheme.colorScheme.onBackground,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // BOTTOM AREA: Floating Tap Hint + Control Bar
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Start Hint
            AnimatedVisibility(
                visible = hud.showTapHint,
                enter = fadeIn(tween(250)),
                exit = fadeOut(tween(250))
            ) {
                val floatTransition = rememberInfiniteTransition(label = "hintFloat")
                val offsetY by floatTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = -5f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(1150, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "hintOffset"
                )
                Box(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .offset(y = offsetY.dp)
                        .clip(CircleShape)
                        .background(GlassPanelBg)
                        .border(1.dp, CosmicSky.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 14.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = stringResource(R.string.hint_tap_to_fly),
                        style = MaterialTheme.typography.labelMedium,
                        color = CosmicSkyPale,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                // Active Rocket Quick Card
                val openHangarCd = stringResource(R.string.cd_open_hangar)
                Surface(
                    onClick = onOpenHangar,
                    shape = RoundedCornerShape(18.dp),
                    color = GlassPanelBg,
                    border = BorderStroke(1.dp, GlassPanelBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("quick_rocket_card")
                        .semantics { contentDescription = openHangarCd }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Text(text = hud.currentRocket.icon, fontSize = 22.sp)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.label_ship),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted,
                                maxLines = 1
                            )
                            Text(
                                text = hud.currentRocket.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onBackground,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Primary Boost Action Button (instant pointer-down response for rapid arcade tapping)
                BoostActionButton(
                    onBoostTap = onBoostTap,
                    modifier = Modifier.testTag("boost_action_button")
                )

                // Pulsing Hangar Button with affordable badge
                HangarActionButton(
                    showBadge = hud.canBuyAnything,
                    onClick = onOpenHangar,
                    modifier = Modifier.testTag("open_hangar_button")
                )
            }
        }
    }
}

@Composable
private fun CosmicHeaderPill() {
    Box(
        modifier = Modifier
            .shadow(
                elevation = 10.dp,
                shape = CircleShape,
                ambientColor = CosmicAmber,
                spotColor = CosmicAmber
            )
            .clip(CircleShape)
            .background(Color(0xE6020617))
            .border(1.dp, CosmicAmber.copy(alpha = 0.65f), CircleShape)
            .padding(horizontal = 20.dp, vertical = 5.dp)
            .testTag("cosmic_header_badge")
    ) {
        Text(
            text = stringResource(R.string.cosmic_header_badge),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Black,
                brush = Brush.horizontalGradient(
                    listOf(Color(0xFFFDE68A), CosmicYellow, CosmicSkyLight)
                )
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun BoostActionButton(
    onBoostTap: () -> Unit,
    modifier: Modifier = Modifier
) {
    var pressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.90f else 1.0f,
        animationSpec = tween(70),
        label = "boostScale"
    )
    val boostCd = stringResource(R.string.cd_boost)

    Box(
        modifier = modifier
            .scale(scale)
            .shadow(12.dp, RoundedCornerShape(18.dp), spotColor = CosmicAmber)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    listOf(CosmicYellow, CosmicAmber, CosmicOrange)
                )
            )
            .border(2.dp, Color(0xB3FEF08A), RoundedCornerShape(18.dp))
            .minimumInteractiveComponentSize()
            .semantics {
                contentDescription = boostCd
                role = Role.Button
            }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    pressed = true
                    onBoostTap()
                    waitForUpOrCancellation()
                    pressed = false
                }
            }
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(text = "🔥", fontSize = 18.sp)
            Text(
                text = stringResource(R.string.action_boost),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Black),
                color = SpaceObsidian,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun HangarActionButton(
    showBadge: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "hangarPulse")
    val pulseGlow by pulseTransition.animateFloat(
        initialValue = 8f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "hangarGlow"
    )
    val openHangarCd = stringResource(R.string.cd_open_hangar)

    Box(
        modifier = modifier
            .shadow(pulseGlow.dp, RoundedCornerShape(18.dp), spotColor = CosmicPurple)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(CosmicSky, CosmicIndigo, CosmicPurple)
                )
            )
            .clickable(onClick = onClick)
            .minimumInteractiveComponentSize()
            .semantics { contentDescription = openHangarCd }
            .padding(horizontal = 14.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "🛸 ${stringResource(R.string.action_hangar)}",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = Color.White,
                maxLines = 1
            )
            if (showBadge) {
                Box(
                    modifier = Modifier
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(CosmicAmber),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "!",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Black),
                        color = SpaceObsidian
                    )
                }
            }
        }
    }
}

@Composable
private fun GlassCard(
    shape: RoundedCornerShape,
    borderColor: Color = GlassPanelBorder,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        shape = shape,
        color = GlassPanelBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 6.dp,
        modifier = modifier
    ) {
        content()
    }
}
