package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.entity.ReminderWithDetails
import com.example.data.local.entity.VehicleWithDetails
import com.example.domain.model.DateKmFormatter
import com.example.domain.model.MaskUtils
import com.example.domain.model.UrgencyLevel
import com.example.ui.components.PlateBadge
import com.example.ui.components.UrgencyBadge
import com.example.ui.viewmodel.ReminderItemUi
import com.example.util.WhatsAppDispatcher

@Composable
fun RemindersScreen(
    reminders: List<ReminderItemUi>,
    onOpenProntuario: (VehicleWithDetails) -> Unit,
    onMarkWhatsAppSent: (Long) -> Unit,
    onMarkCompleted: (Long) -> Unit
) {
    val context = LocalContext.current
    var selectedFilter by remember { mutableStateOf("ALL") } // ALL, OVERDUE, UPCOMING
    var reminderForWhatsAppPreview by remember { mutableStateOf<ReminderItemUi?>(null) }

    val filteredReminders = remember(reminders, selectedFilter) {
        when (selectedFilter) {
            "OVERDUE" -> reminders.filter { it.urgency == UrgencyLevel.OVERDUE }
            "UPCOMING" -> reminders.filter { it.urgency == UrgencyLevel.WARNING }
            else -> reminders
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        // Cabeçalho da tela de Lembretes Preditivos
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Motor Preditivo de Pós-Venda",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Previsão inteligente: tempo vs. km de rodagem",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chips de Filtro
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = selectedFilter == "ALL",
                onClick = { selectedFilter = "ALL" },
                label = { Text("Todos (${reminders.size})") },
                modifier = Modifier.testTag("filter_all_reminders")
            )
            FilterChip(
                selected = selectedFilter == "OVERDUE",
                onClick = { selectedFilter = "OVERDUE" },
                label = { Text("Vencidos (${reminders.count { it.urgency == UrgencyLevel.OVERDUE }})") },
                modifier = Modifier.testTag("filter_overdue_reminders")
            )
            FilterChip(
                selected = selectedFilter == "UPCOMING",
                onClick = { selectedFilter = "UPCOMING" },
                label = { Text("Próximos (${reminders.count { it.urgency == UrgencyLevel.WARNING }})") },
                modifier = Modifier.testTag("filter_upcoming_reminders")
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (filteredReminders.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.NotificationsActive,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Nenhum lembrete nesta categoria.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Os lembretes são calculados automaticamente conforme a taxa de rodagem diária dos carros.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(filteredReminders, key = { it.reminderWithDetails.reminder.id }) { item ->
                    ReminderCard(
                        item = item,
                        onSendWhatsAppClick = {
                            reminderForWhatsAppPreview = item
                        },
                        onMarkCompletedClick = {
                            onMarkCompleted(item.reminderWithDetails.reminder.id)
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(72.dp))
                }
            }
        }
    }

    // Modal de Prévia e Disparo Direto do WhatsApp
    reminderForWhatsAppPreview?.let { item ->
        val client = item.reminderWithDetails.client
        val vehicle = item.reminderWithDetails.vehicle
        val reminder = item.reminderWithDetails.reminder
        val message = remember(item) {
            WhatsAppDispatcher.createReminderMessage(client, vehicle, reminder)
        }

        AlertDialog(
            onDismissRequest = { reminderForWhatsAppPreview = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = Color(0xFF25D366),
                        modifier = Modifier.padding(end = 8.dp)
                    )
                    Text("Disparo via WhatsApp")
                }
            },
            text = {
                Column {
                    Text(
                        text = "Destinatário: ${client.name} (${MaskUtils.formatPhone(client.phone)})",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        WhatsAppDispatcher.sendWhatsAppMessage(
                            context = context,
                            phoneNumber = client.phone,
                            message = message,
                            onSuccess = {
                                onMarkWhatsAppSent(reminder.id)
                            }
                        )
                        reminderForWhatsAppPreview = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                    modifier = Modifier.testTag("confirm_send_whatsapp_button")
                ) {
                    Text("Abrir no WhatsApp", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { reminderForWhatsAppPreview = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
fun ReminderCard(
    item: ReminderItemUi,
    onSendWhatsAppClick: () -> Unit,
    onMarkCompletedClick: () -> Unit
) {
    val r = item.reminderWithDetails.reminder
    val v = item.reminderWithDetails.vehicle
    val c = item.reminderWithDetails.client

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reminder_card_${r.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Topo do Card: Título e Status de Urgência
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = r.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                UrgencyBadge(urgency = item.urgency)
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Veículo e Cliente
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "${v.brand} ${v.model}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Cliente: ${c.name} • ${MaskUtils.formatPhone(c.phone)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                PlateBadge(plate = v.plate)
            }

            Spacer(modifier = Modifier.height(8.dp))
            Divider()
            Spacer(modifier = Modifier.height(8.dp))

            // Detalhes do Motor Preditivo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    .padding(10.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Previsão: ${DateKmFormatter.formatDate(r.predictedDueDate)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Meta: ${DateKmFormatter.formatKm(r.predictedDueKm)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = if (item.daysRemaining <= 0) {
                            "Status: Vencido há ${-item.daysRemaining} dias!"
                        } else {
                            "Prazo: Faltam ${item.daysRemaining} dias (${maxOf(0, item.kmRemaining)} km restantes)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (item.daysRemaining <= 0) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Text(
                        text = "Critério limitante: ${item.limitingFactor}",
                        style = MaterialTheme.typography.bodySmall,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Botões de Ação
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onMarkCompletedClick,
                    modifier = Modifier.testTag("complete_reminder_button_${r.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Concluir")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = onSendWhatsAppClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF25D366)
                    ),
                    modifier = Modifier.testTag("whatsapp_button_${r.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Send,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (r.status == "SENT_WHATSAPP") "Reenviar WhatsApp" else "Disparar WhatsApp",
                        color = Color.White
                    )
                }
            }
        }
    }
}
