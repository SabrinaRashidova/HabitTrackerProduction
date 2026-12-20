package com.sabrina.habittrackerproduction.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY position")
    fun observeForUser(userId: String): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habits WHERE userId = :userId ORDER BY position")
    suspend fun getForUser(userId: String): List<HabitEntity>

    @Query("DELETE FROM habits WHERE userId = :userId")
    suspend fun deleteForUser(userId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(habits: List<HabitEntity>)

    @Query("SELECT * FROM habit_sync_state WHERE userId = :userId LIMIT 1")
    suspend fun syncState(userId: String): HabitSyncStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSyncState(state: HabitSyncStateEntity)

    @Query("DELETE FROM habit_sync_state WHERE userId = :userId")
    suspend fun deleteSyncStateForUser(userId: String)
}
