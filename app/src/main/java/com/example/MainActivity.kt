package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.EnergyShopDialog
import com.example.ui.components.GlossyGameButton
import com.example.ui.components.StoryCutsceneDialog
import com.example.ui.components.TopCurrencyHud
import com.example.ui.screens.AlbumScreen
import com.example.ui.screens.HarborCafeScreen
import com.example.ui.screens.MergeBoardScreen
import com.example.ui.theme.HarborSecretsTheme
import com.example.ui.theme.HarborTeal
import com.example.ui.theme.HarborTealDark
import com.example.ui.theme.WhitePure
import com.example.viewmodel.HarborTab
import com.example.viewmodel.HarborUiState
import com.example.viewmodel.HarborViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            HarborSecretsTheme {
                val viewModel: HarborViewModel = viewModel()
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()
                HarborSecretsApp(
                    uiState = uiState,
                    viewModel = viewModel
                )
            }
        }
    }
}

@Composable
private fun HarborSecretsApp(
    uiState: HarborUiState,
    viewModel: HarborViewModel
) {
    if (uiState.activeTab != HarborTab.CAFE) {
        BackHandler {
            viewModel.selectTab(HarborTab.CAFE)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = uiState.activeTab,
            modifier = Modifier.fillMaxSize(),
            label = "harbor_screen_crossfade"
        ) { tab ->
            when (tab) {
                HarborTab.CAFE -> HarborCafeScreen(
                    uiState = uiState,
                    onRenovateTask = viewModel::startRenovationTask,
                    onGoToMergeBoard = { viewModel.selectTab(HarborTab.MERGE) },
                    onOpenAlbum = { viewModel.selectTab(HarborTab.ALBUM) }
                )
                HarborTab.MERGE -> MergeBoardScreen(
                    uiState = uiState,
                    onCellTap = viewModel::onCellTap,
                    onDragMoveOrMerge = viewModel::performDragOrMerge,
                    onServeOrder = viewModel::serveOrder,
                    onSellSelected = viewModel::sellSelectedItem,
                    onPopBubble = viewModel::popBubble,
                    onGoToCafeWorld = { viewModel.selectTab(HarborTab.CAFE) },
                    onGoToAlbum = { viewModel.selectTab(HarborTab.ALBUM) }
                )
                HarborTab.ALBUM -> Box(modifier = Modifier.fillMaxSize()) {
                    AlbumScreen(
                        uiState = uiState,
                        onClaimDiscoveryGem = viewModel::claimDiscoveryGem,
                        modifier = Modifier.fillMaxSize()
                    )
                    GlossyGameButton(
                        onClick = { viewModel.selectTab(HarborTab.MERGE) },
                        topColor = Color(0xFF42C4CE),
                        bottomColor = HarborTeal,
                        lipColor = HarborTealDark,
                        cornerRadius = 18.dp,
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 10.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = 14.dp)
                            .testTag("nav_tab_merge")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Merge", tint = WhitePure, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back to Merge Board", style = MaterialTheme.typography.titleMedium.copy(color = WhitePure))
                        }
                    }
                }
            }
        }

        // Persistent Floating Game Top Currency HUD over every screen
        TopCurrencyHud(
            level = uiState.profile.level,
            energy = uiState.profile.energy,
            nextEnergySeconds = uiState.nextEnergySeconds,
            coins = uiState.profile.coins,
            gems = uiState.profile.gems,
            soundEnabled = uiState.profile.soundEnabled,
            hasDailyBonus = uiState.canClaimDailyBonus,
            onOpenEnergyDialog = viewModel::openEnergyDialog,
            onToggleSound = viewModel::toggleSound,
            modifier = Modifier.align(Alignment.TopCenter)
        )
    }

    // Visual-Novel Story Cutscene Overlay
    uiState.activeCutscene?.let { cutscene ->
        StoryCutsceneDialog(
            cutscene = cutscene,
            onPickChoice = viewModel::pickDialogueChoice,
            onAdvance = viewModel::advanceCutscene
        )
    }

    // Energy Supply Chest Modal
    if (uiState.showEnergyDialog) {
        EnergyShopDialog(
            canClaimDaily = uiState.canClaimDailyBonus,
            currentGems = uiState.profile.gems,
            onClaimDaily = viewModel::claimDailySupplyChest,
            onFreeEspressoBoost = { viewModel.claimQuickEnergyRefill(useGems = false) },
            onGemFullRefill = { viewModel.claimQuickEnergyRefill(useGems = true) },
            onDismiss = viewModel::dismissEnergyDialog
        )
    }
}
