package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        PlayerProfileEntity::class,
        BoardCellEntity::class,
        ActiveOrderEntity::class,
        DiscoveredItemEntity::class,
        CompletedTaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class HarborDatabase : RoomDatabase() {
    abstract fun gameDao(): GameDao

    companion object {
        @Volatile
        private var instance: HarborDatabase? = null

        fun getInstance(context: Context): HarborDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HarborDatabase::class.java,
                    "harbor_secrets.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { instance = it }
            }
        }
    }
}
