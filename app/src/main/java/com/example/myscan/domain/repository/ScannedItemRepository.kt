package com.example.myscan.domain.repository

import com.example.myscan.domain.model.ScannedItem

interface ScannedItemRepository {
    suspend fun saveItem(item: ScannedItem): Boolean
    suspend fun getAllItems(): List<ScannedItem>
    suspend fun clearAll()
}