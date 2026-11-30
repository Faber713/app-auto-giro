package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "service_records",
    foreignKeys = [
        ForeignKey(
            entity = VehicleEntity::class,
            parentColumns = ["id"],
            childColumns = ["vehicleId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["vehicleId"]),
        Index(value = ["serviceDate"])
    ]
)
data class ServiceRecordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val vehicleId: Long,
    val serviceDate: Long = System.currentTimeMillis(),
    val kmAtService: Int,
    val title: String,
    val description: String,
    val replacedParts: String = "",
    val laborCost: Double = 0.0,
    val partsCost: Double = 0.0,
    val totalCost: Double = 0.0,
    val warrantyDays: Int = 90,
    val recommendedNextKm: Int? = null,
    val recommendedNextMonths: Int? = null,
    val mechanicNotes: String = ""
)
