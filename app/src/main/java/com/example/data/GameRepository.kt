package com.example.data

import com.example.model.BoardCell
import com.example.model.CustomerOrder
import com.example.model.HarborCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.UUID
import kotlin.random.Random

class GameRepository(private val dao: GameDao) {

    val profileFlow: Flow<PlayerProfileEntity> = dao.observeProfile().map {
        it ?: PlayerProfileEntity()
    }

    val boardFlow: Flow<List<BoardCell>> = dao.observeBoard().map { entities ->
        if (entities.size == HarborCatalog.BOARD_SIZE) {
            entities.map {
                BoardCell(
                    index = it.cellIndex,
                    itemId = it.itemId,
                    isCobwebbed = it.isCobwebbed,
                    isBubble = it.isBubble,
                    bubbleGemCost = it.bubbleGemCost
                )
            }
        } else {
            List(HarborCatalog.BOARD_SIZE) { BoardCell(index = it) }
        }
    }

    val ordersFlow: Flow<List<CustomerOrder>> = dao.observeOrders().map { list ->
        list.map {
            CustomerOrder(
                orderId = it.orderId,
                customerName = it.customerName,
                customerTitle = it.customerTitle,
                avatarIndex = it.avatarIndex,
                requiredItemIds = it.requiredCsv.split(",").filter { s -> s.isNotBlank() },
                coinReward = it.coinReward,
                xpReward = it.xpReward,
                quote = it.quote
            )
        }
    }

    val discoveriesFlow: Flow<Map<String, Boolean>> = dao.observeDiscoveries().map { list ->
        list.associate { it.itemId to it.rewardClaimed }
    }

    val completedTaskIdsFlow: Flow<Set<String>> = dao.observeCompletedTasks().map { list ->
        list.map { it.taskId }.toSet()
    }

    suspend fun ensureInitialized() {
        val existingProfile = dao.getProfileOnce()
        if (existingProfile == null) {
            dao.upsertProfile(PlayerProfileEntity())
        }

        val existingBoard = dao.getBoardOnce()
        if (existingBoard.size != HarborCatalog.BOARD_SIZE) {
            val starterCells = MutableList(HarborCatalog.BOARD_SIZE) { idx ->
                BoardCellEntity(cellIndex = idx)
            }
            // Place 3 Generators in prime accessible row 1 & 2 positions
            starterCells[7] = BoardCellEntity(7, itemId = "gen_coffee")
            starterCells[8] = BoardCellEntity(8, itemId = "gen_bakery")
            starterCells[10] = BoardCellEntity(10, itemId = "gen_seafood")

            // Instant satisfying merge pairs ready on first tap/drag!
            starterCells[14] = BoardCellEntity(14, itemId = "coffee_1")
            starterCells[15] = BoardCellEntity(15, itemId = "coffee_1")
            starterCells[20] = BoardCellEntity(20, itemId = "coffee_2")
            starterCells[21] = BoardCellEntity(21, itemId = "bakery_1")
            starterCells[22] = BoardCellEntity(22, itemId = "bakery_1")
            starterCells[26] = BoardCellEntity(26, itemId = "seafood_1")
            starterCells[27] = BoardCellEntity(27, itemId = "seafood_1")

            // Dusty cobwebbed edge tiles hiding juicy goodies to unlock by merging onto them!
            starterCells[0] = BoardCellEntity(0, itemId = "coffee_2", isCobwebbed = true)
            starterCells[5] = BoardCellEntity(5, itemId = "bakery_2", isCobwebbed = true)
            starterCells[30] = BoardCellEntity(30, itemId = "coffee_3", isCobwebbed = true)
            starterCells[35] = BoardCellEntity(35, itemId = "seafood_2", isCobwebbed = true)
            starterCells[36] = BoardCellEntity(36, itemId = "bakery_3", isCobwebbed = true)
            starterCells[41] = BoardCellEntity(41, itemId = "seafood_3", isCobwebbed = true)

            dao.upsertCells(starterCells)

            listOf("coffee_1", "coffee_2", "bakery_1", "seafood_1").forEach { itemId ->
                dao.insertDiscoveryIfMissing(DiscoveredItemEntity(itemId = itemId, rewardClaimed = true))
            }
        }

        val existingOrders = dao.getOrdersOnce()
        if (existingOrders.isEmpty()) {
            val now = System.currentTimeMillis()
            dao.upsertOrders(
                listOf(
                    ActiveOrderEntity(
                        orderId = "ord_starter_1",
                        customerName = "Clara",
                        customerTitle = "Food Critic",
                        avatarIndex = 0,
                        requiredCsv = "coffee_3",
                        coinReward = 45,
                        xpReward = 15,
                        quote = "A Velvet Latte will brighten this misty pier!",
                        createdAtMs = now
                    ),
                    ActiveOrderEntity(
                        orderId = "ord_starter_2",
                        customerName = "Nora",
                        customerTitle = "Bakery Regular",
                        avatarIndex = 4,
                        requiredCsv = "bakery_2,coffee_2",
                        coinReward = 55,
                        xpReward = 20,
                        quote = "Warm croissant & a quick espresso, please!",
                        createdAtMs = now + 10
                    ),
                    ActiveOrderEntity(
                        orderId = "ord_starter_3",
                        customerName = "Captain Leo",
                        customerTitle = "Harbor Skipper",
                        avatarIndex = 1,
                        requiredCsv = "seafood_2",
                        coinReward = 40,
                        xpReward = 15,
                        quote = "Got any hot garlic skewers fresh off the grill?",
                        createdAtMs = now + 20
                    )
                )
            )
        }
    }

