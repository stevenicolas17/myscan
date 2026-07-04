package com.example.myscan.domain.usecase

import com.example.myscan.domain.model.ScannedItem
import com.example.myscan.domain.repository.ScannedItemRepository
import javax.inject.Inject

class SaveScannedItemUseCase @Inject constructor(
    private val repository: ScannedItemRepository
) {
    suspend operator fun invoke(item: ScannedItem): Boolean {
        return repository.saveItem(item)
    }
}