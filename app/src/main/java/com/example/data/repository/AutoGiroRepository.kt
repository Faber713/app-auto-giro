package com.example.data.repository

import com.example.data.backup.BackupManager
import com.example.data.backup.BackupStats
import com.example.data.local.AppDatabase
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ReminderWithDetails
import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleWithDetails
import com.example.domain.engine.PredictiveMaintenanceEngine
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AutoGiroRepository(private val db: AppDatabase) {

    private val backupManager = BackupManager(db)

    val allVehiclesWithDetails: Flow<List<VehicleWithDetails>> =
        db.vehicleDao().getAllVehiclesWithDetails()

    val allClients: Flow<List<ClientEntity>> =
        db.clientDao().getAllClients()

    val activeReminders: Flow<List<ReminderWithDetails>> =
        db.reminderDao().getActiveRemindersWithDetails()

    fun getVehicleWithDetailsFlow(vehicleId: Long): Flow<VehicleWithDetails?> =
        db.vehicleDao().getVehicleWithDetailsFlow(vehicleId)

    suspend fun getVehicleWithDetails(vehicleId: Long): VehicleWithDetails? =
        db.vehicleDao().getVehicleWithDetails(vehicleId)

    /**
     * Busca Rápida Universal: filtra reativamente por Placa do veículo ou Nome do cliente
     */
    fun searchVehiclesAndClients(query: String): Flow<List<VehicleWithDetails>> {
        val trimmed = query.trim().uppercase()
        return allVehiclesWithDetails.map { list ->
            if (trimmed.isEmpty()) {
                list
            } else {
                list.filter { item ->
                    item.vehicle.plate.uppercase().contains(trimmed) ||
                            item.vehicle.model.uppercase().contains(trimmed) ||
                            item.vehicle.brand.uppercase().contains(trimmed) ||
                            item.client.name.uppercase().contains(trimmed) ||
                            item.client.phone.contains(trimmed)
                }
            }
        }
    }

    suspend fun saveClient(client: ClientEntity): Long {
        return if (client.id == 0L) {
            db.clientDao().insertClient(client)
        } else {
            db.clientDao().updateClient(client)
            client.id
        }
    }

    suspend fun saveVehicle(vehicle: VehicleEntity): Long {
        val id = if (vehicle.id == 0L) {
            db.vehicleDao().insertVehicle(vehicle)
        } else {
            db.vehicleDao().updateVehicle(vehicle)
            vehicle.id
        }
        recalculateVehicleReminders(id)
        return id
    }

    suspend fun saveServiceRecord(service: ServiceRecordEntity): Long {
        val id = if (service.id == 0L) {
            db.serviceRecordDao().insertServiceRecord(service)
        } else {
            db.serviceRecordDao().updateServiceRecord(service)
            service.id
        }

        // Atualiza a KM atual do veículo caso a KM do serviço seja mais recente/maior
        val vehicle = db.vehicleDao().getVehicleById(service.vehicleId)
        if (vehicle != null && service.kmAtService >= vehicle.currentKm) {
            val records = db.serviceRecordDao().getServiceRecordsForVehicleList(vehicle.id)
            val newDailyRate = PredictiveMaintenanceEngine.calculateDailyKm(vehicle, records)
            db.vehicleDao().updateVehicleMileage(
                vehicleId = vehicle.id,
                newKm = service.kmAtService,
                updateDate = service.serviceDate,
                newDailyRate = newDailyRate
            )
        }

        recalculateVehicleReminders(service.vehicleId)
        return id
    }

    suspend fun recalculateVehicleReminders(vehicleId: Long) {
        val vehicle = db.vehicleDao().getVehicleById(vehicleId) ?: return
        val records = db.serviceRecordDao().getServiceRecordsForVehicleList(vehicleId)
        val smartReminders = PredictiveMaintenanceEngine.generateSmartReminders(vehicle, records)

        // Limpa lembretes pendentes anteriores deste veículo para recalcular os novos prazos
        for (r in smartReminders) {
            db.reminderDao().deletePendingRemindersForVehicle(vehicleId, r.reminderType)
            db.reminderDao().insertReminder(r)
        }
    }

    suspend fun updateReminderStatus(reminderId: Long, status: String, contactDate: Long? = null) {
        db.reminderDao().updateReminderStatus(reminderId, status, contactDate)
    }

    suspend fun deleteClient(client: ClientEntity) {
        db.clientDao().deleteClient(client)
    }

    suspend fun deleteVehicle(vehicle: VehicleEntity) {
        db.vehicleDao().deleteVehicle(vehicle)
    }

    suspend fun deleteServiceRecord(serviceRecord: ServiceRecordEntity) {
        db.serviceRecordDao().deleteServiceRecord(serviceRecord)
        recalculateVehicleReminders(serviceRecord.vehicleId)
    }

    suspend fun exportBackupJson(): String = backupManager.exportToJson()

    suspend fun importBackupJson(jsonString: String, replaceAll: Boolean): BackupStats =
        backupManager.importFromJson(jsonString, replaceAll)

    suspend fun loadSampleData() = backupManager.populateSampleData()
}
