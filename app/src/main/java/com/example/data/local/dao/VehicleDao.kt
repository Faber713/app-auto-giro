package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface VehicleDao {
    @Query("SELECT * FROM vehicles ORDER BY brand ASC, model ASC")
    fun getAllVehicles(): Flow<List<VehicleEntity>>

    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getVehicleById(id: Long): VehicleEntity?

    @Query("SELECT * FROM vehicles WHERE clientId = :clientId")
    fun getVehiclesByClient(clientId: Long): Flow<List<VehicleEntity>>

    @Transaction
    @Query("SELECT * FROM vehicles ORDER BY model ASC")
    fun getAllVehiclesWithDetails(): Flow<List<VehicleWithDetails>>

    @Transaction
    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    suspend fun getVehicleWithDetails(id: Long): VehicleWithDetails?

    @Transaction
    @Query("SELECT * FROM vehicles WHERE id = :id LIMIT 1")
    fun getVehicleWithDetailsFlow(id: Long): Flow<VehicleWithDetails?>

    @Query("SELECT * FROM vehicles WHERE plate = :plate LIMIT 1")
    suspend fun getVehicleByPlate(plate: String): VehicleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVehicle(vehicle: VehicleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vehicles: List<VehicleEntity>): List<Long>

    @Update
    suspend fun updateVehicle(vehicle: VehicleEntity)

    @Query("UPDATE vehicles SET currentKm = :newKm, lastKmUpdateDate = :updateDate, dailyKmEstimated = :newDailyRate WHERE id = :vehicleId")
    suspend fun updateVehicleMileage(vehicleId: Long, newKm: Int, updateDate: Long, newDailyRate: Double)

    @Delete
    suspend fun deleteVehicle(vehicle: VehicleEntity)

    @Query("DELETE FROM vehicles WHERE id = :id")
    suspend fun deleteVehicleById(id: Long)

    @Query("SELECT * FROM vehicles")
    suspend fun getAllVehiclesList(): List<VehicleEntity>

    @Query("DELETE FROM vehicles")
    suspend fun deleteAll()
}
