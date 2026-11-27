package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.model.BoardCell
import com.example.model.CustomerOrder
import com.example.model.HarborCatalog
import com.example.ui.components.BurstEffect
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.MergeItemArtwork
import com.example.ui.components.StarburstParticleOverlay
import com.example.ui.theme.BoardFrameGold
import com.example.ui.theme.BoardTileCobweb
import com.example.ui.theme.BoardTileDark
import com.example.ui.theme.BoardTileLight
import com.example.ui.theme.BoardTileMergeGlow
import com.example.ui.theme.BoardTileSelected
import com.example.ui.theme.CoinGold
import com.example.ui.theme.CoinGoldDark
import com.example.ui.theme.CoinGoldSoft
import com.example.ui.theme.DramaCrimson
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.EmeraldReadyDark
import com.example.ui.theme.EspressoWood
import com.example.ui.theme.EspressoWoodLight
import com.example.ui.theme.GemAmethyst
import com.example.ui.theme.GemAmethystDark
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.HarborTealDark
import com.example.ui.theme.HarborTealSoft
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SunsetCoral
import com.example.ui.theme.SunsetCoralDark
import com.example.ui.theme.SunsetCoralSoft
import com.example.ui.theme.WarmLinen
import com.example.ui.theme.WhitePure
import com.example.viewmodel.HarborUiState
import com.example.viewmodel.canServeOrder
import kotlin.math.roundToInt

