package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.BackupStats
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.ReminderWithDetails
import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleEntity
import com.example.data.local.entity.VehicleWithDetails
import com.example.data.repository.AutoGiroRepository
import com.example.domain.engine.PredictiveMaintenanceEngine
import com.example.domain.model.ReminderType
import com.example.domain.model.UrgencyLevel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DashboardStats(
    val totalClients: Int = 0,
    val totalVehicles: Int = 0,
    val overdueRemindersCount: Int = 0,
    val upcomingRemindersCount: Int = 0
)

data class ReminderItemUi(
    val reminderWithDetails: ReminderWithDetails,
    val urgency: UrgencyLevel,
    val daysRemaining: Int,
    val kmRemaining: Int,
    val limitingFactor: String
)

class AutoGiroViewModel(private val repository: AutoGiroRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab = _selectedTab.asStateFlow()

    private val _userFeedbackMessage = MutableStateFlow<String?>(null)
    val userFeedbackMessage = _userFeedbackMessage.asStateFlow()

    private val _selectedVehicleForProntuario = MutableStateFlow<VehicleWithDetails?>(null)
    val selectedVehicleForProntuario = _selectedVehicleForProntuario.asStateFlow()

    // Form states
    private val _isClientVehicleFormOpen = MutableStateFlow(false)
    val isClientVehicleFormOpen = _isClientVehicleFormOpen.asStateFlow()

    private val _editingClient = MutableStateFlow<ClientEntity?>(null)
    val editingClient = _editingClient.asStateFlow()

    private val _editingVehicle = MutableStateFlow<VehicleEntity?>(null)
    val editingVehicle = _editingVehicle.asStateFlow()

    private val _isNewServiceDialogOpen = MutableStateFlow(false)
    val isNewServiceDialogOpen = _isNewServiceDialogOpen.asStateFlow()

    private val _vehicleForNewService = MutableStateFlow<VehicleWithDetails?>(null)
    val vehicleForNewService = _vehicleForNewService.asStateFlow()

    // Filtered list of vehicles by universal search (Placa / Nome)
    val filteredVehicles: StateFlow<List<VehicleWithDetails>> = combine(
        repository.allVehiclesWithDetails,
        _searchQuery
    ) { list, query ->
        val trimmed = query.trim().uppercase()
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
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allClients: StateFlow<List<ClientEntity>> = repository.allClients
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Enriched reminders with real-time urgency calculations
    val enrichedReminders: StateFlow<List<ReminderItemUi>> = repository.activeReminders
        .combine(repository.allVehiclesWithDetails) { reminders, vehicles ->
            val now = System.currentTimeMillis()
            reminders.map { r ->
                val vehicleDetails = vehicles.find { it.vehicle.id == r.vehicle.id }
                val records = vehicleDetails?.serviceRecords ?: emptyList()
                val reminderType = try {
                    ReminderType.valueOf(r.reminder.reminderType)
                } catch (e: Exception) {
                    ReminderType.PREVENTIVE_REVISION
                }

                val prediction = PredictiveMaintenanceEngine.predictRevision(
                    vehicle = r.vehicle,
                    serviceRecords = records,
                    reminderType = reminderType
                )

                val daysRemaining = ((r.reminder.predictedDueDate - now) / (1000L * 60 * 60 * 24)).toInt()
                val kmRemaining = r.reminder.predictedDueKm - r.vehicle.currentKm

                ReminderItemUi(
                    reminderWithDetails = r,
                    urgency = prediction.urgency,
                    daysRemaining = daysRemaining,
                    kmRemaining = kmRemaining,
                    limitingFactor = prediction.limitingFactor
                )
            }.sortedWith(
                compareBy<ReminderItemUi> {
                    when (it.urgency) {
                        UrgencyLevel.OVERDUE -> 0
                        UrgencyLevel.WARNING -> 1
                        UrgencyLevel.OK -> 2
                    }
                }.thenBy { it.daysRemaining }
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dashboard overall statistics
    val dashboardStats: StateFlow<DashboardStats> = combine(
        repository.allClients,
        repository.allVehiclesWithDetails,
        enrichedReminders
    ) { clients, vehicles, reminders ->
        val overdue = reminders.count { it.urgency == UrgencyLevel.OVERDUE }
        val warning = reminders.count { it.urgency == UrgencyLevel.WARNING }
        DashboardStats(
            totalClients = clients.size,
            totalVehicles = vehicles.size,
            overdueRemindersCount = overdue,
            upcomingRemindersCount = warning
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    init {
        // Automatically checks if database is empty on first boot to pre-load sample workshop data
        viewModelScope.launch {
            repository.allClients.collect { clients ->
                if (clients.isEmpty()) {
                    repository.loadSampleData()
                }
            }
        }
    }

    fun onSearchQueryChanged(newQuery: String) {
        _searchQuery.value = newQuery
    }

    fun selectTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun clearFeedbackMessage() {
        _userFeedbackMessage.value = null
    }

    fun openClientVehicleForm(client: ClientEntity? = null, vehicle: VehicleEntity? = null) {
        _editingClient.value = client
        _editingVehicle.value = vehicle
        _isClientVehicleFormOpen.value = true
    }

    fun closeClientVehicleForm() {
        _editingClient.value = null
        _editingVehicle.value = vehicleForNewService.value?.vehicle
        _isClientVehicleFormOpen.value = false
    }

    fun saveClientAndVehicle(
        client: ClientEntity,
        vehicle: VehicleEntity,
        onComplete: () -> Unit
    ) {
        viewModelScope.launch {
            val clientId = repository.saveClient(client)
            val vehicleToSave = vehicle.copy(clientId = clientId)
            repository.saveVehicle(vehicleToSave)
            _userFeedbackMessage.value = "Cliente e veículo salvos com sucesso!"
            closeClientVehicleForm()
            onComplete()
        }
    }

    fun openNewServiceDialog(vehicleDetails: VehicleWithDetails) {
        _vehicleForNewService.value = vehicleDetails
        _isNewServiceDialogOpen.value = true
    }

    fun closeNewServiceDialog() {
        _vehicleForNewService.value = null
        _isNewServiceDialogOpen.value = false
    }

    fun saveServiceRecord(service: ServiceRecordEntity) {
        viewModelScope.launch {
            repository.saveServiceRecord(service)
            _userFeedbackMessage.value = "Ordem de serviço cadastrada e quilometragem atualizada!"
            closeNewServiceDialog()
        }
    }

    fun markReminderWhatsAppSent(reminderId: Long) {
        viewModelScope.launch {
            repository.updateReminderStatus(
                reminderId = reminderId,
                status = "SENT_WHATSAPP",
                contactDate = System.currentTimeMillis()
            )
            _userFeedbackMessage.value = "Lembrete marcado como enviado via WhatsApp!"
        }
    }

    fun markReminderCompleted(reminderId: Long) {
        viewModelScope.launch {
            repository.updateReminderStatus(
                reminderId = reminderId,
                status = "COMPLETED",
                contactDate = System.currentTimeMillis()
            )
            _userFeedbackMessage.value = "Lembrete marcado como concluído!"
        }
    }

    fun openProntuario(vehicleDetails: VehicleWithDetails) {
        _selectedVehicleForProntuario.value = vehicleDetails
    }

    fun closeProntuario() {
        _selectedVehicleForProntuario.value = null
    }

    fun exportBackup(onExportReady: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportBackupJson()
            onExportReady(json)
            _userFeedbackMessage.value = "Backup gerado com sucesso!"
        }
    }

    fun importBackup(jsonString: String, replaceAll: Boolean, onResult: (BackupStats?) -> Unit) {
        viewModelScope.launch {
            try {
                val stats = repository.importBackupJson(jsonString, replaceAll)
                _userFeedbackMessage.value = "Backup importado com sucesso! (${stats.vehiclesCount} veículos atualizados)"
                onResult(stats)
            } catch (e: Exception) {
                _userFeedbackMessage.value = "Erro ao importar backup: Formato JSON inválido."
                onResult(null)
            }
        }
    }

    fun resetAndLoadSampleData() {
        viewModelScope.launch {
            repository.loadSampleData()
            _userFeedbackMessage.value = "Dados de demonstração recarregados com sucesso!"
        }
    }

    fun deleteVehicle(vehicle: VehicleEntity) {
        viewModelScope.launch {
            repository.deleteVehicle(vehicle)
            _userFeedbackMessage.value = "Veículo removido."
        }
    }
}

class AutoGiroViewModelFactory(private val repository: AutoGiroRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AutoGiroViewModel::class.java)) {
            return AutoGiroViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
