package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "melting_slips")
data class MeltingSlipEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val calculationType: String, // "MELAVAN", "TOUCH_FINE", "MULTI_MELTING", "VALUATION"
    val timestamp: Long = System.currentTimeMillis(),
    val summaryGujarati: String,
    val summaryEnglish: String,
    val detailsJson: String = "",
    val grossWeight: Double = 0.0,
    val touchPercent: Double = 0.0,
    val fineGoldWeight: Double = 0.0,
    val addedWeight: Double = 0.0,
    val finalWeight: Double = 0.0
)
