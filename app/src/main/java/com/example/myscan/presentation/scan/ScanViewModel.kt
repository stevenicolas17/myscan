package com.example.myscan.presentation.scan

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myscan.common.event.ScannedItemEventBus
import com.example.myscan.domain.model.ScannedItem
import com.example.myscan.domain.usecase.SaveScannedItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val saveItemUseCase: SaveScannedItemUseCase,
    private val eventBus: ScannedItemEventBus
) : ViewModel() {

    private val _saveEvent = MutableSharedFlow<ScannedItem>()
    val saveEvent: SharedFlow<ScannedItem> = _saveEvent.asSharedFlow()

    suspend fun saveAndNotify(item: ScannedItem): Boolean {
        val saved = saveItemUseCase(item)
        if (saved) {
            _saveEvent.emit(item)
            viewModelScope.launch {
                eventBus.emitRefresh()
            }
        }
        return saved
    }
}