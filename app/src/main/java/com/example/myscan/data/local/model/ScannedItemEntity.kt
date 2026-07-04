package com.example.myscan.data.local.model

import com.example.myscan.domain.model.ScannedItem
import kotlinx.serialization.Serializable

@Serializable
data class ScannedItemEntity(
    val content: String,
    val format: String,
    val timestamp: Long
)

fun ScannedItemEntity.toDomain() = ScannedItem(content, format, timestamp)
fun ScannedItem.toEntity() = ScannedItemEntity(content, format, timestamp)