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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.VehicleEntity
import com.example.domain.model.MaskUtils

@Composable
fun ClientVehicleFormDialog(
    initialClient: ClientEntity?,
    initialVehicle: VehicleEntity?,
    onDismiss: () -> Unit,
    onSave: (ClientEntity, VehicleEntity) -> Unit
) {
    // Client fields
    var clientName by remember { mutableStateOf(initialClient?.name ?: "") }
    var clientPhone by remember { mutableStateOf(initialClient?.phone ?: "") }
    var clientEmail by remember { mutableStateOf(initialClient?.email ?: "") }
    var clientNotes by remember { mutableStateOf(initialClient?.notes ?: "") }

    // Vehicle fields
    var vehicleBrand by remember { mutableStateOf(initialVehicle?.brand ?: "") }
    var vehicleModel by remember { mutableStateOf(initialVehicle?.model ?: "") }
    var vehiclePlate by remember { mutableStateOf(initialVehicle?.plate ?: "") }
    var vehicleYearFabMod by remember { mutableStateOf(initialVehicle?.yearFabMod ?: "") }
    var vehicleCurrentKm by remember { mutableStateOf(initialVehicle?.currentKm?.toString() ?: "") }
    var vehicleDailyKm by remember { mutableStateOf(initialVehicle?.dailyKmEstimated?.toString() ?: "35.0") }
    var vehicleNotes by remember { mutableStateOf(initialVehicle?.notes ?: "") }

    // Validation errors
    var nameError by remember { mutableStateOf<String?>(null) }
    var phoneError by remember { mutableStateOf<String?>(null) }
    var plateError by remember { mutableStateOf<String?>(null) }
    var yearError by remember { mutableStateOf<String?>(null) }
    var kmError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
        modifier = Modifier
            .fillMaxWidth(0.95f)
            .padding(vertical = 16.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.DirectionsCar,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )
                Text(
                    text = if (initialVehicle == null) "Cadastro Inteligente (Cliente & Veículo)" else "Editar Cliente & Veículo",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
            ) {
                // Seção Cliente
                Text(
                    text = "DADOS DO CLIENTE",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = clientName,
                    onValueChange = {
                        clientName = it
                        if (it.isNotBlank()) nameError = null
                    },
                    label = { Text("Nome Completo *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("client_name_input")
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = clientPhone,
                        onValueChange = {
                            clientPhone = MaskUtils.formatPhone(it)
                            if (MaskUtils.cleanPhone(it).length >= 10) phoneError = null
                        },
                        label = { Text("WhatsApp / Celular *") },
                        placeholder = { Text("(11) 98765-4321") },
                        leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        isError = phoneError != null,
                        supportingText = phoneError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("client_phone_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = clientEmail,
                        onValueChange = { clientEmail = it },
                        label = { Text("E-mail (opcional)") },
                        leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("client_email_input")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(12.dp))

                // Seção Veículo
                Text(
                    text = "DADOS DO VEÍCULO",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = vehicleBrand,
                        onValueChange = { vehicleBrand = it },
                        label = { Text("Marca (ex: Toyota)") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_brand_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = vehicleModel,
                        onValueChange = { vehicleModel = it },
                        label = { Text("Modelo (ex: Corolla 2.0) *") },
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_model_input")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = vehiclePlate,
                        onValueChange = {
                            vehiclePlate = MaskUtils.formatPlate(it)
                            if (MaskUtils.isValidPlate(it)) plateError = null
                        },
                        label = { Text("Placa (Mercosul/Antiga) *") },
                        placeholder = { Text("BRA2E19 ou ABC1234") },
                        isError = plateError != null,
                        supportingText = plateError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_plate_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Campo com Máscara Específica: 'Ano de Fabricação / Ano Modelo' (ex: 2010/2011)
                    OutlinedTextField(
                        value = vehicleYearFabMod,
                        onValueChange = {
                            vehicleYearFabMod = MaskUtils.formatYearFabMod(it)
                            if (MaskUtils.isValidYearFabMod(vehicleYearFabMod)) yearError = null
                        },
                        label = { Text("Ano Fab/Mod *") },
                        placeholder = { Text("2010/2011") },
                        leadingIcon = { Icon(Icons.Default.CalendarToday, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = yearError != null,
                        supportingText = {
                            Text(yearError ?: "Formato: AAAA/AAAA (ex: 2018/2019)")
                        },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_year_fab_mod_input")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = vehicleCurrentKm,
                        onValueChange = {
                            vehicleCurrentKm = it.filter { char -> char.isDigit() }
                            if (it.isNotBlank()) kmError = null
                        },
                        label = { Text("KM Atual *") },
                        placeholder = { Text("ex: 75000") },
                        leadingIcon = { Icon(Icons.Default.Speed, contentDescription = null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        isError = kmError != null,
                        supportingText = kmError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_km_input")
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    OutlinedTextField(
                        value = vehicleDailyKm,
                        onValueChange = { vehicleDailyKm = it },
                        label = { Text("KM Médio/Dia") },
                        placeholder = { Text("35.0") },
                        supportingText = { Text("Média nacional: ~35 km") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_daily_km_input")
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = vehicleNotes,
                    onValueChange = { vehicleNotes = it },
                    label = { Text("Observações Técnicas do Veículo") },
                    placeholder = { Text("Ex: barulho no freio, óleo especial 0W20") },
                    maxLines = 3,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_notes_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    var hasError = false
                    if (clientName.isBlank()) {
                        nameError = "Informe o nome do cliente"
                        hasError = true
                    }
                    val cleanPhone = MaskUtils.cleanPhone(clientPhone)
                    if (cleanPhone.length < 10) {
                        phoneError = "Telefone incompleto"
                        hasError = true
                    }
                    if (!MaskUtils.isValidPlate(vehiclePlate)) {
                        plateError = "Placa inválida"
                        hasError = true
                    }
                    if (!MaskUtils.isValidYearFabMod(vehicleYearFabMod)) {
                        yearError = "Use o padrão 2010/2011"
                        hasError = true
                    }
                    val parsedKm = vehicleCurrentKm.toIntOrNull()
                    if (parsedKm == null || parsedKm < 0) {
                        kmError = "KM inválido"
                        hasError = true
                    }

                    if (!hasError) {
                        val client = (initialClient ?: ClientEntity(name = "", phone = "")).copy(
                            name = clientName.trim(),
                            phone = clientPhone.trim(),
                            email = clientEmail.trim(),
                            notes = clientNotes.trim()
                        )
                        val vehicle = (initialVehicle ?: VehicleEntity(
                            clientId = 0L,
                            brand = "",
                            model = "",
                            plate = "",
                            yearFabMod = "",
                            currentKm = 0
                        )).copy(
                            brand = vehicleBrand.trim().ifEmpty { "Outro" },
                            model = vehicleModel.trim().ifEmpty { "Veículo" },
                            plate = MaskUtils.formatPlate(vehiclePlate),
                            yearFabMod = vehicleYearFabMod.trim(),
                            currentKm = parsedKm ?: 0,
                            dailyKmEstimated = vehicleDailyKm.toDoubleOrNull() ?: 35.0,
                            notes = vehicleNotes.trim()
                        )
                        onSave(client, vehicle)
                    }
                },
                modifier = Modifier.testTag("save_client_vehicle_button")
            ) {
                Text("Salvar Cadastro")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("cancel_form_button")
            ) {
                Text("Cancelar")
            }
        }
    )
}
