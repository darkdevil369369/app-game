package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HarborCatalog
import com.example.model.MergeChain
import com.example.model.MergeItemDef
import com.example.ui.components.MergeItemArtwork
import com.example.ui.theme.BoardFrameGold
import com.example.ui.theme.CoinGold
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.GemAmethystSoft
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunlitCream
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.WhitePure
import com.example.viewmodel.HarborUiState

@Composable
fun AlbumScreen(
    uiState: HarborUiState,
    onClaimDiscoveryGem: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalDiscoverable = HarborCatalog.discoverableItems.size
    val discoveredCount = uiState.discoveries.keys.count { id ->
        HarborCatalog.discoverableItems.any { it.id == id }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF104956), Color(0xFF1A6271), Color(0xFF0E3440))
                )
            )
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 66.dp, bottom = 92.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                        .padding(horizontal = 4.dp)
                ) {
                    Text(
                        text = "Harbor Discovery Album",
                        style = MaterialTheme.typography.headlineMedium.copy(color = WhitePure)
                    )
                    Text(
                        text = "$discoveredCount / $totalDiscoverable Gourmet Creations Unlocked • Tap glowing tiles to claim +5 💎!",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color(0xFFD2EEF2))
                    )
                }
            }

        // 3 Merge Chains
        listOf(MergeChain.COFFEE, MergeChain.BAKERY, MergeChain.SEAFOOD).forEach { chain ->
            item(key = chain.name) {
                val chainItems = HarborCatalog.discoverableItems.filter { it.chain == chain }
                AlbumChainCard(
                    chain = chain,
                    items = chainItems,
                    discoveries = uiState.discoveries,
                    onClaim = onClaimDiscoveryGem,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 560.dp)
                )
            }
        }

        // Suspect & Cast Dossier
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .shadow(4.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(WhitePure)
                    .border(1.5.dp, BoardFrameGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(14.dp)
            ) {
                Text(
                    text = "Harbor Cast & Suspects",
                    style = MaterialTheme.typography.titleLarge.copy(color = EspressoWood)
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CharacterDossierTile(
                        name = "Maya",
                        role = "Bistro Chef & Heir",
                        bio = "Determined to save her grandmother's pier bistro from sabotage.",
                        drawableRes = R.drawable.img_maya_portrait_1795691855041,
                        accentColor = SunsetCoral,
                        contentDesc = stringResource(R.string.maya_portrait_desc),
                        modifier = Modifier.weight(1f)
                    )
                    CharacterDossierTile(
                        name = "Marco",
                        role = "Marina Architect",
                        bio = "Smooth rival with deep Harbor Council secrets... ally or suspect?",
                        drawableRes = R.drawable.img_marco_portrait_1795691854603,
                        accentColor = HarborTeal,
                        contentDesc = stringResource(R.string.marco_portrait_desc),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
    }
}

@Composable
private fun AlbumChainCard(
    chain: MergeChain,
    items: List<MergeItemDef>,
    discoveries: Map<String, Boolean>,
    onClaim: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .shadow(4.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .background(WhitePure)
            .border(1.5.dp, BoardFrameGold.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
            .padding(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(chain.displayName, style = MaterialTheme.typography.titleLarge.copy(color = EspressoWood))
                Text(chain.subtitle, style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary))
            }
            val chainUnlocked = items.count { it.id in discoveries }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(WarmLinen)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$chainUnlocked/${items.size}",
                    style = MaterialTheme.typography.labelLarge.copy(color = HarborTeal)
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        // 2 rows of 3 items
        items.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { def ->
                    val isUnlocked = def.id in discoveries
                    val isClaimable = discoveries[def.id] == false
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                when {
                                    isClaimable -> GemAmethystSoft
                                    isUnlocked -> WarmLinen
                                    else -> SunlitCream
                                }
                            )
                            .border(
                                width = if (isClaimable) 2.dp else 1.dp,
                                color = if (isClaimable) GemAmethyst else BoardFrameGold.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable(enabled = isClaimable) { onClaim(def.id) }
                            .testTag("album_item_${def.id}")
                            .padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.size(50.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isUnlocked) {
                                MergeItemArtwork(
                                    itemId = def.id,
                                    modifier = Modifier.fillMaxSize(),
                                    showTierBadge = true
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = "Locked",
                                    tint = InkSecondary.copy(alpha = 0.45f),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = if (isUnlocked) def.shortLabel else "Lv.${def.tier} ???",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = if (isUnlocked) EspressoWood else InkSecondary
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        if (isClaimable) {
                            Spacer(Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(GemAmethyst)
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "+5 💎",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = WhitePure,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        } else if (isUnlocked) {
                            Text(
                                text = "✓",
                                style = MaterialTheme.typography.labelSmall.copy(color = EmeraldReady)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CharacterDossierTile(
    name: String,
    role: String,
    bio: String,
    drawableRes: Int,
    accentColor: androidx.compose.ui.graphics.Color,
    contentDesc: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(WarmLinen)
            .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDesc,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(CircleShape)
                .border(2.5.dp, CoinGold, CircleShape)
        )
        Spacer(Modifier.height(6.dp))
        Text(name, style = MaterialTheme.typography.titleMedium.copy(color = EspressoWood))
        Text(role, style = MaterialTheme.typography.labelSmall.copy(color = accentColor))
        Spacer(Modifier.height(4.dp))
        Text(
            text = bio,
            style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary, fontSize = 11.sp),
            textAlign = TextAlign.Center
        )
    }
}
