package com.example.myscan.common.event

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScannedItemEventBus @Inject constructor() {
    private val _events = MutableSharedFlow<Unit>()
    val events: SharedFlow<Unit> = _events

    suspend fun emitRefresh() {
        _events.emit(Unit)
    }
}