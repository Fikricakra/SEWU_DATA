package com.example.sewu_data.data.local.dao

import androidx.room.*
import com.example.sewu_data.data.local.entity.TraderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TraderDao {

    @Query("SELECT * FROM traders ORDER BY name ASC")
    fun getAllTraders(): Flow<List<TraderEntity>>

    @Query("SELECT * FROM traders WHERE isActive = 1 ORDER BY name ASC")
    fun getActiveTraders(): Flow<List<TraderEntity>>

    @Query("SELECT * FROM traders WHERE id = :traderId")
    suspend fun getTraderById(traderId: Int): TraderEntity?

    @Query("SELECT COUNT(*) FROM traders")
    suspend fun getTraderCount(): Int

    @Query("SELECT COUNT(*) FROM traders WHERE LOWER(name) = LOWER(:name) AND id != :excludeId")
    suspend fun countNameDuplicates(name: String, excludeId: Int): Int

    @Query("SELECT * FROM traders")
    suspend fun getAllTradersForImport(): List<TraderEntity>

    @Query("""
        SELECT * FROM traders
        WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name))
    """)
    suspend fun findTradersByName(name: String): List<TraderEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTrader(trader: TraderEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertTraders(traders: List<TraderEntity>): List<Long>

    @Update
    suspend fun updateTrader(trader: TraderEntity)

    @Delete
    suspend fun deleteTrader(trader: TraderEntity)

    @Query("DELETE FROM traders")
    suspend fun deleteAllTraders()

    @Query("SELECT COUNT(*) FROM traders WHERE isActive = 1")
    fun getActiveTraderCount(): Flow<Int>
}
