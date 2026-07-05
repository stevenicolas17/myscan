package com.example.myscan.presentation.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myscan.common.event.ScannedItemEventBus
import com.example.myscan.domain.model.ScannedItem
import com.example.myscan.domain.usecase.SaveScannedItemUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val saveItemUseCase: SaveScannedItemUseCase,
    private val eventBus: ScannedItemEventBus
) : ViewModel() {

    private val _saveEvent = MutableSharedFlow<ScannedItem>()
    val saveEvent: SharedFlow<ScannedItem> = _saveEvent.asSharedFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _lastScannedContent = MutableStateFlow("")
    val lastScannedContent: StateFlow<String> = _lastScannedContent.asStateFlow()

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

    fun processScannedBarcode(content: String, format: String, onResult: (Boolean) -> Unit) {
        if (_isProcessing.value || content.isEmpty() || content == _lastScannedContent.value) {
            return
        }

        viewModelScope.launch {
            _isProcessing.value = true
            _lastScannedContent.value = content

            try {
                val saved = saveAndNotify(
                    ScannedItem(content = content, format = format)
                )
                onResult(saved)
            } catch (e: Exception) {
                onResult(false)
            } finally {
                kotlinx.coroutines.delay(600)
                _isProcessing.value = false
            }
        }
    }

    fun clearState() {
        _isProcessing.value = false
        _lastScannedContent.value = ""
    }
}