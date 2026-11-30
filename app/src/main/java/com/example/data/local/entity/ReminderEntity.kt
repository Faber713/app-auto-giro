package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "reminders",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["vehicleId"]),
        Index(value = ["clientId"]),
        Index(value = ["predictedDueDate"])
    ]
)
data class ReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vehicleId: Long,
    val clientId: Long,
    val title: String,
    val description: String,
    val predictedDueDate: Long,
    val predictedDueKm: Int,
    val reminderType: String, // e.g. OIL_CHANGE, PREVENTIVE_REVISION
    val status: String = "PENDING", // PENDING, SENT_WHATSAPP, COMPLETED, DISMISSED
    val lastContactDate: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)
