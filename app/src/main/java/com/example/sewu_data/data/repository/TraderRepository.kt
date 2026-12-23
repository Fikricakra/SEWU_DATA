
package com.example.sewu_data.data.repository

import com.example.sewu_data.data.local.dao.TraderDao
import com.example.sewu_data.data.local.entity.TraderEntity

class TraderRepository(
    private val traderDao: TraderDao
) {

    val allTraders = traderDao.getAllTraders()

    val activeTraders = traderDao.getActiveTraders()

    val activeTraderCount = traderDao.getActiveTraderCount()

    suspend fun getTraderById(id: Int): TraderEntity? {
        return traderDao.getTraderById(id)
    }

    suspend fun insertTrader(trader: TraderEntity): Long {
        ensureNameIsAvailable(trader.name, excludeId = 0)
        return traderDao.insertTrader(trader.copy(name = trader.name.trim()))
    }

    suspend fun updateTrader(trader: TraderEntity) {
        require(trader.id > 0) { "ID pedagang tidak valid." }
        ensureNameIsAvailable(trader.name, excludeId = trader.id)
        traderDao.updateTrader(trader.copy(name = trader.name.trim()))
    }

    private suspend fun ensureNameIsAvailable(name: String, excludeId: Int) {
        val normalizedName = name.trim()
        require(normalizedName.isNotBlank()) {
            "Nama pedagang tidak boleh kosong."
        }
        val duplicateCount = traderDao.countNameDuplicates(normalizedName, excludeId)
        require(duplicateCount == 0) {
            "Nama pedagang sudah digunakan. Gunakan nama yang berbeda."
        }
    }

    suspend fun deleteTrader(trader: TraderEntity) {
        traderDao.deleteTrader(trader)
    }

    suspend fun seedDefaultTraders() {
        if (traderDao.getTraderCount() > 0) return

        val defaultTraders = listOf(
            TraderEntity(name = "Pedagang 01"),
            TraderEntity(name = "Pedagang 02"),
            TraderEntity(name = "Pedagang 03"),
            TraderEntity(name = "Pedagang 04"),
            TraderEntity(name = "Pedagang 05")
        )

        traderDao.insertTraders(defaultTraders)
    }
}
