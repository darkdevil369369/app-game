package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.HarborCatalog
import com.example.model.RenovationTask
import com.example.ui.components.BurstEffect
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.StarburstParticleOverlay
import com.example.ui.theme.BoardFrameGold
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DramaCrimson
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.EmeraldReadyDark
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.HarborTealDark
import com.example.ui.theme.HarborTealSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunlitCream
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetCoralDark
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.WhitePure
import com.example.viewmodel.HarborUiState
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Full-bleed immersive Harbor Bistro World — directly mirrors Gossip Harbor's lush
 * interactive town/cafe world with live Before-After transformation, pulsing on-scene
 * renovation hotspots, floating Maya quest banner, and giant glossy PLAY MERGE CTA.
 */
@Composable
fun HarborCafeScreen(
    uiState: HarborUiState,
    onRenovateTask: (RenovationTask) -> Unit,
    onGoToMergeBoard: () -> Unit,
    onOpenAlbum: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var previewRuined by remember { mutableStateOf(false) }
    var showTasksSheet by remember { mutableStateOf(false) }
    var bursts by remember { mutableStateOf<List<BurstEffect>>(emptyList()) }
    var burstSeq by remember { mutableLongStateOf(0L) }

    val targetRestoreAlpha = if (previewRuined) 0f else uiState.restorationProgress
    val restoredAlpha by animateFloatAsState(
        targetValue = targetRestoreAlpha,
        animationSpec = tween(900),
        label = "bistro_world_blend"
    )

    val infinite = rememberInfiniteTransition(label = "harbor_world_anim")
    val bobOffset by infinite.animateFloat(
        initialValue = -6f,
        targetValue = 6f,
        animationSpec = infiniteRepeatable(tween(1100), RepeatMode.Reverse),
        label = "hotspot_bob"
    )
    val shimmerPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(4200), RepeatMode.Restart),
        label = "harbor_fireflies"
    )
    val playPulse by infinite.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "play_merge_pulse"
    )

    val nextTask = uiState.nextRenovationTask
    val completedPercent = (uiState.restorationProgress * 100).toInt()
    val unlockedClues = remember(uiState.completedTaskIds) {
        HarborCatalog.renovationTasks
            .filter { it.id in uiState.completedTaskIds && it.clueFound != null }
            .mapNotNull { it.clueFound }
    }

    Box(modifier = modifier.fillMaxSize()) {
        // FULL-BLEED ILLUSTRATED HARBOR BISTRO SCENE
        Image(
            painter = painterResource(id = R.drawable.img_cafe_ruined_1795691852321),
            contentDescription = stringResource(R.string.cafe_scene_desc),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Image(
            painter = painterResource(id = R.drawable.img_cafe_restored_1795691852606),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(restoredAlpha)
        )

        // Subtle atmospheric vignette for UI readability
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0.0f to Color(0x881A0E08),
                        0.22f to Color.Transparent,
                        0.72f to Color.Transparent,
                        1.0f to Color(0xCC1A0E08)
                    )
                )
        )

        // Animated Drifting Harbor Sunlight / Firefly Sparkles
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            for (i in 0 until 12) {
                val baseX = ((i * 89 + 37) % 100) / 100f * w
                val baseY = ((i * 61 + 23) % 72 + 16) / 100f * h
                val driftY = sin(shimmerPhase + i * 0.7f) * 18f
                val alpha = (0.35f + 0.55f * ((sin(shimmerPhase * 1.4f + i) + 1f) / 2f)).coerceIn(0.15f, 0.9f)
                val radius = if (i % 3 == 0) 5.5f else 3.2f
                drawCircle(
                    color = CoinGold.copy(alpha = alpha * 0.45f),
                    radius = radius * 2.4f,
                    center = Offset(baseX, baseY + driftY)
                )
                drawCircle(
                    color = Color(0xFFFFF8D6).copy(alpha = alpha),
                    radius = radius,
                    center = Offset(baseX, baseY + driftY)
                )
            }
        }

        // INTERACTIVE FLOATING ON-SCENE RENOVATION HOTSPOT PIN!
        if (nextTask != null) {
            val canAfford = uiState.profile.coins >= nextTask.coinCost
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val pinX = (constraints.maxWidth * nextTask.hotspotXFraction).roundToInt()
                val pinY = (constraints.maxHeight * nextTask.hotspotYFraction).roundToInt()

                Column(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (pinX - 240).coerceIn(24, (constraints.maxWidth - 480).coerceAtLeast(24)),
                                (pinY - 90 + bobOffset.roundToInt()).coerceIn(280, (constraints.maxHeight - 440).coerceAtLeast(280))
                            )
                        },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    GlossyGameButton(
                        onClick = {
                            if (canAfford) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                val id = ++burstSeq
                                bursts = bursts + BurstEffect(
                                    id = id,
                                    normX = nextTask.hotspotXFraction,
                                    normY = nextTask.hotspotYFraction,
                                    primaryColor = CoinGold,
                                    createdAtMs = System.currentTimeMillis()
                                )
                                onRenovateTask(nextTask)
                            } else {
                                onGoToMergeBoard()
                            }
                        },
                        topColor = if (canAfford) Color(0xFF39D98A) else Color(0xFFFFD54F),
                        bottomColor = if (canAfford) EmeraldReady else CoinGold,
                        lipColor = if (canAfford) EmeraldReadyDark else CoinGoldDark,
                        cornerRadius = 22.dp,
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 9.dp),
                        modifier = Modifier.testTag("scene_renovate_hotspot")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Build,
                                contentDescription = null,
                                tint = if (canAfford) WhitePure else EspressoWood,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Column {
                                Text(
                                    text = nextTask.title,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (canAfford) WhitePure else EspressoWood,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                )
                                Text(
                                    text = if (canAfford) "TAP TO RESTORE • ${nextTask.coinCost} 🪙" else "Need ${nextTask.coinCost} 🪙 (Play Merge)",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = if (canAfford) Color(0xFFE6FFF0) else EspressoWood.copy(alpha = 0.85f),
                                        fontSize = 10.sp
                                    )
                                )
                            }
                        }
                    }
                    // Glowing pin pointer dot on the building
                    Box(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(CoinGold)
                            .border(2.dp, WhitePure, CircleShape)
                    )
                }
            }
        }

        // TOP STORY DRAMA BANNER (Below floating currency HUD)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(top = 64.dp, start = 12.dp, end = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(8.dp, RoundedCornerShape(20.dp))
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xEEFFF8EE))
                    .border(2.dp, BoardFrameGold, RoundedCornerShape(20.dp))
                    .clickable { showTasksSheet = true }
                    .testTag("maya_story_quest_card")
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_maya_portrait_1795691855041),
                    contentDescription = stringResource(R.string.maya_portrait_desc),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.5.dp, CoinGold, CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(DramaCrimson)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (nextTask != null) "CH.${nextTask.chapter} MYSTERY" else "CASE SOLVED!",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = WhitePure,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 9.5.sp
                                )
                            )
                        }
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "$completedPercent% Restored",
                            style = MaterialTheme.typography.labelSmall.copy(color = HarborTeal)
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = if (nextTask != null) {
                            "\"${nextTask.subtitle}\""
                        } else {
                            "\"We saved Grandma's bistro & exposed Deputy Vance!\""
                        },
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = InkPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp
                        ),
                        maxLines = 2
                    )
                }

                if (uiState.completedTaskIds.isNotEmpty()) {
                    Spacer(Modifier.width(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(HarborTealSoft)
                            .clickable { previewRuined = !previewRuined }
                            .testTag("toggle_before_after")
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Visibility, contentDescription = "Toggle before and after", tint = HarborTeal, modifier = Modifier.size(15.dp))
                            Text(
                                text = if (previewRuined) "After" else "Before",
                                style = MaterialTheme.typography.labelSmall.copy(color = HarborTealDark, fontSize = 9.sp)
                            )
                        }
                    }
                }
            }
        }

        // BOTTOM FLOATING GAME CONTROLS (Tasks • Album • GIANT GLOSSY PLAY MERGE!)
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Left Cluster: Story Tasks & Discovery Album Glossy Icons
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FloatingWorldBadgeButton(
                    label = "Tasks",
                    icon = Icons.Rounded.Build,
                    topColor = Color(0xFFFF9A76),
                    bottomColor = SunsetCoral,
                    lipColor = SunsetCoralDark,
                    badge = if (uiState.canAffordNextRenovation) "!" else "${uiState.completedTaskIds.size}/${HarborCatalog.renovationTasks.size}",
                    testTag = "world_tasks_button",
                    onClick = { showTasksSheet = true }
                )
                FloatingWorldBadgeButton(
                    label = "Album",
                    icon = Icons.Rounded.AutoStories,
                    topColor = Color(0xFF42C4CE),
                    bottomColor = HarborTeal,
                    lipColor = HarborTealDark,
                    badge = if (uiState.unclaimedDiscoveriesCount > 0) "${uiState.unclaimedDiscoveriesCount}" else null,
                    testTag = "world_album_button",
                    onClick = onOpenAlbum
                )
            }

            // Right Hero: Giant Pulsing 3D "PLAY MERGE" Button!
            Box(modifier = Modifier.scale(playPulse)) {
                GlossyGameButton(
                    onClick = {
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onGoToMergeBoard()
                    },
                    topColor = Color(0xFF39E08C),
                    bottomColor = EmeraldReady,
                    lipColor = EmeraldReadyDark,
                    cornerRadius = 24.dp,
                    lipHeight = 6.dp,
                    contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
                    modifier = Modifier.testTag("world_play_merge_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.GridView,
                            contentDescription = null,
                            tint = WhitePure,
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "MERGE",
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    color = WhitePure,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 19.sp
                                )
                            )
                            Text(
                                text = if (uiState.readyOrdersCount > 0) "${uiState.readyOrdersCount} Orders Ready!" else "${uiState.orders.size} Cafe Orders",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color(0xFFFFF5B8),
                                    fontSize = 10.sp
                                )
                            )
                        }
                    }
                }
            }
        }

        // Fireworks Particle Overlay
        StarburstParticleOverlay(
            bursts = bursts,
            modifier = Modifier.fillMaxSize()
        )

        // Slide-Up Story Tasks & Mystery Clues Sheet
        AnimatedVisibility(
            visible = showTasksSheet,
            enter = fadeIn() + slideInVertically { it / 2 },
            exit = fadeOut() + slideOutVertically { it / 2 },
            modifier = Modifier.align(Alignment.BottomCenter)
        ) {
            StoryTasksOverlaySheet(
                uiState = uiState,
                unlockedClues = unlockedClues,
                onRenovate = { task ->
                    showTasksSheet = false
                    onRenovateTask(task)
                },
                onGoToMerge = {
                    showTasksSheet = false
                    onGoToMergeBoard()
                },
                onClose = { showTasksSheet = false }
            )
        }
    }
}

