
package com.example.sewu_data.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "traders")
data class TraderEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,

    val phone: String = "",

    val address: String = "",

    val isActive: Boolean = true,

    val createdAt: Long = System.currentTimeMillis()
)
