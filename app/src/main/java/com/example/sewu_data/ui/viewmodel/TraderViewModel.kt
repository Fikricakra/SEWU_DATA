
package com.example.sewu_data.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sewu_data.data.local.entity.TraderEntity
import com.example.sewu_data.data.repository.TraderRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TraderViewModel(
    private val repository: TraderRepository
) : ViewModel() {

    val traders = repository.allTraders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeTraders = repository.activeTraders.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val activeTraderCount = repository.activeTraderCount.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = 0
    )

    fun addTrader(
        name: String,
        phone: String = "",
        address: String = ""
    ) {
        if (name.isBlank()) return

        viewModelScope.launch {
            repository.insertTrader(
                TraderEntity(
                    name = name.trim(),
                    phone = phone.trim(),
                    address = address.trim()
                )
            )
        }
    }

    fun updateTrader(trader: TraderEntity) {
        viewModelScope.launch {
            repository.updateTrader(trader)
        }
    }

    fun deleteTrader(trader: TraderEntity) {
        viewModelScope.launch {
            repository.deleteTrader(trader)
        }
    }
}
