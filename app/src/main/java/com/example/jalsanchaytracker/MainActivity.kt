package com.example.jalsanchaytracker
import com.example.jalsanchaytracker.R

import android.content.Context
import android.content.SharedPreferences
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.textfield.TextInputEditText

import androidx.lifecycle.lifecycleScope
import com.example.jalsanchaytracker.models.AppDatabase
import com.example.jalsanchaytracker.models.RainfallRecord
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.content.Intent

class MainActivity : AppCompatActivity() {

    // UI Elements
    private lateinit var editArea: TextInputEditText
    private lateinit var editRainfall: TextInputEditText
    private lateinit var editCapacity: TextInputEditText
    private lateinit var editUsage: TextInputEditText
    private lateinit var btnCalculate: Button
    private lateinit var btnSave: Button
    private lateinit var btnViewReport: Button
    private lateinit var tvSavedToday: TextView
    private lateinit var tvTotalSaved: TextView
    private lateinit var tvImpactScore: TextView
    private lateinit var tvTankStatus: TextView
    private lateinit var progressBar: ProgressBar

    // Database
    private lateinit var database: AppDatabase
    private lateinit var prefs: SharedPreferences
    private var currentPreviewLitres: Double = 0.0
    private var currentRainfallMm: Double = 0.0

    private companion object {
        const val PREFS_NAME = "JalSanchayPrefs"
        const val KEY_CAPACITY = "tank_capacity"
        const val KEY_USAGE = "daily_usage"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize Database and Prefs
        database = AppDatabase.getDatabase(this)
        prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        // Bind UI Elements
        initViews()

        // Load saved capacity and usage
        val savedCapacity = prefs.getString(KEY_CAPACITY, "")
        if (!savedCapacity.isNullOrEmpty()) {
            editCapacity.setText(savedCapacity)
        }
        
        val savedUsage = prefs.getString(KEY_USAGE, "135")
        editUsage.setText(savedUsage)

        // Load and display total water from DB
        loadTotalWaterFromDb()
        
        // Initial progress bar update
        val capacity = savedCapacity?.toDoubleOrNull() ?: 0.0
        updateProgressBar(capacity)

        // Set click listener for the calculate button (PREVIEW ONLY)
        btnCalculate.setOnClickListener {
            performCalculation(isSaving = false)
        }

        // Set click listener for the save button (PERMANENT LOG)
        btnSave.setOnClickListener {
            performCalculation(isSaving = true)
        }

        // Set click listener for the report button
        btnViewReport.setOnClickListener {
            startActivity(Intent(this, ReportActivity::class.java))
        }
    }

    private fun initViews() {
        editArea = findViewById(R.id.editArea)
        editRainfall = findViewById(R.id.editRainfall)
        editCapacity = findViewById(R.id.editCapacity)
        editUsage = findViewById(R.id.editUsage)
        btnCalculate = findViewById(R.id.btnCalculate)
        btnSave = findViewById(R.id.btnSave)
        btnViewReport = findViewById(R.id.btnViewReport)
        tvSavedToday = findViewById(R.id.tvSavedToday)
        tvTotalSaved = findViewById(R.id.tvTotalSaved)
        tvImpactScore = findViewById(R.id.tvImpactScore)
        tvTankStatus = findViewById(R.id.tvTankStatus)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun loadTotalWaterFromDb() {
        lifecycleScope.launch {
            val startOfToday = getStartOfToday()
            val total = withContext(Dispatchers.IO) {
                database.rainfallDao().getTotalWaterSaved() ?: 0.0
            }
            val today = withContext(Dispatchers.IO) {
                database.rainfallDao().getTodayTotal(startOfToday) ?: 0.0
            }
            updateDisplays(total, today)
        }
    }

    private fun getStartOfToday(): Long {
        val calendar = java.util.Calendar.getInstance()
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0)
        calendar.set(java.util.Calendar.MINUTE, 0)
        calendar.set(java.util.Calendar.SECOND, 0)
        calendar.set(java.util.Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }

    private fun performCalculation(isSaving: Boolean) {
        val areaStr = editArea.text.toString()
        val rainfallStr = editRainfall.text.toString()
        val capacityStr = editCapacity.text.toString()
        val usageStr = editUsage.text.toString()

        if (areaStr.isEmpty() || rainfallStr.isEmpty() || capacityStr.isEmpty() || usageStr.isEmpty()) {
            Toast.makeText(this, getString(R.string.error_empty_fields), Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val area = areaStr.toDouble()
            val rainfall = rainfallStr.toDouble()
            val capacity = capacityStr.toDouble()

            // Logic: Area x Rainfall x 0.0929 x 0.8
            val waterSaved = area * rainfall * 0.0929 * 0.8

            // Persist capacity and usage
            prefs.edit()
                .putString(KEY_CAPACITY, capacityStr)
                .putString(KEY_USAGE, usageStr)
                .apply()

            if (isSaving) {
                // PERMANENTLY SAVE TO DB
                lifecycleScope.launch {
                    val record = RainfallRecord(
                        date = System.currentTimeMillis(),
                        rainfallMm = rainfall,
                        waterSavedLiters = waterSaved
                    )
                    withContext(Dispatchers.IO) {
                        database.rainfallDao().insert(record)
                    }

                    Toast.makeText(this@MainActivity, "Data Logged Successfully!", Toast.LENGTH_SHORT).show()
                    
                    // Clear inputs for next entry
                    editArea.text?.clear()
                    editRainfall.text?.clear()
                    
                    // Update UI
                    loadTotalWaterFromDb()
                    updateProgressBar(capacity, waterSaved)
                }
            } else {
                // JUST SHOW PREVIEW
                tvSavedToday.text = String.format("Preview: %.2f L", waterSaved)
                updateProgressBar(capacity, waterSaved)
                Toast.makeText(this, "Calculation Preview Updated", Toast.LENGTH_SHORT).show()
            }

        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Please enter valid numbers.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateDisplays(totalWater: Double, todayWater: Double) {
        tvTotalSaved.text = String.format("Total Water Saved: %.2f L", totalWater)
        tvSavedToday.text = String.format("Saved Today: %.2f L", todayWater)
        
        // Impact Score: Converting liters into "Household water days"
        val usageStr = editUsage.text.toString()
        val dailyUsage = usageStr.toDoubleOrNull() ?: 135.0
        
        val householdDays = if (dailyUsage > 0) totalWater / dailyUsage else 0.0
        tvImpactScore.text = String.format("Impact: %.1f Household Water Days", householdDays)
    }

    private fun updateProgressBar(tankCapacity: Double, currentAmount: Double = 0.0) {
        if (tankCapacity > 0) {
            val percentage = ((currentAmount / tankCapacity) * 100).toInt()
            val safePercentage = percentage.coerceIn(0, 100)
            progressBar.progress = safePercentage
            tvTankStatus.text = if (percentage >= 100) "Tank Status (Full)" else "Tank Status ($percentage%)"
        } else {
            progressBar.progress = 0
            tvTankStatus.text = "Tank Status (Set Capacity)"
        }
    }
}
