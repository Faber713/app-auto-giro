package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.local.entity.ServiceRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ServiceRecordDao {
    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY serviceDate DESC")
    fun getServiceRecordsForVehicle(vehicleId: Long): Flow<List<ServiceRecordEntity>>

    @Query("SELECT * FROM service_records WHERE vehicleId = :vehicleId ORDER BY serviceDate DESC")
    suspend fun getServiceRecordsForVehicleList(vehicleId: Long): List<ServiceRecordEntity>

    @Query("SELECT * FROM service_records ORDER BY serviceDate DESC")
    fun getAllServiceRecords(): Flow<List<ServiceRecordEntity>>

    @Query("SELECT * FROM service_records WHERE id = :id LIMIT 1")
    suspend fun getServiceRecordById(id: Long): ServiceRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServiceRecord(serviceRecord: ServiceRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<ServiceRecordEntity>): List<Long>

    @Update
    suspend fun updateServiceRecord(serviceRecord: ServiceRecordEntity)

    @Delete
    suspend fun deleteServiceRecord(serviceRecord: ServiceRecordEntity)

    @Query("DELETE FROM service_records WHERE id = :id")
    suspend fun deleteServiceRecordById(id: Long)

    @Query("SELECT * FROM service_records")
    suspend fun getAllServiceRecordsList(): List<ServiceRecordEntity>

    @Query("DELETE FROM service_records")
    suspend fun deleteAll()
}
