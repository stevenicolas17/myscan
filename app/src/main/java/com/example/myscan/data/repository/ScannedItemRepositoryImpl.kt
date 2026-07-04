package com.example.myscan.data.repository

import android.util.Log
import com.example.myscan.data.local.datastore.ScannedItemDataStore
import com.example.myscan.data.local.model.toEntity
import com.example.myscan.domain.model.ScannedItem
import com.example.myscan.domain.repository.ScannedItemRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScannedItemRepositoryImpl @Inject constructor(
    private val dataStore: ScannedItemDataStore
) : ScannedItemRepository {

    override suspend fun saveItem(item: ScannedItem): Boolean {
        val current = dataStore.getAllItems()
        Log.d("Repository", "Elementos actuales: ${current.size}")
        if (current.any { it.content == item.content }) {
            Log.d("Repository", "Duplicado: ${item.content}")
            return false
        }
        val updated = current + item
        Log.d("Repository", "Guardando lista con ${updated.size} elementos")
        dataStore.saveItems(updated.map { it.toEntity() })
        return true
    }

    override suspend fun getAllItems(): List<ScannedItem> {
        return dataStore.getAllItems()
    }

    override suspend fun clearAll() {
        dataStore.clearAll()
    }
}