
package com.example.sewu_data.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "transactions",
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
data class TransactionEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Relasi ke data pedagang
    val traderId: Int,

    // Periode transaksi
    val month: String,
    val year: Int = 2026,
    val week: String,

    // Perhitungan keuangan
    val keping: Long,
    val pricePerKeping: Long = 2000L,
    val omzet: Long,
    val deductionRate: Int = 20,
    val deductionAmount: Long,
    val netIncome: Long,

    // Waktu pencatatan
    val createdAt: Long = System.currentTimeMillis()
)
