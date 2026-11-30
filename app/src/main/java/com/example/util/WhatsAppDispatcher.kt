package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.VehicleEntity
import com.example.domain.model.DateKmFormatter
import com.example.domain.model.MaskUtils
import java.net.URLEncoder

object WhatsAppDispatcher {

    /**
     * Monta uma mensagem de retenção personalizada e profissional
     */
    fun createReminderMessage(
        client: ClientEntity,
        vehicle: VehicleEntity,
        reminder: ReminderEntity,
        workshopName: String = "AutoGiro Oficina"
    ): String {
        val clientFirstName = client.name.split(" ").firstOrNull() ?: client.name
        val formattedPlate = MaskUtils.displayPlate(vehicle.plate)
        val formattedDate = DateKmFormatter.formatDate(reminder.predictedDueDate)
        val formattedKm = DateKmFormatter.formatKm(reminder.predictedDueKm)

        return """
            Olá, $clientFirstName! Tudo bem? Aqui é da $workshopName. 🚗🔧
            
            Notamos em nosso sistema que o seu *${vehicle.brand} ${vehicle.model}* (Placa: *$formattedPlate*) está se aproximando da revisão preventiva recomendada:
            
            🛠️ *Serviço:* ${reminder.title}
            📅 *Previsão:* $formattedDate
            🛣️ *Quilometragem prevista:* $formattedKm
            
            Cuidar do seu carro com antecedência evita surpresas no trânsito e protege o valor do seu veículo!
            
            Gostaria de verificar a disponibilidade e reservar um horário esta semana?
        """.trimIndent()
    }

    /**
     * Dispara o Intent nativo do Android diretamente para o contato no WhatsApp
     */
    fun sendWhatsAppMessage(
        context: Context,
        phoneNumber: String,
        message: String,
        onSuccess: (() -> Unit)? = null
    ) {
        val cleanNumber = MaskUtils.cleanPhone(phoneNumber)
        if (cleanNumber.length < 10) {
            Toast.makeText(context, "Telefone do cliente incompleto ou inválido.", Toast.LENGTH_SHORT).show()
            return
        }

        // Se o número não tem o DDI 55 (Brasil), adiciona
        val fullNumber = if (cleanNumber.startsWith("55") && cleanNumber.length in 12..13) {
            cleanNumber
        } else {
            "55$cleanNumber"
        }

        try {
            val encodedMessage = URLEncoder.encode(message, "UTF-8")
            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$fullNumber&text=$encodedMessage")
            val intent = Intent(Intent.ACTION_VIEW, uri)

            // Tenta priorizar o app do WhatsApp ou WhatsApp Business se instalados
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            onSuccess?.invoke()
        } catch (e: Exception) {
            try {
                // Fallback para navegador web
                val fallbackUri = Uri.parse("https://wa.me/$fullNumber?text=${URLEncoder.encode(message, "UTF-8")}")
                val fallbackIntent = Intent(Intent.ACTION_VIEW, fallbackUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
                onSuccess?.invoke()
            } catch (fallbackError: Exception) {
                Toast.makeText(context, "Não foi possível abrir o WhatsApp: ${fallbackError.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
