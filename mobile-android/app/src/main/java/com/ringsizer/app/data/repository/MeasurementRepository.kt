package com.ringsizer.app.data.repository

import com.ringsizer.app.data.local.AppDatabase
import com.ringsizer.app.data.local.MeasurementEntity
import com.ringsizer.app.data.model.Measurement
import com.ringsizer.app.data.model.MeasurementRequest
import com.ringsizer.app.data.remote.ApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class MeasurementRepository(
    private val apiService: ApiService,
    private val database: AppDatabase
) {
    
    suspend fun saveMeasurement(measurement: MeasurementRequest): Result<Measurement> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.api.saveMeasurement(measurement)
                if (response.isSuccessful && response.body() != null) {
                    val savedMeasurement = response.body()!!.data
                    
                    // Save to local database
                    val entity = MeasurementEntity(
                        serverId = savedMeasurement.id,
                        userId = savedMeasurement.userId,
                        type = savedMeasurement.type,
                        size = savedMeasurement.size,
                        unit = savedMeasurement.unit,
                        diameterMm = savedMeasurement.diameterMm,
                        circumferenceMm = savedMeasurement.circumferenceMm,
                        convertedSizes = savedMeasurement.convertedSizes,
                        notes = savedMeasurement.notes,
                        createdAt = savedMeasurement.createdAt,
                        synced = true
                    )
                    database.measurementDao().insertMeasurement(entity)
                    
                    Result.success(savedMeasurement)
                } else {
                    // Save locally for later sync
                    val entity = MeasurementEntity(
                        userId = null,
                        type = measurement.type,
                        size = 0.0, // Will be calculated
                        unit = if (measurement.type == "ring") "US" else "cm",
                        diameterMm = measurement.diameterMm,
                        circumferenceMm = measurement.circumferenceMm,
                        notes = measurement.notes,
                        createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()),
                        synced = false
                    )
                    database.measurementDao().insertMeasurement(entity)
                    
                    Result.failure(Exception("Failed to save measurement"))
                }
            } catch (e: Exception) {
                // Save locally for later sync
                val entity = MeasurementEntity(
                    userId = null,
                    type = measurement.type,
                    size = 0.0,
                    unit = if (measurement.type == "ring") "US" else "cm",
                    diameterMm = measurement.diameterMm,
                    circumferenceMm = measurement.circumferenceMm,
                    notes = measurement.notes,
                    createdAt = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", java.util.Locale.getDefault()).format(java.util.Date()),
                    synced = false
                )
                database.measurementDao().insertMeasurement(entity)
                
                Result.failure(e)
            }
        }
    }
    
    suspend fun getMeasurements(type: String? = null): Result<List<Measurement>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.api.getMeasurements(type)
                if (response.isSuccessful && response.body() != null) {
                    val measurements = response.body()!!.data
                    
                    // Sync to local database
                    measurements.forEach { measurement ->
                        val entity = MeasurementEntity(
                            serverId = measurement.id,
                            userId = measurement.userId,
                            type = measurement.type,
                            size = measurement.size,
                            unit = measurement.unit,
                            diameterMm = measurement.diameterMm,
                            circumferenceMm = measurement.circumferenceMm,
                            convertedSizes = measurement.convertedSizes,
                            notes = measurement.notes,
                            createdAt = measurement.createdAt,
                            synced = true
                        )
                        database.measurementDao().insertMeasurement(entity)
                    }
                    
                    Result.success(measurements)
                } else {
                    // Get from local database - this returns a Flow, would need to collect
                    // For now, return failure as we need cached data from API
                    Result.failure(Exception("Failed to fetch measurements"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
    
    fun getLocalMeasurements(type: String? = null): Flow<List<Measurement>> {
        val flow = if (type != null) {
            database.measurementDao().getMeasurementsByType(type)
        } else {
            database.measurementDao().getAllMeasurements()
        }
        
        return flow.map { entities ->
            entities.map { entity ->
                Measurement(
                    id = entity.serverId ?: entity.id,
                    userId = entity.userId,
                    type = entity.type,
                    size = entity.size,
                    unit = entity.unit,
                    diameterMm = entity.diameterMm,
                    circumferenceMm = entity.circumferenceMm,
                    convertedSizes = entity.convertedSizes,
                    notes = entity.notes,
                    createdAt = entity.createdAt
                )
            }
        }
    }
}

