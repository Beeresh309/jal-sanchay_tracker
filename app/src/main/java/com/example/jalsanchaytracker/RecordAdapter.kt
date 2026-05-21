package com.example.jalsanchaytracker

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.jalsanchaytracker.models.RainfallRecord
import java.text.SimpleDateFormat
import java.util.*

class RecordAdapter(private val records: List<RainfallRecord>) :
    RecyclerView.Adapter<RecordAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvDetails: TextView = view.findViewById(R.id.tvDetails)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_record, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val record = records[position]
        val sdf = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
        
        holder.tvDate.text = sdf.format(Date(record.date))
        holder.tvAmount.text = String.format("%.2f L", record.waterSavedLiters)
        holder.tvDetails.text = String.format("Rainfall: %.1f mm", record.rainfallMm)
    }

    override fun getItemCount() = records.size
}
