package com.example.jalsanchaytracker

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.jalsanchaytracker.models.AppDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.jalsanchaytracker.models.RainfallRecord

class ReportActivity : AppCompatActivity() {

    private lateinit var tvMonthTotal: TextView
    private lateinit var tvEntryCount: TextView
    private lateinit var tvAvgRainfall: TextView
    private lateinit var rvRecords: RecyclerView
    private lateinit var btnClose: Button
    private lateinit var database: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        database = AppDatabase.getDatabase(this)

        tvMonthTotal = findViewById(R.id.tvMonthTotal)
        tvEntryCount = findViewById(R.id.tvEntryCount)
        tvAvgRainfall = findViewById(R.id.tvAvgRainfall)
        rvRecords = findViewById(R.id.rvRecords)
        btnClose = findViewById(R.id.btnClose)
        
        rvRecords.layoutManager = LinearLayoutManager(this)

        btnClose.setOnClickListener { finish() }

        loadMonthlyData()
    }

    private fun loadMonthlyData() {
        lifecycleScope.launch {
            val calendar = Calendar.getInstance()
            calendar.set(Calendar.DAY_OF_MONTH, 1)
            calendar.set(Calendar.HOUR_OF_DAY, 0)
            calendar.set(Calendar.MINUTE, 0)
            calendar.set(Calendar.SECOND, 0)
            val startOfMonth = calendar.timeInMillis

            val records = withContext(Dispatchers.IO) {
                database.rainfallDao().getRecordsInRange(startOfMonth, System.currentTimeMillis())
            }

            // Calculate totals
            val totalSaved = records.sumOf { it.waterSavedLiters }
            val totalRainfall = records.sumOf { it.rainfallMm }
            val count = records.size
            val avgRainfall = if (count > 0) totalRainfall / count else 0.0

            tvMonthTotal.text = String.format("Total Saved this Month: %.2f L", totalSaved)
            tvEntryCount.text = "Total Rainfall Days Tracked: $count"
            tvAvgRainfall.text = String.format("Average Rainfall: %.1f mm", avgRainfall)

            // Group by day for the list
            val groupedRecords = records.groupBy { 
                val cal = Calendar.getInstance()
                cal.timeInMillis = it.date
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }.map { (date, dailyRecords) ->
                RainfallRecord(
                    date = date,
                    rainfallMm = dailyRecords.sumOf { it.rainfallMm },
                    waterSavedLiters = dailyRecords.sumOf { it.waterSavedLiters }
                )
            }.sortedByDescending { it.date }

            rvRecords.adapter = RecordAdapter(groupedRecords)
        }
    }
}
