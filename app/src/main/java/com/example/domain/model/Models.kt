package com.example.domain.model

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ReminderStatus(val label: String) {
    PENDING("Pendente"),
    SENT_WHATSAPP("Enviado via WhatsApp"),
    COMPLETED("Concluído"),
    DISMISSED("Dispensado")
}

enum class ReminderType(val label: String, val defaultKmInterval: Int, val defaultMonthsInterval: Int) {
    OIL_CHANGE("Troca de Óleo e Filtro", 10000, 6),
    PREVENTIVE_REVISION("Revisão Preventiva Geral", 10000, 12),
    BRAKES("Inspeção de Freios / Pastilhas", 20000, 12),
    TIMING_BELT("Troca de Correia Dentada", 50000, 48),
    ALIGNMENT("Alinhamento e Balanceamento", 10000, 6),
    SPARK_PLUGS("Troca de Velas de Ignição", 30000, 24),
    COOLANT("Fluido de Arrefecimento", 30000, 24),
    CUSTOM("Serviço Personalizado", 10000, 6)
}

enum class UrgencyLevel(val label: String) {
    OVERDUE("Vencido"),
    WARNING("Atenção (Próximo)"),
    OK("Em dia")
}

object MaskUtils {
    /**
     * Formata e valida 'Ano Fab / Ano Modelo' (ex: 2010/2011)
     */
    fun formatYearFabMod(rawInput: String): String {
        val digits = rawInput.filter { it.isDigit() }.take(8)
        return when {
            digits.length <= 4 -> digits
            else -> "${digits.substring(0, 4)}/${digits.substring(4)}"
        }
    }

    fun isValidYearFabMod(input: String): Boolean {
        val cleaned = input.trim()
        val regex = Regex("""^(19|20)\d{2}/(19|20)\d{2}$""")
        return regex.matches(cleaned)
    }

    /**
     * Formata Placa Mercosul ou Padrão Antigo (ex: ABC-1234 ou ABC1D23)
     */
    fun formatPlate(rawInput: String): String {
        val cleaned = rawInput.uppercase(Locale.ROOT).replace(Regex("[^A-Z0-9]"), "").take(7)
        return cleaned
    }

    fun displayPlate(plate: String): String {
        val cleaned = formatPlate(plate)
        return if (cleaned.length == 7 && cleaned.matches(Regex("^[A-Z]{3}[0-9]{4}$"))) {
            "${cleaned.substring(0, 3)}-${cleaned.substring(3)}"
        } else {
            cleaned
        }
    }

    fun isValidPlate(plate: String): Boolean {
        val cleaned = formatPlate(plate)
        // Mercosul: LLLNLNN ou Antigo: LLLNNNN
        val mercosulRegex = Regex("^[A-Z]{3}[0-9][A-Z][0-9]{2}$")
        val antigoRegex = Regex("^[A-Z]{3}[0-9]{4}$")
        return mercosulRegex.matches(cleaned) || antigoRegex.matches(cleaned)
    }

    /**
     * Formata telefone celular brasileiro: (11) 98765-4321 ou fixo: (11) 3456-7890
     */
    fun formatPhone(rawInput: String): String {
        val digits = rawInput.filter { it.isDigit() }.take(11)
        return when {
            digits.isEmpty() -> ""
            digits.length <= 2 -> "($digits"
            digits.length <= 6 -> "(${digits.substring(0, 2)}) ${digits.substring(2)}"
            digits.length <= 10 -> "(${digits.substring(0, 2)}) ${digits.substring(2, 6)}-${digits.substring(6)}"
            else -> "(${digits.substring(0, 2)}) ${digits.substring(2, 7)}-${digits.substring(7)}"
        }
    }

    fun cleanPhone(phone: String): String {
        return phone.filter { it.isDigit() }
    }
}

object DateKmFormatter {
    private val dateFormatter = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR"))
    private val numberFormat = NumberFormat.getIntegerInstance(Locale("pt", "BR"))
    private val currencyFormat = NumberFormat.getCurrencyInstance(Locale("pt", "BR"))

    fun formatDate(timestamp: Long): String {
        if (timestamp <= 0) return "-"
        return dateFormatter.format(Date(timestamp))
    }

    fun formatKm(km: Int): String {
        return "${numberFormat.format(km)} km"
    }

    fun formatCurrency(value: Double): String {
        return currencyFormat.format(value)
    }
}
