package com.example.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class VehicleWithDetails(
    @Embedded
    val vehicle: VehicleEntity,

    @Relation(
        parentColumn = "clientId",
        entityColumn = "id"
    )
    val client: ClientEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "vehicleId"
    )
    val serviceRecords: List<ServiceRecordEntity> = emptyList(),

    @Relation(
        parentColumn = "id",
        entityColumn = "vehicleId"
    )
    val reminders: List<ReminderEntity> = emptyList()
)

data class ClientWithVehicles(
    @Embedded
    val client: ClientEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "clientId"
    )
    val vehicles: List<VehicleEntity> = emptyList()
)

data class ReminderWithDetails(
    @Embedded
    val reminder: ReminderEntity,

    @Relation(
        parentColumn = "vehicleId",
        entityColumn = "id"
    )
    val vehicle: VehicleEntity,

    @Relation(
        parentColumn = "clientId",
        entityColumn = "id"
    )
    val client: ClientEntity
)
