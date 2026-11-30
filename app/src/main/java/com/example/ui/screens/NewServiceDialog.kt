package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleWithDetails
import com.example.domain.model.MaskUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewServiceDialog(
    vehicleDetails: VehicleWithDetails,
    onDismiss: () -> Unit,
    onSaveService: (ServiceRecordEntity) -> Unit
) {
    val vehicle = vehicleDetails.vehicle
    val client = vehicleDetails.client

    val serviceSuggestions = listOf(
        "Troca de Óleo e Filtros",
        "Revisão Preventiva Geral",
        "Inspeção e Troca de Freios / Pastilhas",
        "Alinhamento e Balanceamento 3D",
        "Substituição de Correia Dentada e Tensor",
        "Troca de Velas de Ignição e Cabos",
        "Limpeza de Bicos e Injeção Eletrônica",
        "Troca de Fluido de Arrefecimento e Radiador",
        "Suspensão / Amortecedores e Buchas"
    )

    var expandedDropdown by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf(serviceSuggestions.first()) }
    var kmAtService by remember { mutableStateOf(vehicle.currentKm.toString()) }
    var description by remember { mutableStateOf("") }
    var replacedParts by remember { mutableStateOf("") }
    var laborCostText by remember { mutableStateOf("") }
    var partsCostText by remember { mutableStateOf("") }
    var warrantyDaysText by remember { mutableStateOf("90") }
    var mechanicNotes by remember { mutableStateOf("") }

    var titleError by remember { mutableStateOf<String?>(null) }
    var kmError by remember { mutableStateOf<String?>(null) }

    val laborCost = laborCostText.toDoubleOrNull() ?: 0.0
    val partsCost = partsCostText.toDoubleOrNull() ?: 0.0
    val totalCost = laborCost + partsCost

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Column {
                    Text(
                        text = "Nova Ordem de Serviço",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${vehicle.brand} ${vehicle.model} (${MaskUtils.displayPlate(vehicle.plate)}) • ${client.name}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                // Dropdown com sugestões de serviços automotivos
                ExposedDropdownMenuBox(
                    expanded = expandedDropdown,
                    onExpandedChange = { expandedDropdown = !expandedDropdown },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = {
                            title = it
                            if (it.isNotBlank()) titleError = null
                        },
                        label = { Text("Título do Serviço *") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        isError = titleError != null,
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                            .testTag("service_title_input")
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDropdown,
                        onDismissRequest = { expandedDropdown = false }
                    ) {
                        serviceSuggestions.forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(suggestion) },
                                onClick = {
                                    title = suggestion
                                    titleError = null
                                    expandedDropdown = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = kmAtService,
                        onValueChange = {
                            kmAtService = it.filter { c -> c.isDigit() }
                            if (it.isNotBlank()) kmError = null
                        },
                        label = { Text("KM na Execução *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = kmError != null,
                        supportingText = kmError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("service_km_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = warrantyDaysText,
                        onValueChange = { warrantyDaysText = it.filter { c -> c.isDigit() } },
                        label = { Text("Garantia (Dias)") },
                        placeholder = { Text("90") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("service_warranty_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição dos Serviços Executados") },
                    placeholder = { Text("Ex: Sangria completa, substituição pastilhas e teste em dinamômetro") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_description_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = replacedParts,
                    onValueChange = { replacedParts = it },
                    label = { Text("Peças e Insumos Utilizados") },
                    placeholder = { Text("Ex: 4L Óleo 5W30, Filtro Fram, Pastilhas Fras-le") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_parts_input")
                )

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = laborCostText,
                        onValueChange = { laborCostText = it },
                        label = { Text("Mão de Obra (R$)") },
                        placeholder = { Text("150.00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("service_labor_cost_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = partsCostText,
                        onValueChange = { partsCostText = it },
                        label = { Text("Peças (R$)") },
                        placeholder = { Text("280.00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("service_parts_cost_input")
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Total da O.S.: R$ ${"%.2f".format(totalCost)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.align(Alignment.End)
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = mechanicNotes,
                    onValueChange = { mechanicNotes = it },
                    label = { Text("Anotações do Mecânico / Pós-Venda") },
                    placeholder = { Text("Ex: Recomendar alinhamento na próxima troca") },
                    maxLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("service_mechanic_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var hasError = false
                    if (title.isBlank()) {
                        titleError = "Informe o título"
                        hasError = true
                    }
                    val parsedKm = kmAtService.toIntOrNull()
                    if (parsedKm == null || parsedKm < 0) {
                        kmError = "KM inválido"
                        hasError = true
                    }

                    if (!hasError) {
                        val record = ServiceRecordEntity(
                            vehicleId = vehicle.id,
                            serviceDate = System.currentTimeMillis(),
                            kmAtService = parsedKm ?: vehicle.currentKm,
                            title = title.trim(),
                            description = description.trim(),
                            replacedParts = replacedParts.trim(),
                            laborCost = laborCost,
                            partsCost = partsCost,
                            totalCost = totalCost,
                            warrantyDays = warrantyDaysText.toIntOrNull() ?: 90,
                            mechanicNotes = mechanicNotes.trim()
                        )
                        onSaveService(record)
                    }
                },
                modifier = Modifier.testTag("save_service_button")
            ) {
                Text("Registrar Serviço")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_service_button")
            ) {
                Text("Cancelar")
            }
        }
    )
}
