package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1")
    fun observeProfile(): Flow<PlayerProfileEntity?>

    @Query("SELECT * FROM player_profile WHERE id = 1")
    suspend fun getProfileOnce(): PlayerProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfileEntity)

    @Query("SELECT * FROM board_cells ORDER BY cellIndex ASC")
    fun observeBoard(): Flow<List<BoardCellEntity>>

    @Query("SELECT * FROM board_cells ORDER BY cellIndex ASC")
    suspend fun getBoardOnce(): List<BoardCellEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCells(cells: List<BoardCellEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCell(cell: BoardCellEntity)

    @Query("SELECT * FROM active_orders ORDER BY createdAtMs ASC")
    fun observeOrders(): Flow<List<ActiveOrderEntity>>

    @Query("SELECT * FROM active_orders ORDER BY createdAtMs ASC")
    suspend fun getOrdersOnce(): List<ActiveOrderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: ActiveOrderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrders(orders: List<ActiveOrderEntity>)

    @Query("DELETE FROM active_orders WHERE orderId = :orderId")
    suspend fun deleteOrder(orderId: String)

    @Query("SELECT * FROM discovered_items")
    fun observeDiscoveries(): Flow<List<DiscoveredItemEntity>>

    @Query("SELECT * FROM discovered_items WHERE itemId = :itemId")
    suspend fun getDiscovery(itemId: String): DiscoveredItemEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertDiscoveryIfMissing(discovery: DiscoveredItemEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDiscovery(discovery: DiscoveredItemEntity)

    @Query("SELECT * FROM completed_tasks ORDER BY completedAtMs ASC")
    fun observeCompletedTasks(): Flow<List<CompletedTaskEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompletedTask(task: CompletedTaskEntity)
}
