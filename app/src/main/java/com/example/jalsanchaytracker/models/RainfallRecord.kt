package com.example.jalsanchaytracker.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rainfall_records")
data class RainfallRecord(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: Long, // Timestamp in milliseconds
    val rainfallMm: Double,
    val waterSavedLiters: Double
)