    suspend fun saveProfile(profile: PlayerProfileEntity) = dao.upsertProfile(profile)

    suspend fun saveCells(cells: List<BoardCell>) {
        dao.upsertCells(
            cells.map {
                BoardCellEntity(
                    cellIndex = it.index,
                    itemId = it.itemId,
                    isCobwebbed = it.isCobwebbed,
                    isBubble = it.isBubble,
                    bubbleGemCost = it.bubbleGemCost
                )
            }
        )
    }

    suspend fun saveCell(cell: BoardCell) {
        dao.upsertCell(
            BoardCellEntity(
                cellIndex = cell.index,
                itemId = cell.itemId,
                isCobwebbed = cell.isCobwebbed,
                isBubble = cell.isBubble,
                bubbleGemCost = cell.bubbleGemCost
            )
        )
    }

    suspend fun markDiscovered(itemId: String): Boolean {
        val existing = dao.getDiscovery(itemId)
        if (existing == null) {
            dao.insertDiscoveryIfMissing(DiscoveredItemEntity(itemId = itemId, rewardClaimed = false))
            return true
        }
        return false
    }

    suspend fun claimDiscoveryReward(itemId: String) {
        dao.upsertDiscovery(DiscoveredItemEntity(itemId = itemId, rewardClaimed = true))
    }

    suspend fun completeTask(taskId: String) {
        dao.insertCompletedTask(CompletedTaskEntity(taskId = taskId))
    }

    suspend fun replaceServedOrder(servedOrderId: String, playerLevel: Int) {
        dao.deleteOrder(servedOrderId)
        val newOrder = generateOrderForLevel(playerLevel)
        dao.upsertOrder(newOrder)
    }

    private fun generateOrderForLevel(playerLevel: Int): ActiveOrderEntity {
        val template = HarborCatalog.customerTemplates.random()
        val avatarIdx = HarborCatalog.customerTemplates.indexOf(template)
        val chains = listOf("coffee", "bakery", "seafood")
        val maxTier = when {
            playerLevel <= 1 -> 3
            playerLevel == 2 -> 4
            playerLevel == 3 -> 5
            else -> 6
        }
        val itemCount = if (Random.nextFloat() < 0.55f) 2 else 1
        val requested = mutableListOf<String>()
        repeat(itemCount) {
            val chain = chains.random()
            val tier = Random.nextInt(2, maxTier + 1)
            requested.add("${chain}_$tier")
        }

        val coinReward = requested.sumOf { id ->
            val tier = HarborCatalog.itemById[id]?.tier ?: 2
            when (tier) {
                2 -> 24
                3 -> 48
                4 -> 92
                5 -> 165
                else -> 280
            }
        }
        val xpReward = requested.sumOf { id ->
            (HarborCatalog.itemById[id]?.tier ?: 2) * 8
        }

        return ActiveOrderEntity(
            orderId = "ord_${UUID.randomUUID().toString().take(8)}",
            customerName = template.first,
            customerTitle = template.second,
            avatarIndex = avatarIdx,
            requiredCsv = requested.joinToString(","),
            coinReward = coinReward,
            xpReward = xpReward,
            quote = template.third,
            createdAtMs = System.currentTimeMillis()
        )
    }
}
