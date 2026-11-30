package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.VehicleWithDetails
import com.example.domain.model.DateKmFormatter
import com.example.domain.model.MaskUtils
import com.example.ui.components.MetricStatCard
import com.example.ui.components.PlateBadge
import com.example.ui.components.UniversalSearchBar
import com.example.ui.theme.StatusRed
import com.example.ui.theme.StatusYellow
import com.example.ui.viewmodel.DashboardStats
import com.example.util.WhatsAppDispatcher

@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    stats: DashboardStats,
    vehicles: List<VehicleWithDetails>,
    onOpenProntuario: (VehicleWithDetails) -> Unit,
    onOpenNewService: (VehicleWithDetails) -> Unit,
    onOpenNewCadastro: () -> Unit,
    onGoToReminders: () -> Unit
) {
    val context = LocalContext.current

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(10.dp))

                // Barra de Busca Rápida Universal (Placa ou Nome)
                UniversalSearchBar(
                    query = searchQuery,
                    onQueryChanged = onSearchQueryChanged,
                    placeholderText = "Filtrar por Placa (ex: BRA2E19) ou Nome do Cliente..."
                )
            }

            if (searchQuery.isEmpty()) {
                item {
                    // Resumo das métricas da oficina
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricStatCard(
                            title = "Veículos",
                            value = stats.totalVehicles.toString(),
                            icon = Icons.Default.DirectionsCar,
                            accentColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MetricStatCard(
                            title = "Clientes",
                            value = stats.totalClients.toString(),
                            icon = Icons.Default.People,
                            accentColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        MetricStatCard(
                            title = "Revisões Vencidas",
                            value = stats.overdueRemindersCount.toString(),
                            icon = Icons.Default.Warning,
                            accentColor = StatusRed,
                            modifier = Modifier.weight(1f),
                            onClick = onGoToReminders
                        )
                        MetricStatCard(
                            title = "Próximas (30d)",
                            value = stats.upcomingRemindersCount.toString(),
                            icon = Icons.Default.CalendarMonth,
                            accentColor = StatusYellow,
                            modifier = Modifier.weight(1f),
                            onClick = onGoToReminders
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (searchQuery.isEmpty()) "Frota & Clientes Ativos (${vehicles.size})" else "Resultados da Busca (${vehicles.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (vehicles.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.DirectionsCar,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(52.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (searchQuery.isNotEmpty()) "Nenhum veículo ou cliente encontrado com '$searchQuery'" else "Nenhum veículo cadastrado na oficina.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onOpenNewCadastro,
                                modifier = Modifier.testTag("empty_add_vehicle_button")
                            ) {
                                Text("Cadastrar Cliente e Veículo")
                            }
                        }
                    }
                }
            } else {
                items(vehicles, key = { it.vehicle.id }) { item ->
                    VehicleHomeCard(
                        vehicleDetails = item,
                        onOpenProntuario = { onOpenProntuario(item) },
                        onOpenNewService = { onOpenNewService(item) },
                        onSendWhatsApp = {
                            val clientFirstName = item.client.name.split(" ").firstOrNull() ?: item.client.name
                            val msg = "Olá $clientFirstName! Tudo bem? Aqui é da oficina AutoGiro. Como está o funcionamento do seu ${item.vehicle.brand} ${item.vehicle.model}? Estamos à disposição caso precise de revisão ou alinhamento!"
                            WhatsAppDispatcher.sendWhatsAppMessage(
                                context = context,
                                phoneNumber = item.client.phone,
                                message = msg
                            )
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(80.dp))
            }
        }

        // FAB para cadastro inteligente
        FloatingActionButton(
            onClick = onOpenNewCadastro,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp)
                .testTag("home_add_fab")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Add, contentDescription = "Novo Cadastro")
                Spacer(modifier = Modifier.width(6.dp))
                Text("Novo Cadastro", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun VehicleHomeCard(
    vehicleDetails: VehicleWithDetails,
    onOpenProntuario: () -> Unit,
    onOpenNewService: () -> Unit,
    onSendWhatsApp: () -> Unit
) {
    val v = vehicleDetails.vehicle
    val c = vehicleDetails.client
    val services = vehicleDetails.serviceRecords
    val lastService = services.maxByOrNull { it.serviceDate }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenProntuario() }
            .testTag("vehicle_card_${v.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${v.brand} ${v.model}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Ano: ${v.yearFabMod} • KM: ${DateKmFormatter.formatKm(v.currentKm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PlateBadge(plate = v.plate)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Linha com Cliente e Telefone
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Cliente: ${c.name}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = MaskUtils.formatPhone(c.phone),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (lastService != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Última OS: ${lastService.title} (${DateKmFormatter.formatDate(lastService.serviceDate)})",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontSize = 11.sp
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Divider()
            Spacer(modifier = Modifier.height(10.dp))

            // Ações rápidas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onSendWhatsApp,
                    modifier = Modifier.testTag("whatsapp_vehicle_btn_${v.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = Color(0xFF25D366),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp", color = MaterialTheme.colorScheme.onSurface)
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onOpenNewService,
                        modifier = Modifier.testTag("new_service_btn_${v.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("O.S.")
                    }

                    Button(
                        onClick = onOpenProntuario,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier.testTag("prontuario_vehicle_btn_${v.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Prontuário")
                    }
                }
            }
        }
    }
}
