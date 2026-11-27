package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HarborCatalog
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.EnergySky
import com.example.ui.theme.EnergySkyDark
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.GemAmethystDark
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.WhitePure

/**
 * Floating translucent game-style top currency HUD designed to float cleanly over
 * both the full-bleed Harbor Bistro scene and the sunlit Merge Table.
 */
@Composable
fun TopCurrencyHud(
    level: Int,
    energy: Int,
    nextEnergySeconds: Int,
    coins: Int,
    gems: Int,
    soundEnabled: Boolean,
    hasDailyBonus: Boolean,
    onOpenEnergyDialog: () -> Unit,
    onToggleSound: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xCC1E100A), Color(0x661E100A), Color.Transparent)
                )
            )
            .statusBarsPadding()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        // Level Star Medallion
        Box(
            modifier = Modifier
                .size(40.dp)
                .shadow(6.dp, CircleShape)
                .clip(CircleShape)
                .background(Brush.verticalGradient(listOf(Color(0xFFFFE57F), CoinGold, CoinGoldDark)))
                .border(2.dp, WhitePure, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = null,
                    tint = WhitePure,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "$level",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        color = EspressoWood,
                        fontSize = 12.sp
                    )
                )
            }
        }

        // Glossy Energy Capsule
        Row(
            modifier = Modifier
                .weight(1.25f)
                .shadow(5.dp, RoundedCornerShape(22.dp))
                .clip(RoundedCornerShape(22.dp))
                .background(Brush.verticalGradient(listOf(Color(0xEE3C2319), Color(0xEE24130D))))
                .border(
                    width = 1.8.dp,
                    color = if (hasDailyBonus) CoinGold else EnergySky,
                    shape = RoundedCornerShape(22.dp)
                )
                .clickable(onClick = onOpenEnergyDialog)
                .testTag("hud_energy_button")
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFF66D1FF), EnergySky, EnergySkyDark)))
                    .border(1.dp, WhitePure.copy(alpha = 0.7f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Bolt, contentDescription = null, tint = WhitePure, modifier = Modifier.size(16.dp))
            }
            Spacer(Modifier.width(5.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$energy",
                    style = MaterialTheme.typography.labelLarge.copy(
                        color = WhitePure,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    ),
                    maxLines = 1
                )
                if (energy < HarborCatalog.MAX_ENERGY) {
                    Text(
                        text = "+1 (${nextEnergySeconds}s)",
                        style = MaterialTheme.typography.labelSmall.copy(color = Color(0xFF7AD8FF), fontSize = 9.sp),
                        maxLines = 1
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(if (hasDailyBonus) CoinGold else Color(0xFF28B86A))
                    .border(1.dp, WhitePure, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.refill_energy_desc),
                    tint = if (hasDailyBonus) InkPrimary else WhitePure,
                    modifier = Modifier.size(15.dp)
                )
            }
        }

        // Gold Coins Capsule
        GameResourceCapsule(
            value = "$coins",
            badgeColors = listOf(Color(0xFFFFE57F), CoinGold, CoinGoldDark),
            borderColor = CoinGold,
            icon = Icons.Rounded.MonetizationOn,
            modifier = Modifier
                .weight(1f)
                .testTag("hud_coins_pill")
        )

        // Gems Capsule
        GameResourceCapsule(
            value = "$gems",
            badgeColors = listOf(Color(0xFFD094FF), GemAmethyst, GemAmethystDark),
            borderColor = GemAmethyst,
            icon = Icons.Rounded.Diamond,
            modifier = Modifier
                .weight(0.9f)
                .testTag("hud_gems_pill")
        )

        // Floating Sound Toggle
        Box(
            modifier = Modifier
                .size(38.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .background(Color(0xCC2B160F))
                .border(1.5.dp, WhitePure.copy(alpha = 0.55f), CircleShape)
                .clickable(onClick = onToggleSound)
                .testTag("hud_sound_toggle"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (soundEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                contentDescription = stringResource(
                    if (soundEnabled) R.string.sound_on_desc else R.string.sound_off_desc
                ),
                tint = WhitePure,
                modifier = Modifier.size(19.dp)
            )
        }
    }
}

@Composable
private fun GameResourceCapsule(
    value: String,
    badgeColors: List<Color>,
    borderColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .shadow(5.dp, RoundedCornerShape(22.dp))
            .clip(RoundedCornerShape(22.dp))
            .background(Brush.verticalGradient(listOf(Color(0xEE3C2319), Color(0xEE24130D))))
            .border(1.8.dp, borderColor.copy(alpha = 0.9f), RoundedCornerShape(22.dp))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(23.dp)
                .clip(CircleShape)
                .background(Brush.verticalGradient(badgeColors))
                .border(1.dp, WhitePure.copy(alpha = 0.7f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = WhitePure, modifier = Modifier.size(15.dp))
        }
        Spacer(Modifier.width(5.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.labelLarge.copy(
                color = WhitePure,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.5.sp
            ),
            maxLines = 1
        )
    }
}
