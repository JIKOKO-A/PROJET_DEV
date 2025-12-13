package com.ringsizer.app.ui.profile

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.ringsizer.app.R
import com.ringsizer.app.data.model.Measurement
import java.text.SimpleDateFormat

class MeasurementsAdapter(
    private val dateFormat: SimpleDateFormat,
    private val onItemClick: (Measurement) -> Unit
) : ListAdapter<Measurement, MeasurementsAdapter.MeasurementViewHolder>(MeasurementDiffCallback()) {
    
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeasurementViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_measurement, parent, false)
        return MeasurementViewHolder(view)
    }
    
    override fun onBindViewHolder(holder: MeasurementViewHolder, position: Int) {
        holder.bind(getItem(position), dateFormat, onItemClick)
    }
    
    class MeasurementViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val ivIcon: ImageView = itemView.findViewById(R.id.ivIcon)
        private val tvType: TextView = itemView.findViewById(R.id.tvType)
        private val tvSize: TextView = itemView.findViewById(R.id.tvSize)
        private val tvDetails: TextView = itemView.findViewById(R.id.tvDetails)
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        
        fun bind(measurement: Measurement, dateFormat: SimpleDateFormat, onItemClick: (Measurement) -> Unit) {
            val iconRes = if (measurement.type == "ring") {
                android.R.drawable.ic_menu_view
            } else {
                android.R.drawable.ic_menu_recent_history
            }
            ivIcon.setImageResource(iconRes)
            
            tvType.text = if (measurement.type == "ring") "Ring Size" else "Bracelet Size"
            tvSize.text = "${measurement.size} ${measurement.unit}"
            
            val details = if (measurement.type == "ring" && measurement.convertedSizes != null) {
                val usSize = measurement.convertedSizes["size_us"]?.toString() ?: ""
                val euSize = measurement.convertedSizes["size_eu"]?.toString() ?: ""
                "US: $usSize, EU: $euSize"
            } else if (measurement.type == "bracelet" && measurement.convertedSizes != null) {
                val braceletCm = measurement.convertedSizes["bracelet_circumference_cm"]?.toString() ?: ""
                "Circumference: ${braceletCm} cm"
            } else {
                ""
            }
            tvDetails.text = details
            
            try {
                val date = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault())
                    .parse(measurement.createdAt)
                tvDate.text = date?.let { dateFormat.format(it) } ?: measurement.createdAt
            } catch (e: Exception) {
                tvDate.text = measurement.createdAt
            }
            
            itemView.setOnClickListener {
                onItemClick(measurement)
            }
        }
    }
    
    class MeasurementDiffCallback : DiffUtil.ItemCallback<Measurement>() {
        override fun areItemsTheSame(oldItem: Measurement, newItem: Measurement): Boolean {
            return oldItem.id == newItem.id
        }
        
        override fun areContentsTheSame(oldItem: Measurement, newItem: Measurement): Boolean {
            return oldItem == newItem
        }
    }
}

