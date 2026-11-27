package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.SoundEffectsEngine
import com.example.data.GameRepository
import com.example.data.HarborDatabase
import com.example.data.PlayerProfileEntity
import com.example.model.BoardCell
import com.example.model.CustomerOrder
import com.example.model.DialogueChoice
import com.example.model.HarborCatalog
import com.example.model.JuicePopup
import com.example.model.RenovationTask
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.random.Random

enum class HarborTab { CAFE, MERGE, ALBUM }

data class ActiveCutsceneState(
    val task: RenovationTask,
    val beatIndex: Int = 0,
    val chosenReaction: DialogueChoice? = null
)

data class HarborUiState(
    val isReady: Boolean = false,
    val activeTab: HarborTab = HarborTab.CAFE,
    val profile: PlayerProfileEntity = PlayerProfileEntity(),
    val nextEnergySeconds: Int = HarborCatalog.ENERGY_REGEN_SECONDS,
    val board: List<BoardCell> = List(HarborCatalog.BOARD_SIZE) { BoardCell(it) },
    val orders: List<CustomerOrder> = emptyList(),
    val discoveries: Map<String, Boolean> = emptyMap(),
    val completedTaskIds: Set<String> = emptySet(),
    val selectedCellIndex: Int? = null,
    val lastMergedCellIndex: Int? = null,
    val lastSpawnedCellIndex: Int? = null,
    val popups: List<JuicePopup> = emptyList(),
    val showEnergyDialog: Boolean = false,
    val activeCutscene: ActiveCutsceneState? = null,
    val statusBanner: String? = null,
    val hasMergedOnce: Boolean = false
) {
    val unclaimedDiscoveriesCount: Int
        get() = discoveries.count { !it.value }

    val nextRenovationTask: RenovationTask?
        get() = HarborCatalog.renovationTasks.firstOrNull { it.id !in completedTaskIds }

    val restorationProgress: Float
        get() = if (HarborCatalog.renovationTasks.isEmpty()) 0f
        else completedTaskIds.size.toFloat() / HarborCatalog.renovationTasks.size.toFloat()

    val canAffordNextRenovation: Boolean
        get() = nextRenovationTask?.let { profile.coins >= it.coinCost } == true

    val readyOrdersCount: Int
        get() = orders.count { canServeOrder(it, board) }

    val xpNeededForNextLevel: Int
        get() = profile.level * 60

    val canClaimDailyBonus: Boolean
        get() {
            val todayEpochDay = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
            return profile.lastDailyBonusEpochDay < todayEpochDay
        }
}

fun canServeOrder(order: CustomerOrder, board: List<BoardCell>): Boolean {
    val availableCounts = mutableMapOf<String, Int>()
    board.forEach { cell ->
        if (cell.canDrag && cell.itemId != null) {
            availableCounts[cell.itemId] = (availableCounts[cell.itemId] ?: 0) + 1
        }
    }
    val requiredCounts = order.requiredItemIds.groupingBy { it }.eachCount()
    return requiredCounts.all { (itemId, qty) -> (availableCounts[itemId] ?: 0) >= qty }
}

private data class LocalTransientState(
    val activeTab: HarborTab = HarborTab.CAFE,
    val selectedCellIndex: Int? = null,
    val lastMergedCellIndex: Int? = null,
    val lastSpawnedCellIndex: Int? = null,
    val popups: List<JuicePopup> = emptyList(),
    val showEnergyDialog: Boolean = false,
    val activeCutscene: ActiveCutsceneState? = null,
    val statusBanner: String? = null,
    val nextEnergySeconds: Int = HarborCatalog.ENERGY_REGEN_SECONDS,
    val isReady: Boolean = false,
    val hasMergedOnce: Boolean = false
)

class HarborViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GameRepository(HarborDatabase.getInstance(application).gameDao())
    private val soundEngine = SoundEffectsEngine()
    private val transientState = MutableStateFlow(LocalTransientState())
    private var popupSeq = 0L

    private val dataStateFlow = combine(
        repository.profileFlow,
        repository.boardFlow,
        repository.ordersFlow,
        repository.discoveriesFlow,
        repository.completedTaskIdsFlow
    ) { profile, board, orders, discoveries, completedTasks ->
        soundEngine.enabled = profile.soundEnabled
        PersistedSnapshot(profile, board, orders, discoveries, completedTasks)
    }

    val uiState: StateFlow<HarborUiState> = combine(
        dataStateFlow,
        transientState
    ) { persisted, local ->
        HarborUiState(
            isReady = local.isReady,
            activeTab = local.activeTab,
            profile = persisted.profile,
            nextEnergySeconds = local.nextEnergySeconds,
            board = persisted.board,
            orders = persisted.orders,
            discoveries = persisted.discoveries,
            completedTaskIds = persisted.completedTasks,
            selectedCellIndex = local.selectedCellIndex,
            lastMergedCellIndex = local.lastMergedCellIndex,
            lastSpawnedCellIndex = local.lastSpawnedCellIndex,
            popups = local.popups,
            showEnergyDialog = local.showEnergyDialog,
            activeCutscene = local.activeCutscene,
            statusBanner = local.statusBanner,
            hasMergedOnce = local.hasMergedOnce
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HarborUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
            transientState.update { it.copy(isReady = true) }
        }
        startEnergyTicker()
    }

    private fun startEnergyTicker() {
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                val state = uiState.value
                if (!state.isReady) continue
                val profile = state.profile
                if (profile.energy >= HarborCatalog.MAX_ENERGY) {
                    transientState.update { it.copy(nextEnergySeconds = HarborCatalog.ENERGY_REGEN_SECONDS) }
                } else {
                    val now = System.currentTimeMillis()
                    val elapsedSec = ((now - profile.lastEnergyUpdateMs) / 1000L).coerceAtLeast(0L)
                    if (elapsedSec >= HarborCatalog.ENERGY_REGEN_SECONDS) {
                        val gained = (elapsedSec / HarborCatalog.ENERGY_REGEN_SECONDS).toInt()
                        val newEnergy = (profile.energy + gained).coerceAtMost(HarborCatalog.MAX_ENERGY)
                        val remainingMs = (elapsedSec % HarborCatalog.ENERGY_REGEN_SECONDS) * 1000L
                        repository.saveProfile(
                            profile.copy(
                                energy = newEnergy,
                                lastEnergyUpdateMs = now - remainingMs
                            )
                        )
                        transientState.update {
                            it.copy(
                                nextEnergySeconds = HarborCatalog.ENERGY_REGEN_SECONDS -
                                    (elapsedSec % HarborCatalog.ENERGY_REGEN_SECONDS).toInt()
                            )
                        }
                    } else {
                        val left = (HarborCatalog.ENERGY_REGEN_SECONDS - elapsedSec).toInt()
                            .coerceIn(1, HarborCatalog.ENERGY_REGEN_SECONDS)
                        transientState.update { it.copy(nextEnergySeconds = left) }
                    }
                }
            }
        }
    }

    fun selectTab(tab: HarborTab) {
        transientState.update { it.copy(activeTab = tab, selectedCellIndex = null) }
    }

    fun toggleSound() {
        viewModelScope.launch {
            val profile = uiState.value.profile
            val updated = profile.copy(soundEnabled = !profile.soundEnabled)
            soundEngine.enabled = updated.soundEnabled
            repository.saveProfile(updated)
        }
    }

    fun openEnergyDialog() {
        transientState.update { it.copy(showEnergyDialog = true) }
    }

    fun dismissEnergyDialog() {
        transientState.update { it.copy(showEnergyDialog = false) }
    }

    fun onCellTap(index: Int) {
        val state = uiState.value
        val board = state.board
        if (index !in board.indices) return
        val tappedCell = board[index]
        val tappedDef = tappedCell.itemId?.let { HarborCatalog.itemById[it] }

        // Direct tap on a generator spawns immediately!
        if (tappedDef != null && tappedDef.isGenerator && !tappedCell.isCobwebbed && !tappedCell.isBubble) {
            transientState.update { it.copy(selectedCellIndex = index) }
            spawnFromGenerator(index, tappedDef.spawnsItemId, tappedDef.rareSpawnItemId)
            return
        }

        // Check tap-to-merge convenience if another matching unlocked tile was already selected
        val prevSelected = state.selectedCellIndex
        if (prevSelected != null && prevSelected != index && prevSelected in board.indices) {
            val prevCell = board[prevSelected]
            if (prevCell.canDrag &&
                tappedCell.itemId != null &&
                prevCell.itemId == tappedCell.itemId &&
                !tappedCell.isBubble
            ) {
                val def = HarborCatalog.itemById[prevCell.itemId]
                if (def?.nextTierId != null) {
                    performDragOrMerge(prevSelected, index)
                    return
                }
            }
        }

        transientState.update {
            it.copy(selectedCellIndex = if (tappedCell.isEmpty) null else index)
        }
    }

    fun performDragOrMerge(fromIndex: Int, toIndex: Int) {
        if (fromIndex == toIndex) return
        val state = uiState.value
        val board = state.board.toMutableList()
        if (fromIndex !in board.indices || toIndex !in board.indices) return

        val fromCell = board[fromIndex]
        val toCell = board[toIndex]
        if (!fromCell.canDrag) return
        val fromItemId = fromCell.itemId ?: return
        val fromDef = HarborCatalog.itemById[fromItemId] ?: return

        viewModelScope.launch {
            // Case 1: Drop onto empty tile -> move
            if (toCell.isEmpty) {
                val clearedFrom = fromCell.copy(itemId = null, isCobwebbed = false, isBubble = false)
                val filledTo = toCell.copy(itemId = fromItemId, isCobwebbed = false, isBubble = false)
                repository.saveCells(listOf(clearedFrom, filledTo))
                transientState.update { it.copy(selectedCellIndex = toIndex) }
                return@launch
            }

            // Case 2: Drop onto matching item -> MERGE!
            if (toCell.itemId == fromItemId && !toCell.isBubble && fromDef.nextTierId != null) {
                val nextId = fromDef.nextTierId
                val nextDef = HarborCatalog.itemById[nextId] ?: return@launch
                val wasCobweb = toCell.isCobwebbed

                val clearedFrom = fromCell.copy(itemId = null, isCobwebbed = false, isBubble = false)
                val mergedTo = toCell.copy(itemId = nextId, isCobwebbed = false, isBubble = false, bubbleGemCost = 0)
                board[fromIndex] = clearedFrom
                board[toIndex] = mergedTo

                val updatedCells = mutableListOf(clearedFrom, mergedTo)

                // Chance to spawn a shimmering Bonus Bubble on Tier 3+ merges
                if (nextDef.tier >= 3 && Random.nextFloat() < 0.22f) {
                    val emptyIdx = findNearestEmptyIndex(board, toIndex)
                    if (emptyIdx != null) {
                        val bubbleCell = BoardCell(
                            index = emptyIdx,
                            itemId = nextId,
                            isCobwebbed = false,
                            isBubble = true,
                            bubbleGemCost = nextDef.tier * 3
                        )
                        board[emptyIdx] = bubbleCell
                        updatedCells.add(bubbleCell)
                    }
                }

                repository.saveCells(updatedCells)
                val isNewDiscovery = repository.markDiscovered(nextId)
                addXpAndSaveProfile(xpGain = nextDef.tier * 4)

                soundEngine.playMerge(nextDef.tier)
                transientState.update {
                    it.copy(
                        selectedCellIndex = toIndex,
                        lastMergedCellIndex = toIndex,
                        hasMergedOnce = true
                    )
                }

                val popupLabel = when {
                    isNewDiscovery -> "NEW! ${nextDef.shortLabel}"
                    wasCobweb -> "UNLOCKED! Lv.${nextDef.tier}"
                    else -> "MERGE Lv.${nextDef.tier}!"
                }
                emitPopup(toIndex, popupLabel, isGold = wasCobweb, isDiscovery = isNewDiscovery)
                return@launch
            }

            // Case 3: Drop onto different unlocked item -> smooth swap!
            if (toCell.canDrag) {
                val swappedFrom = fromCell.copy(itemId = toCell.itemId)
                val swappedTo = toCell.copy(itemId = fromItemId)
                repository.saveCells(listOf(swappedFrom, swappedTo))
                transientState.update { it.copy(selectedCellIndex = toIndex) }
            }
        }
    }

    private fun spawnFromGenerator(genIndex: Int, primaryId: String?, rareId: String?) {
        if (primaryId == null) return
        val state = uiState.value
        val profile = state.profile

        if (profile.energy <= 0) {
            soundEngine.playErrorSoft()
            transientState.update {
                it.copy(showEnergyDialog = true, statusBanner = "Out of Energy! Grab a Harbor Supply Box.")
            }
            return
        }

        val targetIdx = findNearestEmptyIndex(state.board, genIndex)
        if (targetIdx == null) {
            soundEngine.playErrorSoft()
            showTransientBanner("Board full! Merge matching treats or sell extras.")
            return
        }

        val spawnedId = if (rareId != null && Random.nextFloat() < 0.14f) rareId else primaryId
        val spawnedDef = HarborCatalog.itemById[spawnedId]

        viewModelScope.launch {
            val newEnergy = (profile.energy - 1).coerceAtLeast(0)
            val updatedProfile = profile.copy(
                energy = newEnergy,
                lastEnergyUpdateMs = if (profile.energy == HarborCatalog.MAX_ENERGY) {
                    System.currentTimeMillis()
                } else {
                    profile.lastEnergyUpdateMs
                }
            )
            repository.saveProfile(updatedProfile)
            repository.saveCell(BoardCell(index = targetIdx, itemId = spawnedId))
            repository.markDiscovered(spawnedId)

            soundEngine.playSpawn()
            transientState.update { it.copy(lastSpawnedCellIndex = targetIdx) }
            emitPopup(
                cellIndex = targetIdx,
                text = if (spawnedId == rareId) "LUCKY ${spawnedDef?.shortLabel ?: ""}!" else "+1 ${spawnedDef?.shortLabel ?: ""}",
                isGold = spawnedId == rareId
            )
        }
    }

    fun serveOrder(orderId: String) {
        val state = uiState.value
        val order = state.orders.firstOrNull { it.orderId == orderId } ?: return
        val board = state.board.toMutableList()
        if (!canServeOrder(order, board)) {
            soundEngine.playErrorSoft()
            showTransientBanner("Craft all requested items on the board first!")
            return
        }

        viewModelScope.launch {
            val consumedCells = mutableListOf<BoardCell>()
            var lastAnchorIdx = 0
            for (reqId in order.requiredItemIds) {
                val matchIdx = board.indexOfFirst { it.canDrag && it.itemId == reqId }
                if (matchIdx != -1) {
                    val cleared = board[matchIdx].copy(itemId = null)
                    board[matchIdx] = cleared
                    consumedCells.add(cleared)
                    lastAnchorIdx = matchIdx
                }
            }

            repository.saveCells(consumedCells)

            val profile = uiState.value.profile
            val newStreak = profile.serveStreak + 1
            val feverMultiplier = if (newStreak >= 3) 1.5f else 1.0f
            val totalCoins = (order.coinReward * feverMultiplier).toInt()

            addXpAndSaveProfile(
                xpGain = order.xpReward,
                coinGain = totalCoins,
                newStreak = newStreak
            )
            repository.replaceServedOrder(order.orderId, uiState.value.profile.level)

            soundEngine.playServeOrder()
            transientState.update { it.copy(selectedCellIndex = null) }
            val feverTag = if (newStreak >= 3) " FEVER!" else ""
            emitPopup(lastAnchorIdx, "+$totalCoins 🪙$feverTag", isGold = true)
            showTransientBanner("Served ${order.customerName}! Earned +$totalCoins Coins$feverTag")
        }
    }

    fun sellSelectedItem() {
        val state = uiState.value
        val idx = state.selectedCellIndex ?: return
        val cell = state.board.getOrNull(idx) ?: return
        val def = cell.itemId?.let { HarborCatalog.itemById[it] } ?: return
        if (!cell.canDrag || def.isGenerator) return

        viewModelScope.launch {
            repository.saveCell(cell.copy(itemId = null))
            val profile = uiState.value.profile
            repository.saveProfile(profile.copy(coins = profile.coins + def.sellCoins))
            soundEngine.playSpawn()
            transientState.update { it.copy(selectedCellIndex = null) }
            emitPopup(idx, "+${def.sellCoins} 🪙", isGold = true)
        }
    }

    fun popBubble(cellIndex: Int, unlockWithGems: Boolean) {
        val state = uiState.value
        val cell = state.board.getOrNull(cellIndex) ?: return
        if (!cell.isBubble || cell.itemId == null) return
        val profile = state.profile

        viewModelScope.launch {
            if (unlockWithGems) {
                if (profile.gems < cell.bubbleGemCost) {
                    soundEngine.playErrorSoft()
                    showTransientBanner("Not enough Gems! Collect Gems in the Album or Story.")
                    return@launch
                }
                repository.saveProfile(profile.copy(gems = profile.gems - cell.bubbleGemCost))
                repository.saveCell(cell.copy(isBubble = false, bubbleGemCost = 0))
                soundEngine.playMerge(4)
                emitPopup(cellIndex, "BONUS CLAIMED!", isDiscovery = true)
            } else {
                // Convert bubble into free bonus coins!
                val bonusCoins = (cell.bubbleGemCost * 2).coerceAtLeast(6)
                repository.saveProfile(profile.copy(coins = profile.coins + bonusCoins))
                repository.saveCell(cell.copy(itemId = null, isBubble = false, bubbleGemCost = 0))
                soundEngine.playServeOrder()
                transientState.update { it.copy(selectedCellIndex = null) }
                emitPopup(cellIndex, "+$bonusCoins 🪙", isGold = true)
            }
        }
    }

    fun startRenovationTask(task: RenovationTask) {
        val state = uiState.value
        if (task.id in state.completedTaskIds) return
        val profile = state.profile
        if (profile.coins < task.coinCost) {
            soundEngine.playErrorSoft()
            showTransientBanner("Need ${task.coinCost - profile.coins} more Coins — serve orders on Merge Board!")
            return
        }

        viewModelScope.launch {
            repository.saveProfile(
                profile.copy(
                    coins = profile.coins - task.coinCost,
                    gems = profile.gems + task.rewardGems,
                    energy = (profile.energy + task.rewardEnergy).coerceAtMost(HarborCatalog.MAX_ENERGY + 40)
                )
            )
            repository.completeTask(task.id)
            soundEngine.playRenovateFanfare()
            transientState.update {
                it.copy(activeCutscene = ActiveCutsceneState(task = task, beatIndex = 0))
            }
        }
    }

    fun advanceCutscene() {
        val current = transientState.value.activeCutscene ?: return
        val beats = current.task.cutscene
        if (current.chosenReaction != null || current.beatIndex >= beats.lastIndex) {
            transientState.update { it.copy(activeCutscene = null) }
        } else {
            transientState.update {
                it.copy(activeCutscene = current.copy(beatIndex = current.beatIndex + 1))
            }
        }
    }

    fun pickDialogueChoice(choice: DialogueChoice) {
        val current = transientState.value.activeCutscene ?: return
        viewModelScope.launch {
            val profile = uiState.value.profile
            repository.saveProfile(profile.copy(gems = profile.gems + choice.bonusGems))
            soundEngine.playMerge(5)
            transientState.update {
                it.copy(activeCutscene = current.copy(chosenReaction = choice))
            }
        }
    }

    fun claimDiscoveryGem(itemId: String) {
        val discovered = uiState.value.discoveries
        if (discovered[itemId] != false) return
        viewModelScope.launch {
            repository.claimDiscoveryReward(itemId)
            val profile = uiState.value.profile
            repository.saveProfile(profile.copy(gems = profile.gems + 5))
            soundEngine.playServeOrder()
            showTransientBanner("Album Discovery Bonus: +5 💎 Gems!")
        }
    }

    fun claimDailySupplyChest() {
        val state = uiState.value
        if (!state.canClaimDailyBonus) {
            showTransientBanner("Today's Harbor Crate was already claimed!")
            return
        }
        viewModelScope.launch {
            val todayEpochDay = System.currentTimeMillis() / (24L * 60L * 60L * 1000L)
            val profile = state.profile
            repository.saveProfile(
                profile.copy(
                    energy = (profile.energy + 50).coerceAtMost(HarborCatalog.MAX_ENERGY + 50),
                    gems = profile.gems + 10,
                    coins = profile.coins + 35,
                    lastDailyBonusEpochDay = todayEpochDay
                )
            )
            soundEngine.playRenovateFanfare()
            transientState.update { it.copy(showEnergyDialog = false) }
            showTransientBanner("Daily Crate Opened: +50 ⚡, +10 💎, +35 🪙!")
        }
    }

    fun claimQuickEnergyRefill(useGems: Boolean) {
        viewModelScope.launch {
            val profile = uiState.value.profile
            if (useGems) {
                if (profile.gems < 10) {
                    soundEngine.playErrorSoft()
                    showTransientBanner("Need 10 Gems! Claim Gems from Album or Story.")
                    return@launch
                }
                repository.saveProfile(
                    profile.copy(
                        gems = profile.gems - 10,
                        energy = HarborCatalog.MAX_ENERGY
                    )
                )
                soundEngine.playServeOrder()
                transientState.update { it.copy(showEnergyDialog = false) }
                showTransientBanner("Energy Refilled to 100 ⚡!")
            } else {
                // Free Harbor Espresso Boost (+30 Energy anytime when low)
                repository.saveProfile(
                    profile.copy(
                        energy = (profile.energy + 30).coerceAtMost(HarborCatalog.MAX_ENERGY)
                    )
                )
                soundEngine.playSpawn()
                transientState.update { it.copy(showEnergyDialog = false) }
                showTransientBanner("Fresh Espresso Boost: +30 ⚡ Energy!")
            }
        }
    }

    private suspend fun addXpAndSaveProfile(
        xpGain: Int,
        coinGain: Int = 0,
        newStreak: Int? = null
    ) {
        val profile = uiState.value.profile
        var level = profile.level
        var xp = profile.xp + xpGain
        var bonusGems = 0
        var bonusEnergy = 0
        while (xp >= level * 60) {
            xp -= level * 60
            level += 1
            bonusGems += 10
            bonusEnergy += 25
        }
        repository.saveProfile(
            profile.copy(
                coins = profile.coins + coinGain,
                gems = profile.gems + bonusGems,
                energy = (profile.energy + bonusEnergy).coerceAtMost(HarborCatalog.MAX_ENERGY + 50),
                xp = xp,
                level = level,
                serveStreak = newStreak ?: profile.serveStreak
            )
        )
        if (bonusGems > 0) {
            showTransientBanner("LEVEL UP! Level $level Reached (+10 💎, +25 ⚡)")
        }
    }

    private fun findNearestEmptyIndex(board: List<BoardCell>, originIndex: Int): Int? {
        val originRow = originIndex / HarborCatalog.BOARD_COLS
        val originCol = originIndex % HarborCatalog.BOARD_COLS
        return board
            .filter { it.isEmpty }
            .minByOrNull { cell ->
                val r = cell.index / HarborCatalog.BOARD_COLS
                val c = cell.index % HarborCatalog.BOARD_COLS
                abs(r - originRow) + abs(c - originCol)
            }?.index
    }

    private fun emitPopup(
        cellIndex: Int,
        text: String,
        isGold: Boolean = false,
        isDiscovery: Boolean = false
    ) {
        val id = ++popupSeq
        val popup = JuicePopup(id, cellIndex, text, isGold, isDiscovery)
        transientState.update { it.copy(popups = (it.popups + popup).takeLast(5)) }
        viewModelScope.launch {
            delay(1150L)
            transientState.update { state ->
                state.copy(popups = state.popups.filterNot { it.id == id })
            }
        }
    }

    private fun showTransientBanner(message: String) {
        transientState.update { it.copy(statusBanner = message) }
        viewModelScope.launch {
            delay(2600L)
            transientState.update { state ->
                if (state.statusBanner == message) state.copy(statusBanner = null) else state
            }
        }
    }
}

private data class PersistedSnapshot(
    val profile: PlayerProfileEntity,
    val board: List<BoardCell>,
    val orders: List<CustomerOrder>,
    val discoveries: Map<String, Boolean>,
    val completedTasks: Set<String>
)
