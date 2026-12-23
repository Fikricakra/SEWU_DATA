package com.example.sewu_data.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Status keikutsertaan pedagang per sesi/minggu pasar.
 * ON = jumlah keping positif tercatat.
 * OFF = hanya jika sumber secara eksplisit menyatakan OFF/tidak hadir.
 * UNKNOWN = kolom jumlah keping kosong/tidak cukup bukti.
 * INCOMPLETE = ada omzet tetapi jumlah keping tidak tersedia.
 * ZERO_RECORDED = jumlah keping secara eksplisit tertulis nol.
 */
@Entity(
    tableName = "merchant_attendance",
    foreignKeys = [
        ForeignKey(
            entity = TraderEntity::class,
            parentColumns = ["id"],
            childColumns = ["traderId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["traderId"]),
        Index(value = ["traderId", "month", "year", "week"], unique = true)
    ]
)
data class MerchantAttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val traderId: Int,
    val month: String,
    val year: Int,
    val week: String,
    val sessionDate: Long,
    val status: String,
    val sourceSheet: String,
    val sourceRow: Int,
    val sourceKeping: String = "",
    val sourceOmzet: Long? = null,
    val note: String = ""
)
