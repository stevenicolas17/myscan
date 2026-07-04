package com.example.myscan.domain.usecase

import com.example.myscan.domain.model.ScannedItem
import com.example.myscan.domain.repository.ScannedItemRepository
import javax.inject.Inject

class GetAllScannedItemsUseCase @Inject constructor(
    private val repository: ScannedItemRepository
) {
    suspend operator fun invoke(): List<ScannedItem> {
        return repository.getAllItems()
    }
}