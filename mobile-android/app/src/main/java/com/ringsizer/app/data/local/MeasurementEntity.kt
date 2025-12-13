package com.ringsizer.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val serverId: Int? = null,
    val userId: Int? = null,
    val type: String,
    val size: Double,
    val unit: String,
    val diameterMm: Double? = null,
    val circumferenceMm: Double? = null,
    val convertedSizes: Map<String, Any>? = null,
    val notes: String? = null,
    val createdAt: String,
    val synced: Boolean = false
)

