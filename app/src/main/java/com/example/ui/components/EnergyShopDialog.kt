package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Diamond
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.ui.theme.BoardFrameGold
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.EnergySky
import com.example.ui.theme.EnergySkySoft
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.GemAmethystSoft
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunlitCream
import com.example.ui.theme.WhitePure

@Composable
fun EnergyShopDialog(
    canClaimDaily: Boolean,
    currentGems: Int,
    onClaimDaily: () -> Unit,
    onFreeEspressoBoost: () -> Unit,
    onGemFullRefill: () -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = SunlitCream,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(2.dp, BoardFrameGold, RoundedCornerShape(26.dp))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.energy_refill_title),
                        style = MaterialTheme.typography.headlineSmall.copy(color = EspressoWood)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("close_energy_dialog")
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EspressoWood)
                    }
                }

                Text(
                    text = "Keep your Espresso Machine, Brick Oven, and Dockside Crate buzzing!",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary)
                )

                Spacer(Modifier.height(14.dp))

                SupplyOptionCard(
                    title = "Daily Harbor Crate",
                    subtitle = "+50 ⚡ Energy  •  +10 💎 Gems  •  +35 🪙",
                    ctaText = if (canClaimDaily) "OPEN FREE" else "CLAIMED",
                    enabled = canClaimDaily,
                    icon = Icons.Rounded.CardGiftcard,
                    accent = CoinGold,
                    bgTint = CoinGoldSoft,
                    buttonColor = EmeraldReady,
                    testTag = "claim_daily_crate_btn",
                    onClick = onClaimDaily
                )

                Spacer(Modifier.height(10.dp))

                SupplyOptionCard(
                    title = "Barista Espresso Boost",
                    subtitle = "Instant +30 ⚡ Energy recharge",
                    ctaText = "FREE +30 ⚡",
                    enabled = true,
                    icon = Icons.Rounded.LocalCafe,
                    accent = EnergySky,
                    bgTint = EnergySkySoft,
                    buttonColor = HarborTeal,
                    testTag = "free_energy_boost_btn",
                    onClick = onFreeEspressoBoost
                )

                Spacer(Modifier.height(10.dp))

                SupplyOptionCard(
                    title = "Full Tank Refill",
                    subtitle = "Restore straight to 100 ⚡ Energy",
                    ctaText = "10 💎",
                    enabled = currentGems >= 10,
                    icon = Icons.Rounded.Diamond,
                    accent = GemAmethyst,
                    bgTint = GemAmethystSoft,
                    buttonColor = GemAmethyst,
                    testTag = "gem_energy_refill_btn",
                    onClick = onGemFullRefill
                )
            }
        }
    }
}

@Composable
private fun SupplyOptionCard(
    title: String,
    subtitle: String,
    ctaText: String,
    enabled: Boolean,
    icon: ImageVector,
    accent: Color,
    bgTint: Color,
    buttonColor: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(WhitePure)
            .border(1.5.dp, accent.copy(alpha = 0.45f), RoundedCornerShape(18.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(bgTint),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(24.dp))
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(color = EspressoWood))
            Text(subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary))
        }
        Spacer(Modifier.width(8.dp))
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = buttonColor),
            modifier = Modifier.testTag(testTag)
        ) {
            Text(ctaText, style = MaterialTheme.typography.labelLarge.copy(color = WhitePure))
        }
    }
}
