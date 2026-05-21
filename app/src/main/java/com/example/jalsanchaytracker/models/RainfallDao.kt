package com.example.jalsanchaytracker.models

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RainfallDao {
    @Insert
    fun insert(record: RainfallRecord): Long

    @Query("SELECT * FROM rainfall_records ORDER BY date DESC")
    fun getAllRecords(): List<RainfallRecord>

    @Query("SELECT SUM(waterSavedLiters) FROM rainfall_records")
    fun getTotalWaterSaved(): Double?

    @Query("SELECT SUM(waterSavedLiters) FROM rainfall_records WHERE date >= :startOfDay")
    fun getTodayTotal(startOfDay: Long): Double?

    @Query("SELECT * FROM rainfall_records WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getRecordsInRange(startDate: Long, endDate: Long): List<RainfallRecord>
}
