package com.example.myscan.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myscan.common.event.ScannedItemEventBus
import com.example.myscan.domain.model.ScannedItem
import com.example.myscan.domain.usecase.GetAllScannedItemsUseCase
import com.example.myscan.domain.usecase.SaveScannedItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val saveItemUseCase: SaveScannedItemUseCase,
    private val getAllItemsUseCase: GetAllScannedItemsUseCase,
    private val eventBus: ScannedItemEventBus
) : ViewModel() {

    private val _items = MutableStateFlow<List<ScannedItem>>(emptyList())
    val items: StateFlow<List<ScannedItem>> = _items.asStateFlow()

    private val _scanResult = MutableStateFlow<ScannedItem?>(null)
    val scanResult: StateFlow<ScannedItem?> = _scanResult.asStateFlow()

    init {
        loadItems()
        viewModelScope.launch {
            eventBus.events.collect {
                loadItems()
            }
        }
    }

    fun loadItems() {
        viewModelScope.launch {
            _items.value = getAllItemsUseCase()
        }
    }

    fun processScannedItem(item: ScannedItem) {
        viewModelScope.launch {
            val saved = saveItemUseCase(item)
            if (saved) {
                loadItems()
                _scanResult.value = item
            }
        }
    }

    fun clearScanResult() {
        _scanResult.value = null
    }
}