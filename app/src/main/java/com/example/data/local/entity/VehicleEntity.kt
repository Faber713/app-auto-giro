package com.example.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "vehicles",
    foreignKeys = [
        ForeignKey(
            entity = ClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["clientId"]),
        Index(value = ["plate"], unique = true)
    ]
)
data class VehicleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val clientId: Long,
    val brand: String,
    val model: String,
    val plate: String,
    val yearFabMod: String, // ex: "2010/2011"
    val currentKm: Int,
    val lastKmUpdateDate: Long = System.currentTimeMillis(),
    val dailyKmEstimated: Double = 35.0,
    val notes: String = ""
)
