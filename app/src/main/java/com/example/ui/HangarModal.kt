package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.game.HudState
import com.example.game.NumberFormatter
import com.example.game.ROCKET_FLEET
import com.example.game.RocketSpec
import com.example.ui.theme.CardDarkBg
import com.example.ui.theme.CosmicAmber
import com.example.ui.theme.CosmicCrimson
import com.example.ui.theme.CosmicEmerald
import com.example.ui.theme.CosmicOrange
import com.example.ui.theme.CosmicPink
import com.example.ui.theme.CosmicSky
import com.example.ui.theme.CosmicSkyLight
import com.example.ui.theme.GlassPanelBg
import com.example.ui.theme.GlassPanelBorder
import com.example.ui.theme.SpaceObsidian
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary

@Composable
fun HangarModal(
    hud: HudState,
    onDismiss: () -> Unit,
    onUpgradeMagnet: () -> Unit,
    onUpgradeBooster: () -> Unit,
    onSelectRocket: (Int) -> Unit,
    onBuyRocket: (Int) -> Unit
) {
    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xD9020617))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .safeDrawingPadding()
            .padding(12.dp)
            .testTag("hangar_modal_backdrop"),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = GlassPanelBg,
            border = BorderStroke(1.dp, Color(0x40FFFFFF)),
            shadowElevation = 18.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 680.dp)
                .fillMaxHeight(0.90f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .testTag("hangar_modal_sheet")
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xF20F172A))
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.hangar_title),
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.hangar_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 2
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E293B))
                                .border(1.dp, CosmicSky.copy(alpha = 0.45f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(text = "💎", fontSize = 14.sp)
                            Text(
                                text = NumberFormatter.formatNumber(hud.diamonds),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = CosmicSkyLight
                            )
                        }

                        val closeCd = stringResource(R.string.cd_close_hangar)
                        Surface(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            color = CosmicCrimson.copy(alpha = 0.25f),
                            border = BorderStroke(1.dp, CosmicCrimson.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("close_hangar_button")
                                .semantics { contentDescription = closeCd }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(GlassPanelBorder)
                )

                // Scrollable Body with Adaptive 1-or-2 Column Layout
                BoxWithConstraints(modifier = Modifier.weight(1f)) {
                    val useTwoColumns = maxWidth >= 520.dp
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // System Upgrades Section
                        item {
                            Text(
                                text = stringResource(R.string.hangar_upgrades_section),
                                style = MaterialTheme.typography.labelLarge,
                                color = CosmicAmber
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            if (useTwoColumns) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    UpgradeCard(
                                        icon = "🧲",
                                        title = stringResource(R.string.upgrade_magnet_title),
                                        level = hud.magnetLevel,
                                        description = stringResource(R.string.upgrade_magnet_desc),
                                        cost = hud.magnetCost,
                                        canAfford = hud.diamonds >= hud.magnetCost,
                                        accentColor = CosmicPink,
                                        buttonColor = Color(0xFFDB2777),
                                        testTag = "buy_magnet_button",
                                        onClick = onUpgradeMagnet,
                                        modifier = Modifier.weight(1f)
                                    )
                                    UpgradeCard(
                                        icon = "🔥",
                                        title = stringResource(R.string.upgrade_turbo_title),
                                        level = hud.boosterLevel,
                                        description = stringResource(R.string.upgrade_turbo_desc),
                                        cost = hud.boosterCost,
                                        canAfford = hud.diamonds >= hud.boosterCost,
                                        accentColor = CosmicAmber,
                                        buttonColor = Color(0xFFD97706),
                                        testTag = "buy_booster_button",
                                        onClick = onUpgradeBooster,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    UpgradeCard(
                                        icon = "🧲",
                                        title = stringResource(R.string.upgrade_magnet_title),
                                        level = hud.magnetLevel,
                                        description = stringResource(R.string.upgrade_magnet_desc),
                                        cost = hud.magnetCost,
                                        canAfford = hud.diamonds >= hud.magnetCost,
                                        accentColor = CosmicPink,
                                        buttonColor = Color(0xFFDB2777),
                                        testTag = "buy_magnet_button",
                                        onClick = onUpgradeMagnet
                                    )
                                    UpgradeCard(
                                        icon = "🔥",
                                        title = stringResource(R.string.upgrade_turbo_title),
                                        level = hud.boosterLevel,
                                        description = stringResource(R.string.upgrade_turbo_desc),
                                        cost = hud.boosterCost,
                                        canAfford = hud.diamonds >= hud.boosterCost,
                                        accentColor = CosmicAmber,
                                        buttonColor = Color(0xFFD97706),
                                        testTag = "buy_booster_button",
                                        onClick = onUpgradeBooster
                                    )
                                }
                            }
                        }

                        // Rocket Fleet Section Header
                        item {
                            Text(
                                text = stringResource(R.string.hangar_fleet_section),
                                style = MaterialTheme.typography.labelLarge,
                                color = CosmicSkyLight
                            )
                        }

                        // Rocket Fleet Cards
                        val rows = if (useTwoColumns) ROCKET_FLEET.chunked(2) else ROCKET_FLEET.map { listOf(it) }
                        items(rows.size) { rowIdx ->
                            val rowRockets = rows[rowIdx]
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowRockets.forEach { rocket ->
                                    RocketFleetCard(
                                        rocket = rocket,
                                        isUnlocked = hud.unlockedRockets.contains(rocket.id),
                                        isSelected = hud.currentRocket.id == rocket.id,
                                        canAfford = hud.diamonds >= rocket.cost,
                                        onSelect = { onSelectRocket(rocket.id) },
                                        onBuy = { onBuyRocket(rocket.id) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (useTwoColumns && rowRockets.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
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
private fun UpgradeCard(
    icon: String,
    title: String,
    level: Int,
    description: String,
    cost: Long,
    canAfford: Boolean,
    accentColor: Color,
    buttonColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = CardDarkBg,
        border = BorderStroke(1.dp, GlassPanelBorder),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.20f))
                        .border(1.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = icon, fontSize = 22.sp)
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = stringResource(R.string.label_level, level),
                            style = MaterialTheme.typography.labelMedium,
                            color = accentColor
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                }
            }

            Button(
                onClick = onClick,
                enabled = canAfford,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = buttonColor,
                    contentColor = Color.White,
                    disabledContainerColor = buttonColor.copy(alpha = 0.35f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag(testTag)
            ) {
                Text(
                    text = stringResource(R.string.action_upgrade_cost, NumberFormatter.formatNumber(cost)),
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun RocketFleetCard(
    rocket: RocketSpec,
    isUnlocked: Boolean,
    isSelected: Boolean,
    canAfford: Boolean,
    onSelect: () -> Unit,
    onBuy: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (isSelected) Color(0xE6082F49) else CardDarkBg,
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) CosmicSky else GlassPanelBorder
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(text = rocket.icon, fontSize = 26.sp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = rocket.name,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(Color(0x1AFFFFFF))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = rocket.tag,
                            style = MaterialTheme.typography.labelSmall,
                            color = CosmicAmber,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Text(
                text = rocket.desc,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x59000000))
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "🚀 ${stringResource(R.string.stat_power, NumberFormatter.formatPower(rocket.power))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CosmicSkyLight
                )
                Text(
                    text = "⚡ ${stringResource(R.string.stat_max_speed, NumberFormatter.formatNumber(rocket.maxSpeed))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = CosmicEmerald
                )
            }

            when {
                isSelected -> {
                    Surface(
                        onClick = onSelect,
                        shape = RoundedCornerShape(12.dp),
                        color = CosmicEmerald.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, CosmicEmerald.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rocket_selected_${rocket.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = stringResource(R.string.action_selected),
                                style = MaterialTheme.typography.labelLarge,
                                color = CosmicEmerald
                            )
                        }
                    }
                }
                isUnlocked -> {
                    Button(
                        onClick = onSelect,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF0284C7),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("rocket_select_${rocket.id}")
                    ) {
                        Text(
                            text = stringResource(R.string.action_select_rocket),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
                else -> {
                    val alpha = if (canAfford) 1f else 0.4f
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        CosmicAmber.copy(alpha = alpha),
                                        CosmicOrange.copy(alpha = alpha)
                                    )
                                )
                            )
                            .clickable(enabled = canAfford, onClick = onBuy)
                            .testTag("rocket_buy_${rocket.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = stringResource(
                                R.string.action_buy_rocket,
                                NumberFormatter.formatNumber(rocket.cost)
                            ),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Black),
                            color = SpaceObsidian.copy(alpha = if (canAfford) 1f else 0.7f)
                        )
                    }
                }
            }
        }
    }
}
