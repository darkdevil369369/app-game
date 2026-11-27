package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player_profile")
data class PlayerProfileEntity(
    @PrimaryKey val id: Int = 1,
    val coins: Int = 30,
    val gems: Int = 25,
    val energy: Int = 90,
    val xp: Int = 0,
    val level: Int = 1,
    val serveStreak: Int = 0,
    val lastEnergyUpdateMs: Long = System.currentTimeMillis(),
    val lastDailyBonusEpochDay: Long = 0L,
    val soundEnabled: Boolean = true
)

@Entity(tableName = "board_cells")
data class BoardCellEntity(
    @PrimaryKey val cellIndex: Int,
    val itemId: String? = null,
    val isCobwebbed: Boolean = false,
    val isBubble: Boolean = false,
    val bubbleGemCost: Int = 0
)

@Entity(tableName = "active_orders")
data class ActiveOrderEntity(
    @PrimaryKey val orderId: String,
    val customerName: String,
    val customerTitle: String,
    val avatarIndex: Int,
    val requiredCsv: String,
    val coinReward: Int,
    val xpReward: Int,
    val quote: String,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "discovered_items")
data class DiscoveredItemEntity(
    @PrimaryKey val itemId: String,
    val rewardClaimed: Boolean = false
)

@Entity(tableName = "completed_tasks")
data class CompletedTaskEntity(
    @PrimaryKey val taskId: String,
    val completedAtMs: Long = System.currentTimeMillis()
)
