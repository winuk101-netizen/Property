package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "properties")
data class PropertyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectName: String,
    val configuration: String,
    val amountRupees: Double,
    val amountInputText: String,
    val amountUnit: String,
    val areaSqFt: Double,
    val ratePerSqFt: Double,
    val isRateManuallyEdited: Boolean,
    val location: String,
    val remark: String,
    val contactName: String,
    val contactNumber: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
