package com.example.myscan.domain.utils

object ValidationUtils {
    fun isDuplicate(newItem: String, existingItems: List<String>): Boolean {
        return existingItems.any { it == newItem }
    }
}