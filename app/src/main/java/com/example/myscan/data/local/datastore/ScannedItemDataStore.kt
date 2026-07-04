package com.example.myscan.data.local.datastore

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.myscan.data.local.model.ScannedItemEntity
import com.example.myscan.data.local.model.toDomain
import com.example.myscan.domain.model.ScannedItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "scanned_items")

@Singleton
class ScannedItemDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val ITEMS_KEY = stringPreferencesKey("items_list")
        private val json = Json { 
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
        private const val TAG = "ScannedDataStore"
    }

    suspend fun saveItems(items: List<ScannedItemEntity>) {
        Log.d(TAG, "saveItems: guardando ${items.size} elementos")
        val jsonString = json.encodeToString(items)
        Log.d(TAG, "saveItems: JSON = $jsonString")
        context.dataStore.edit { prefs ->
            prefs[ITEMS_KEY] = jsonString
        }
    }

    suspend fun getAllItems(): List<ScannedItem> {
        val prefs = context.dataStore.data.first()
        val jsonString = prefs[ITEMS_KEY] ?: "[]"
        Log.d(TAG, "getAllItems: JSON recuperado = $jsonString")
        val entities = json.decodeFromString<List<ScannedItemEntity>>(jsonString)
        Log.d(TAG, "getAllItems: ${entities.size} elementos recuperados")
        return entities.map { it.toDomain() }
    }

    suspend fun clearAll() {
        context.dataStore.edit { it.remove(ITEMS_KEY) }
    }
}