@Composable
fun MergeBoardScreen(
    uiState: HarborUiState,
    onCellTap: (Int) -> Unit,
    onDragMoveOrMerge: (Int, Int) -> Unit,
    onServeOrder: (String) -> Unit,
    onSellSelected: () -> Unit,
    onPopBubble: (Int, Boolean) -> Unit,
    onGoToCafeWorld: () -> Unit,
    onGoToAlbum: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    var bursts by remember { mutableStateOf<List<BurstEffect>>(emptyList()) }
    var burstSeq by remember { mutableLongStateOf(0L) }

    // Trigger starburst fireworks whenever a popup spawns on a cell
    LaunchedEffect(uiState.popups.lastOrNull()?.id) {
        val latest = uiState.popups.lastOrNull() ?: return@LaunchedEffect
        val cols = HarborCatalog.BOARD_COLS
        val rows = HarborCatalog.BOARD_ROWS
        val normX = ((latest.cellIndex % cols) + 0.5f) / cols
        val normY = ((latest.cellIndex / cols) + 0.5f) / rows
        val color = when {
            latest.isDiscovery -> GemAmethyst
            latest.isGold -> CoinGold
            else -> Color(0xFF4ADE80)
        }
        bursts = (bursts + BurstEffect(++burstSeq, normX, normY, color, System.currentTimeMillis())).takeLast(6)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A4E57), Color(0xFF136B75), Color(0xFF3E2419))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 56.dp, start = 10.dp, end = 10.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Illustrated Customer Orders Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (uiState.profile.serveStreak >= 2) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(SunsetCoralSoft)
                            .border(1.5.dp, SunsetCoral, RoundedCornerShape(12.dp))
                            .padding(horizontal = 9.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.LocalFireDepartment, contentDescription = null, tint = SunsetCoral, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(3.dp))
                        Text(
                            text = if (uiState.profile.serveStreak >= 3) "FEVER 1.5x COINS!" else "Streak ${uiState.profile.serveStreak}/3",
                            style = MaterialTheme.typography.labelSmall.copy(color = SunsetCoral, fontWeight = FontWeight.ExtraBold)
                        )
                    }
                } else {
                    Text(
                        text = "Cafe Orders",
                        style = MaterialTheme.typography.titleMedium.copy(color = Color(0xFFFFF2CC))
                    )
                }

                if (uiState.canAffordNextRenovation) {
                    GlossyGameButton(
                        onClick = onGoToCafeWorld,
                        topColor = Color(0xFFFFE57F),
                        bottomColor = CoinGold,
                        lipColor = CoinGoldDark,
                        cornerRadius = 12.dp,
                        lipHeight = 3.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("nudge_renovate_chip")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = EspressoWood, modifier = Modifier.size(13.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Renovate Bistro!", style = MaterialTheme.typography.labelSmall.copy(color = EspressoWood, fontWeight = FontWeight.ExtraBold))
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 2.dp)
            ) {
                items(uiState.orders, key = { it.orderId }) { order ->
                    CustomerOrderCard(
                        order = order,
                        board = uiState.board,
                        isFever = uiState.profile.serveStreak >= 3,
                        onServe = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onServeOrder(order.orderId)
                        }
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // 3D Beveled Wooden Merge Table + Live Starburst Fireworks
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = 520.dp),
                contentAlignment = Alignment.Center
            ) {
                MergeGridBoard(
                    uiState = uiState,
                    bursts = bursts,
                    onCellTap = { idx ->
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onCellTap(idx)
                    },
                    onDragMoveOrMerge = { from, to ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onDragMoveOrMerge(from, to)
                    }
                )

                androidx.compose.animation.AnimatedVisibility(
                    visible = uiState.statusBanner != null,
                    enter = fadeIn() + slideInVertically { -it / 2 },
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 8.dp)
                        .zIndex(25f)
                ) {
                    uiState.statusBanner?.let { banner ->
                        Box(
                            modifier = Modifier
                                .shadow(8.dp, RoundedCornerShape(16.dp))
                                .clip(RoundedCornerShape(16.dp))
                                .background(EspressoWood.copy(alpha = 0.95f))
                                .border(1.8.dp, CoinGold, RoundedCornerShape(16.dp))
                                .padding(horizontal = 14.dp, vertical = 7.dp)
                        ) {
                            Text(text = banner, style = MaterialTheme.typography.labelLarge.copy(color = WhitePure))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Bottom Glossy Bar: Bistro Back Button + Selected Item Inspector + Album Button
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Back to Bistro World Button
                Box {
                    GlossyGameButton(
                        onClick = onGoToCafeWorld,
                        topColor = Color(0xFFFF9A76),
                        bottomColor = SunsetCoral,
                        lipColor = SunsetCoralDark,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("nav_tab_cafe")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.Storefront, contentDescription = "Bistro", tint = WhitePure, modifier = Modifier.size(20.dp))
                            Text("Bistro", style = MaterialTheme.typography.labelSmall.copy(color = WhitePure, fontSize = 10.sp))
                        }
                    }
                    if (uiState.canAffordNextRenovation) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-3).dp)
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(EmeraldReady)
                                .border(1.5.dp, WhitePure, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("!", style = MaterialTheme.typography.labelSmall.copy(color = WhitePure, fontSize = 9.sp))
                        }
                    }
                }

                // Selected Item Inspector
                SelectedItemInspectorBar(
                    selectedCell = uiState.selectedCellIndex?.let { uiState.board.getOrNull(it) },
                    hasMergedOnce = uiState.hasMergedOnce,
                    onSell = {
                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onSellSelected()
                    },
                    onPopBubble = { idx, useGems ->
                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                        onPopBubble(idx, useGems)
                    },
                    modifier = Modifier.weight(1f)
                )

                // Album Button
                Box {
                    GlossyGameButton(
                        onClick = onGoToAlbum,
                        topColor = Color(0xFF42C4CE),
                        bottomColor = HarborTeal,
                        lipColor = HarborTealDark,
                        cornerRadius = 16.dp,
                        lipHeight = 4.dp,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                        modifier = Modifier.testTag("nav_tab_album")
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(Icons.Rounded.AutoStories, contentDescription = "Album", tint = WhitePure, modifier = Modifier.size(20.dp))
                            Text("Album", style = MaterialTheme.typography.labelSmall.copy(color = WhitePure, fontSize = 10.sp))
                        }
                    }
                    if (uiState.unclaimedDiscoveriesCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 3.dp, y = (-3).dp)
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(DramaCrimson)
                                .border(1.5.dp, WhitePure, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("${uiState.unclaimedDiscoveriesCount}", style = MaterialTheme.typography.labelSmall.copy(color = WhitePure, fontSize = 9.sp))
                        }
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun CustomerOrderCard(
    order: CustomerOrder,
    board: List<BoardCell>,
    isFever: Boolean,
    onServe: () -> Unit
) {
    val isReady = remember(order, board) { canServeOrder(order, board) }
    val availableCounts = remember(board) {
        board.filter { it.canDrag && it.itemId != null }
            .groupingBy { it.itemId!! }
            .eachCount()
            .toMutableMap()
    }
    val coinDisplay = if (isFever) (order.coinReward * 1.5f).toInt() else order.coinReward
    val portraitRes = if (order.avatarIndex % 2 == 0) {
        R.drawable.img_maya_portrait_1795691855041
    } else {
        R.drawable.img_marco_portrait_1795691854603
    }

    Column(
        modifier = Modifier
            .width(166.dp)
            .shadow(if (isReady) 8.dp else 4.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.verticalGradient(
                    if (isReady) listOf(Color(0xFFF0FFF6), Color(0xFFD8FCE7))
                    else listOf(Color(0xFFFFFCF7), Color(0xFFF5E6D3))
                )
            )
            .border(
                width = if (isReady) 2.2.dp else 1.5.dp,
                color = if (isReady) EmeraldReady else BoardFrameGold,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(enabled = isReady, onClick = onServe)
            .testTag("order_card_${order.orderId}")
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Image(
                painter = painterResource(id = portraitRes),
                contentDescription = order.customerName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .border(1.8.dp, CoinGold, CircleShape)
            )
            Spacer(Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = order.customerName,
                    style = MaterialTheme.typography.titleSmall.copy(color = EspressoWood),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = CoinGoldDark, modifier = Modifier.size(13.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(
                        text = "+$coinDisplay",
                        style = MaterialTheme.typography.labelSmall.copy(color = EspressoWood, fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }

        Spacer(Modifier.height(6.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val remainingTemp = availableCounts.toMutableMap()
            order.requiredItemIds.forEach { reqId ->
                val count = remainingTemp[reqId] ?: 0
                val hasItem = count > 0
                if (hasItem) remainingTemp[reqId] = count - 1

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(if (hasItem) HarborTealSoft else WarmLinen)
                        .border(1.2.dp, if (hasItem) EmeraldReady else BoardFrameGold.copy(alpha = 0.5f), RoundedCornerShape(11.dp))
                ) {
                    MergeItemArtwork(itemId = reqId, modifier = Modifier.fillMaxSize(), iconPadding = 3.dp)
                    if (hasItem) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = "Ready",
                            tint = EmeraldReady,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(14.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            if (isReady) {
                GlossyGameButton(
                    onClick = onServe,
                    topColor = Color(0xFF39E08C),
                    bottomColor = EmeraldReady,
                    lipColor = EmeraldReadyDark,
                    cornerRadius = 10.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                    modifier = Modifier.testTag("serve_btn_${order.orderId}")
                ) {
                    Text(
                        text = stringResource(R.string.serve_order),
                        style = MaterialTheme.typography.labelSmall.copy(color = WhitePure, fontWeight = FontWeight.ExtraBold)
                    )
                }
            }
        }
    }
}

@Composable
private fun MergeGridBoard(
    uiState: HarborUiState,
    bursts: List<BurstEffect>,
    onCellTap: (Int) -> Unit,
    onDragMoveOrMerge: (Int, Int) -> Unit
) {
    val latestBoard by rememberUpdatedState(uiState.board)
    val latestOnTap by rememberUpdatedState(onCellTap)
    val latestOnDrag by rememberUpdatedState(onDragMoveOrMerge)

    var draggingFromIndex by remember { mutableIntStateOf(-1) }
    var hoverTargetIndex by remember { mutableIntStateOf(-1) }
    var dragFingerOffset by remember { mutableStateOf(Offset.Zero) }

    // Find ONE alive mergeable hint pair so the board gently wiggles to invite merging!
    val hintPair: Set<Int> = remember(uiState.board) {
        val unlocked = uiState.board.filter { it.canDrag && it.itemId != null }
        for (a in unlocked) {
            val def = HarborCatalog.itemById[a.itemId] ?: continue
            if (def.nextTierId == null) continue
            val match = uiState.board.firstOrNull { b ->
                b.index != a.index && b.itemId == a.itemId && !b.isBubble
            }
            if (match != null) return@remember setOf(a.index, match.index)
        }
        emptySet()
    }

    val pulseTransition = rememberInfiniteTransition(label = "board_life")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulse_alpha"
    )
    val hintBounce by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
        label = "hint_bounce"
    )

    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .shadow(14.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFF7D4B34), EspressoWood)))
            .border(3.dp, BoardFrameGold, RoundedCornerShape(24.dp))
            .padding(7.dp),
        contentAlignment = Alignment.Center
    ) {
        val cols = HarborCatalog.BOARD_COLS
        val rows = HarborCatalog.BOARD_ROWS
        val cellSizeDp = minOf(maxWidth / cols, maxHeight / rows)
        val boardWidthDp = cellSizeDp * cols
        val boardHeightDp = cellSizeDp * rows
        val cellSizePx = with(density) { cellSizeDp.toPx() }

        val draggedItemId = if (draggingFromIndex in latestBoard.indices) latestBoard[draggingFromIndex].itemId else null
        val selectedItemId = uiState.selectedCellIndex?.let { latestBoard.getOrNull(it)?.itemId }
        val activeHighlightItemId = draggedItemId ?: selectedItemId
        val activeHighlightDef = activeHighlightItemId?.let { HarborCatalog.itemById[it] }

        Box(
            modifier = Modifier
                .size(width = boardWidthDp, height = boardHeightDp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF3A2117))
                .testTag("merge_grid_board")
                .pointerInput(cellSizePx) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startPos = down.position
                        val startCol = (startPos.x / cellSizePx).toInt().coerceIn(0, cols - 1)
                        val startRow = (startPos.y / cellSizePx).toInt().coerceIn(0, rows - 1)
                        val startIdx = startRow * cols + startCol

                        var isDragging = false
                        var currentPos = startPos
                        val touchSlop = 14f

                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) break
                            if (change.positionChanged()) {
                                currentPos = change.position
                                val dist = (currentPos - startPos).getDistance()
                                if (!isDragging && dist > touchSlop) {
                                    val startCell = latestBoard.getOrNull(startIdx)
                                    if (startCell != null && startCell.canDrag) {
                                        isDragging = true
                                        draggingFromIndex = startIdx
                                    }
                                }
                                if (isDragging) {
                                    dragFingerOffset = currentPos
                                    val c = (currentPos.x / cellSizePx).toInt().coerceIn(0, cols - 1)
                                    val r = (currentPos.y / cellSizePx).toInt().coerceIn(0, rows - 1)
                                    hoverTargetIndex = r * cols + c
                                    change.consume()
                                }
                            }
                        }

                        if (isDragging && draggingFromIndex != -1) {
                            val from = draggingFromIndex
                            val to = hoverTargetIndex
                            draggingFromIndex = -1
                            hoverTargetIndex = -1
                            if (to in latestBoard.indices && to != from) {
                                latestOnDrag(from, to)
                            } else {
                                latestOnTap(from)
                            }
                        } else {
                            draggingFromIndex = -1
                            hoverTargetIndex = -1
                            latestOnTap(startIdx)
                        }
                    }
                }
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                for (r in 0 until rows) {
                    Row(modifier = Modifier.weight(1f)) {
                        for (c in 0 until cols) {
                            val idx = r * cols + c
                            val cell = uiState.board.getOrNull(idx) ?: BoardCell(idx)
                            val isLightChecker = (r + c) % 2 == 0
                            val isSelected = uiState.selectedCellIndex == idx
                            val isSourceDragging = draggingFromIndex == idx
                            val isHoverTarget = draggingFromIndex != -1 && hoverTargetIndex == idx
                            val isHinted = draggingFromIndex == -1 && idx in hintPair

                            val isMergePartner = activeHighlightItemId != null &&
                                activeHighlightDef?.nextTierId != null &&
                                cell.itemId == activeHighlightItemId &&
                                !cell.isBubble &&
                                idx != (if (draggingFromIndex != -1) draggingFromIndex else uiState.selectedCellIndex)

                            val justMergedOrSpawned = uiState.lastMergedCellIndex == idx || uiState.lastSpawnedCellIndex == idx
                            val popScale by animateFloatAsState(
                                targetValue = if (justMergedOrSpawned) 1.12f else 1f,
                                animationSpec = spring(dampingRatio = 0.38f, stiffness = 520f),
                                label = "tile_pop_$idx"
                            )
                            val effectiveScale = if (isHinted) hintBounce else popScale

                            val tileBrush = when {
                                cell.isCobwebbed -> Brush.verticalGradient(listOf(BoardTileCobweb, Color(0xFFBDB3A4)))
                                isSelected -> Brush.verticalGradient(listOf(Color(0xFFFFF0B8), BoardTileSelected))
                                isLightChecker -> Brush.verticalGradient(listOf(Color(0xFFFFF9EF), BoardTileLight))
                                else -> Brush.verticalGradient(listOf(Color(0xFFF3E6D0), BoardTileDark))
                            }

                            Box(
                                modifier = Modifier
                                    .size(cellSizeDp)
                                    .padding(1.8.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tileBrush)
                                    .then(
                                        when {
                                            isHoverTarget && isMergePartner -> Modifier.border(2.8.dp, BoardTileMergeGlow, RoundedCornerShape(10.dp))
                                            isMergePartner -> Modifier.border(2.2.dp, BoardTileMergeGlow.copy(alpha = pulseAlpha), RoundedCornerShape(10.dp))
                                            isSelected -> Modifier.border(2.2.dp, CoinGoldDark, RoundedCornerShape(10.dp))
                                            isHoverTarget -> Modifier.border(2.dp, HarborTeal, RoundedCornerShape(10.dp))
                                            else -> Modifier.border(0.8.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                        }
                                    )
                                    .testTag("board_cell_$idx"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (cell.itemId != null && !isSourceDragging) {
                                    MergeItemArtwork(
                                        itemId = cell.itemId,
                                        isCobwebbed = cell.isCobwebbed,
                                        isBubble = cell.isBubble,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .scale(effectiveScale)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 60fps Starburst Particle Fireworks Overlay right on the board!
            StarburstParticleOverlay(
                bursts = bursts,
                modifier = Modifier
                    .fillMaxSize()
                    .zIndex(14f)
            )

            // Floating Juice Popups over cells
            uiState.popups.forEach { popup ->
                val r = popup.cellIndex / cols
                val c = popup.cellIndex % cols
                val xPx = (c * cellSizePx).roundToInt().coerceIn(8, (boardWidthDp.value * density.density - 120f).roundToInt().coerceAtLeast(8))
                val yPx = ((r * cellSizePx) - cellSizePx * 0.35f).roundToInt().coerceAtLeast(4)
                Box(
                    modifier = Modifier
                        .offset { IntOffset(xPx, yPx) }
                        .zIndex(18f)
                        .shadow(5.dp, RoundedCornerShape(10.dp))
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                popup.isDiscovery -> GemAmethyst
                                popup.isGold -> CoinGold
                                else -> EmeraldReady
                            }
                        )
                        .border(1.dp, WhitePure, RoundedCornerShape(10.dp))
                        .padding(horizontal = 7.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = popup.text,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (popup.isGold) EspressoWood else WhitePure,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            // Floating Lifted Dragged Item following finger smoothly
            if (draggingFromIndex != -1 && draggedItemId != null) {
                Box(
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (dragFingerOffset.x - cellSizePx * 0.5f).roundToInt(),
                                (dragFingerOffset.y - cellSizePx * 0.65f).roundToInt()
                            )
                        }
                        .size(cellSizeDp)
                        .scale(1.26f)
                        .zIndex(30f)
                ) {
                    MergeItemArtwork(itemId = draggedItemId, modifier = Modifier.fillMaxSize())
                }
            }
        }
    }
}

@Composable
private fun SelectedItemInspectorBar(
    selectedCell: BoardCell?,
    hasMergedOnce: Boolean,
    onSell: () -> Unit,
    onPopBubble: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val def = selectedCell?.itemId?.let { HarborCatalog.itemById[it] }

    Row(
        modifier = modifier
            .shadow(6.dp, RoundedCornerShape(18.dp))
            .clip(RoundedCornerShape(18.dp))
            .background(Brush.verticalGradient(listOf(Color(0xFFFFFCF7), Color(0xFFF3E4CE))))
            .border(1.8.dp, BoardFrameGold, RoundedCornerShape(18.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selectedCell != null && def != null) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(WarmLinen)
            ) {
                MergeItemArtwork(
                    itemId = def.id,
                    isCobwebbed = selectedCell.isCobwebbed,
                    isBubble = selectedCell.isBubble,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (def.isGenerator) def.name else "${def.name} • Lv.${def.tier}",
                    style = MaterialTheme.typography.titleSmall.copy(color = EspressoWood),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val hint = when {
                    selectedCell.isCobwebbed -> "Merge identical item onto this cobweb!"
                    selectedCell.isBubble -> "Bonus Bubble! Pop for coins or unlock!"
                    def.isGenerator -> "Tap to craft ingredients (1 ⚡)"
                    def.nextTierId != null -> "Drag 2 → ${HarborCatalog.itemById[def.nextTierId]?.shortLabel}"
                    else -> "Max tier masterpiece!"
                }
                Text(
                    text = hint,
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary, fontSize = 11.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (selectedCell.isBubble) {
                Spacer(Modifier.width(4.dp))
                GlossyGameButton(
                    onClick = { onPopBubble(selectedCell.index, false) },
                    topColor = Color(0xFFFFE57F),
                    bottomColor = CoinGold,
                    lipColor = CoinGoldDark,
                    cornerRadius = 10.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(horizontal = 7.dp, vertical = 5.dp),
                    modifier = Modifier.testTag("bubble_coins_btn")
                ) {
                    Text("+🪙", style = MaterialTheme.typography.labelSmall.copy(color = EspressoWood))
                }
                Spacer(Modifier.width(4.dp))
                GlossyGameButton(
                    onClick = { onPopBubble(selectedCell.index, true) },
                    topColor = Color(0xFFC582FF),
                    bottomColor = GemAmethyst,
                    lipColor = GemAmethystDark,
                    cornerRadius = 10.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 5.dp),
                    modifier = Modifier.testTag("bubble_gems_btn")
                ) {
                    Text("${selectedCell.bubbleGemCost}💎", style = MaterialTheme.typography.labelSmall.copy(color = WhitePure))
                }
            } else if (selectedCell.canDrag && !def.isGenerator) {
                Spacer(Modifier.width(6.dp))
                GlossyGameButton(
                    onClick = onSell,
                    topColor = Color(0xFFFFE57F),
                    bottomColor = CoinGold,
                    lipColor = CoinGoldDark,
                    cornerRadius = 10.dp,
                    lipHeight = 3.dp,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("sell_item_button")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Sell, contentDescription = null, tint = EspressoWood, modifier = Modifier.size(13.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("+${def.sellCoins}", style = MaterialTheme.typography.labelSmall.copy(color = EspressoWood, fontWeight = FontWeight.ExtraBold))
                    }
                }
            }
        } else {
            Image(
                painter = painterResource(id = R.drawable.img_maya_portrait_1795691855041),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .border(1.5.dp, CoinGold, CircleShape)
            )
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (!hasMergedOnce) "Drag bouncing items together!" else "Tap ⚡ stations to craft!",
                    style = MaterialTheme.typography.titleSmall.copy(color = EspressoWood),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Merge treats to complete orders & restore the bistro.",
                    style = MaterialTheme.typography.bodyMedium.copy(color = InkSecondary, fontSize = 11.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
