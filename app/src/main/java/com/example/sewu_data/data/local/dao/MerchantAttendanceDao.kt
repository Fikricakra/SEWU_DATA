package com.example.sewu_data.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.sewu_data.data.local.entity.MerchantAttendanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MerchantAttendanceDao {

    @Query("SELECT * FROM merchant_attendance ORDER BY sessionDate DESC, traderId ASC")
    fun getAllAttendance(): Flow<List<MerchantAttendanceEntity>>

    @Query("""
        SELECT * FROM merchant_attendance
        WHERE traderId = :traderId
        ORDER BY sessionDate DESC
    """)
    fun getAttendanceByTrader(traderId: Int): Flow<List<MerchantAttendanceEntity>>

    @Query("""
        SELECT * FROM merchant_attendance
        WHERE month = :month AND year = :year AND week = :week
        ORDER BY status ASC, traderId ASC
    """)
    fun getAttendanceBySession(
        month: String, year: Int, week: String
    ): Flow<List<MerchantAttendanceEntity>>

    @Query("""
        SELECT * FROM merchant_attendance
        WHERE traderId = :traderId
          AND month = :month
          AND year = :year
          AND week = :week
        LIMIT 1
    """)
    suspend fun findAttendanceForImport(
        traderId: Int, month: String, year: Int, week: String
    ): MerchantAttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertAttendance(attendance: MerchantAttendanceEntity): Long

    @Query("SELECT COUNT(*) FROM merchant_attendance")
    suspend fun getAttendanceCount(): Int

    @Query("DELETE FROM merchant_attendance")
    suspend fun deleteAllAttendance()
}
