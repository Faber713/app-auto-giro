package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.AppDatabase
import com.example.data.repository.AutoGiroRepository
import com.example.ui.screens.BackupScreen
import com.example.ui.screens.ClientVehicleFormDialog
import com.example.ui.screens.ClientsVehiclesScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NewServiceDialog
import com.example.ui.screens.ProntuarioScreen
import com.example.ui.screens.RemindersScreen
import com.example.ui.theme.AutoGiroTheme
import com.example.ui.viewmodel.AutoGiroViewModel
import com.example.ui.viewmodel.AutoGiroViewModelFactory

class MainActivity : ComponentActivity() {

    private val viewModel: AutoGiroViewModel by viewModels {
        val db = AppDatabase.getInstance(applicationContext)
        val repo = AutoGiroRepository(db)
        AutoGiroViewModelFactory(repo)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemDark) }

            AutoGiroTheme(darkTheme = isDarkTheme) {
                AutoGiroApp(
                    viewModel = viewModel,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AutoGiroApp(
    viewModel: AutoGiroViewModel,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val filteredVehicles by viewModel.filteredVehicles.collectAsStateWithLifecycle()
    val allClients by viewModel.allClients.collectAsStateWithLifecycle()
    val enrichedReminders by viewModel.enrichedReminders.collectAsStateWithLifecycle()
    val stats by viewModel.dashboardStats.collectAsStateWithLifecycle()

    val selectedVehicleForProntuario by viewModel.selectedVehicleForProntuario.collectAsStateWithLifecycle()
    val isClientVehicleFormOpen by viewModel.isClientVehicleFormOpen.collectAsStateWithLifecycle()
    val editingClient by viewModel.editingClient.collectAsStateWithLifecycle()
    val editingVehicle by viewModel.editingVehicle.collectAsStateWithLifecycle()

    val isNewServiceDialogOpen by viewModel.isNewServiceDialogOpen.collectAsStateWithLifecycle()
    val vehicleForNewService by viewModel.vehicleForNewService.collectAsStateWithLifecycle()
    val userMessage by viewModel.userFeedbackMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(userMessage) {
        userMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearFeedbackMessage()
        }
    }

    // Se estiver na tela de Prontuário Digital, exibe a tela cheia do Prontuário com botão de Impressão A4
    if (selectedVehicleForProntuario != null) {
        ProntuarioScreen(
            vehicleDetails = selectedVehicleForProntuario!!,
            onBack = { viewModel.closeProntuario() },
            onAddNewService = {
                viewModel.openNewServiceDialog(selectedVehicleForProntuario!!)
            }
        )
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "AutoGiro Pós-Venda",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    },
                    actions = {
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("toggle_theme_button")
                        ) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = "Alternar Tema",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 6.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { viewModel.selectTab(0) },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Início") },
                        label = { Text("Início") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_item_home")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { viewModel.selectTab(1) },
                        icon = {
                            val alertCount = stats.overdueRemindersCount + stats.upcomingRemindersCount
                            if (alertCount > 0) {
                                BadgedBox(badge = { Badge { Text("$alertCount") } }) {
                                    Icon(Icons.Default.Alarm, contentDescription = "Lembretes")
                                }
                            } else {
                                Icon(Icons.Default.Alarm, contentDescription = "Lembretes")
                            }
                        },
                        label = { Text("Lembretes") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_item_reminders")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { viewModel.selectTab(2) },
                        icon = { Icon(Icons.Default.People, contentDescription = "Clientes") },
                        label = { Text("Clientes") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_item_clients")
                    )

                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { viewModel.selectTab(3) },
                        icon = { Icon(Icons.Default.Storage, contentDescription = "Backup") },
                        label = { Text("Backup") },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier.testTag("nav_item_backup")
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> HomeScreen(
                        searchQuery = searchQuery,
                        onSearchQueryChanged = { viewModel.onSearchQueryChanged(it) },
                        stats = stats,
                        vehicles = filteredVehicles,
                        onOpenProntuario = { viewModel.openProntuario(it) },
                        onOpenNewService = { viewModel.openNewServiceDialog(it) },
                        onOpenNewCadastro = { viewModel.openClientVehicleForm() },
                        onGoToReminders = { viewModel.selectTab(1) }
                    )
                    1 -> RemindersScreen(
                        reminders = enrichedReminders,
                        onOpenProntuario = { viewModel.openProntuario(it) },
                        onMarkWhatsAppSent = { viewModel.markReminderWhatsAppSent(it) },
                        onMarkCompleted = { viewModel.markReminderCompleted(it) }
                    )
                    2 -> ClientsVehiclesScreen(
                        vehicles = filteredVehicles,
                        clients = allClients,
                        onOpenProntuario = { viewModel.openProntuario(it) },
                        onEditClientVehicle = { item ->
                            viewModel.openClientVehicleForm(item.client, item.vehicle)
                        },
                        onAddNewCadastro = { viewModel.openClientVehicleForm() },
                        onDeleteVehicle = { viewModel.deleteVehicle(it.vehicle) }
                    )
                    3 -> BackupScreen(
                        onExportBackup = { callback -> viewModel.exportBackup(callback) },
                        onImportBackup = { json, replace, callback ->
                            viewModel.importBackup(json, replace, callback)
                        },
                        onLoadSampleData = { viewModel.resetAndLoadSampleData() }
                    )
                }
            }
        }
    }

    // Modal de Cadastro Inteligente de Cliente & Veículo
    if (isClientVehicleFormOpen) {
        ClientVehicleFormDialog(
            initialClient = editingClient,
            initialVehicle = editingVehicle,
            onDismiss = { viewModel.closeClientVehicleForm() },
            onSave = { client, vehicle ->
                viewModel.saveClientAndVehicle(client, vehicle) {
                    viewModel.closeClientVehicleForm()
                }
            }
        )
    }

    // Modal de Registro de Nova Ordem de Serviço
    if (isNewServiceDialogOpen && vehicleForNewService != null) {
        NewServiceDialog(
            vehicleDetails = vehicleForNewService!!,
            onDismiss = { viewModel.closeNewServiceDialog() },
            onSaveService = { service ->
                viewModel.saveServiceRecord(service)
            }
        )
    }
}