@Composable
private fun FloatingWorldBadgeButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    topColor: Color,
    bottomColor: Color,
    lipColor: Color,
    badge: String?,
    testTag: String,
    onClick: () -> Unit
) {
    Box {
        GlossyGameButton(
            onClick = onClick,
            topColor = topColor,
            bottomColor = bottomColor,
            lipColor = lipColor,
            cornerRadius = 18.dp,
            lipHeight = 5.dp,
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier.testTag(testTag)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(icon, contentDescription = label, tint = WhitePure, modifier = Modifier.size(22.dp))
                Spacer(Modifier.height(2.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = WhitePure,
                        fontWeight = FontWeight.ExtraBold
                    )
                )
            }
        }
        if (badge != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(DramaCrimson)
                    .border(1.5.dp, WhitePure, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = WhitePure,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                )
            }
        }
    }
}

@Composable
private fun StoryTasksOverlaySheet(
    uiState: HarborUiState,
    unlockedClues: List<String>,
    onRenovate: (RenovationTask) -> Unit,
    onGoToMerge: () -> Unit,
    onClose: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp)
            .navigationBarsPadding(),
        shape = RoundedCornerShape(26.dp),
        color = SunlitCream,
        shadowElevation = 18.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(2.5.dp, BoardFrameGold, RoundedCornerShape(26.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Bistro Story & Clues",
                        style = MaterialTheme.typography.headlineSmall.copy(color = EspressoWood)
                    )
                    Text(
                        text = "${uiState.completedTaskIds.size} of ${HarborCatalog.renovationTasks.size} Chapters Restored",
                        style = MaterialTheme.typography.labelMedium.copy(color = HarborTeal)
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_tasks_sheet")) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close", tint = EspressoWood)
                }
            }

            LinearProgressIndicator(
                progress = { uiState.restorationProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = EmeraldReady,
                trackColor = HarborTealSoft
            )

            Spacer(Modifier.height(10.dp))

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(HarborCatalog.renovationTasks, key = { it.id }) { task ->
                    val isDone = task.id in uiState.completedTaskIds
                    val isNext = uiState.nextRenovationTask?.id == task.id
                    val canAfford = uiState.profile.coins >= task.coinCost

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(if (isDone) Color(0xFFECFDF5) else WhitePure)
                            .border(
                                width = if (isNext) 2.dp else 1.dp,
                                color = if (isNext) EmeraldReady else BoardFrameGold.copy(alpha = 0.45f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(if (isDone) EmeraldReady else if (isNext) HarborTeal else WarmLinen),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isDone) Icons.Rounded.CheckCircle else if (isNext) Icons.Rounded.Build else Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = if (isDone || isNext) WhitePure else InkSecondary,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Ch.${task.chapter} • ${task.title}",
                                style = MaterialTheme.typography.titleSmall.copy(color = EspressoWood)
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = CoinGoldDark, modifier = Modifier.size(12.dp))
                                Spacer(Modifier.width(3.dp))
                                Text(
                                    text = "+${task.rewardGems} 💎  +${task.rewardEnergy} ⚡",
                                    style = MaterialTheme.typography.labelSmall.copy(color = HarborTeal)
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        when {
                            isDone -> Text("Done", style = MaterialTheme.typography.labelLarge.copy(color = EmeraldReady))
                            isNext && canAfford -> GlossyGameButton(
                                onClick = { onRenovate(task) },
                                topColor = Color(0xFF39E08C),
                                bottomColor = EmeraldReady,
                                lipColor = EmeraldReadyDark,
                                cornerRadius = 12.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("renovate_btn_${task.id}")
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CoinGold, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("${task.coinCost}", style = MaterialTheme.typography.labelLarge.copy(color = WhitePure))
                                }
                            }
                            isNext -> GlossyGameButton(
                                onClick = onGoToMerge,
                                topColor = Color(0xFFFF906E),
                                bottomColor = SunsetCoral,
                                lipColor = SunsetCoralDark,
                                cornerRadius = 12.dp,
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text("${task.coinCost} 🪙", style = MaterialTheme.typography.labelLarge.copy(color = WhitePure))
                            }
                            else -> Text("${task.coinCost} 🪙", style = MaterialTheme.typography.labelMedium.copy(color = InkSecondary))
                        }
                    }
                }

                if (unlockedClues.isNotEmpty()) {
                    item {
                        Spacer(Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = DramaCrimson, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = stringResource(R.string.mystery_clues_title),
                                style = MaterialTheme.typography.titleMedium.copy(color = EspressoWood)
                            )
                        }
                    }
                    items(unlockedClues) { clue ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(CoinGoldSoft)
                                .padding(10.dp)
                        ) {
                            Text(clue, style = MaterialTheme.typography.bodyMedium.copy(color = InkPrimary))
                        }
                    }
                }
            }
        }
    }
}
