package com.example.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ReminderWithDetails
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY predictedDueDate ASC")
    fun getAllReminders(): Flow<List<ReminderEntity>>

    @Transaction
    @Query("SELECT * FROM reminders WHERE status != 'DISMISSED' ORDER BY predictedDueDate ASC")
    fun getActiveRemindersWithDetails(): Flow<List<ReminderWithDetails>>

    @Transaction
    @Query("SELECT * FROM reminders ORDER BY predictedDueDate ASC")
    fun getAllRemindersWithDetails(): Flow<List<ReminderWithDetails>>

    @Transaction
    @Query("SELECT * FROM reminders WHERE vehicleId = :vehicleId ORDER BY predictedDueDate ASC")
    fun getRemindersForVehicle(vehicleId: Long): Flow<List<ReminderWithDetails>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: ReminderEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(reminders: List<ReminderEntity>): List<Long>

    @Update
    suspend fun updateReminder(reminder: ReminderEntity)

    @Query("UPDATE reminders SET status = :status, lastContactDate = :contactDate WHERE id = :id")
    suspend fun updateReminderStatus(id: Long, status: String, contactDate: Long? = null)

    @Delete
    suspend fun deleteReminder(reminder: ReminderEntity)

    @Query("DELETE FROM reminders WHERE id = :id")
    suspend fun deleteReminderById(id: Long)

    @Query("DELETE FROM reminders WHERE vehicleId = :vehicleId AND reminderType = :type AND status = 'PENDING'")
    suspend fun deletePendingRemindersForVehicle(vehicleId: Long, type: String)

    @Query("SELECT * FROM reminders")
    suspend fun getAllRemindersList(): List<ReminderEntity>

    @Query("DELETE FROM reminders")
    suspend fun deleteAll()
}
