package com.example.myscan.domain.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class ScannedItem(
    val content: String,
    val format: String,
    val timestamp: Long = System.currentTimeMillis()
) : Parcelable