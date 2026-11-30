package com.example.domain.engine

import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleEntity
import com.example.domain.model.ReminderType
import com.example.domain.model.UrgencyLevel
import java.util.Calendar
import kotlin.math.max

data class PredictionResult(
    val reminderType: ReminderType,
    val title: String,
    val predictedDueDate: Long,
    val predictedDueKm: Int,
    val limitingFactor: String, // "Quilometragem" ou "Tempo"
    val daysRemaining: Int,
    val kmRemaining: Int,
    val dailyKmRate: Double,
    val urgency: UrgencyLevel,
    val explanation: String
)

object PredictiveMaintenanceEngine {

    const val DEFAULT_DAILY_KM = 35.0 // Média nacional de rodagem (~12.500 km/ano)
    const val MIN_DAILY_KM = 5.0
    const val MAX_DAILY_KM = 250.0

    /**
     * Calcula a taxa média de rodagem diária (KM/dia) com base nos registros do histórico
     */
    fun calculateDailyKm(
        vehicle: VehicleEntity,
        serviceRecords: List<ServiceRecordEntity>
    ): Double {
        if (serviceRecords.size >= 2) {
            val sorted = serviceRecords.sortedBy { it.serviceDate }
            val oldest = sorted.first()
            val newest = sorted.last()

            val deltaKm = newest.kmAtService - oldest.kmAtService
            val deltaDays = max(1L, (newest.serviceDate - oldest.serviceDate) / (1000L * 60 * 60 * 24))

            if (deltaDays >= 5 && deltaKm > 0) {
                val rate = deltaKm.toDouble() / deltaDays.toDouble()
                return rate.coerceIn(MIN_DAILY_KM, MAX_DAILY_KM)
            }
        } else if (serviceRecords.size == 1) {
            val record = serviceRecords.first()
            val deltaKm = vehicle.currentKm - record.kmAtService
            val deltaDays = max(1L, (System.currentTimeMillis() - record.serviceDate) / (1000L * 60 * 60 * 24))

            if (deltaDays >= 5 && deltaKm > 0) {
                val rate = deltaKm.toDouble() / deltaDays.toDouble()
                return rate.coerceIn(MIN_DAILY_KM, MAX_DAILY_KM)
            }
        }

        // Se o veículo já tem um valor customizado salvo, utiliza ele
        return if (vehicle.dailyKmEstimated in MIN_DAILY_KM..MAX_DAILY_KM) {
            vehicle.dailyKmEstimated
        } else {
            DEFAULT_DAILY_KM
        }
    }

    /**
     * Estima a quilometragem atual do veículo baseada no tempo decorrido desde a última medição
     */
    fun estimateCurrentKm(vehicle: VehicleEntity, dailyKm: Double): Int {
        val now = System.currentTimeMillis()
        val daysElapsed = max(0L, (now - vehicle.lastKmUpdateDate) / (1000L * 60 * 60 * 24))
        return vehicle.currentKm + (daysElapsed * dailyKm).toInt()
    }

    /**
     * Motor preditivo principal: determina a próxima revisão ("o que vencer primeiro: tempo ou km")
     */
    fun predictRevision(
        vehicle: VehicleEntity,
        serviceRecords: List<ServiceRecordEntity>,
        reminderType: ReminderType
    ): PredictionResult {
        val now = System.currentTimeMillis()
        val dailyKm = calculateDailyKm(vehicle, serviceRecords)
        val currentEstimatedKm = estimateCurrentKm(vehicle, dailyKm)

        // Busca o último serviço do mesmo tipo ou com maior KM
        val lastMatchingService = serviceRecords
            .filter { record ->
                record.title.contains(reminderType.label, ignoreCase = true) ||
                        (reminderType == ReminderType.OIL_CHANGE && record.title.contains("óleo", ignoreCase = true)) ||
                        (reminderType == ReminderType.BRAKES && record.title.contains("freio", ignoreCase = true))
            }
            .maxByOrNull { it.serviceDate }

        val baseKm = lastMatchingService?.kmAtService ?: (vehicle.currentKm - (reminderType.defaultKmInterval / 2).coerceAtLeast(1000))
        val baseDate = lastMatchingService?.serviceDate ?: (now - (reminderType.defaultMonthsInterval * 15L * 24 * 60 * 60 * 1000))

        // Alvos
        val targetKm = baseKm + reminderType.defaultKmInterval
        val cal = Calendar.getInstance().apply {
            timeInMillis = baseDate
            add(Calendar.MONTH, reminderType.defaultMonthsInterval)
        }
        val targetDate = cal.timeInMillis

        // Cálculo por Quilometragem
        val kmRemaining = targetKm - currentEstimatedKm
        val daysByKm = if (dailyKm > 0) {
            (kmRemaining / dailyKm).toInt()
        } else {
            365
        }

        // Cálculo por Tempo
        val daysByDate = ((targetDate - now) / (1000L * 60 * 60 * 24)).toInt()

        // Regra de ouro da manutenção automotiva: o que vencer primeiro!
        val isKmFirst = daysByKm < daysByDate
        val winningDaysRemaining = minOf(daysByKm, daysByDate)

        val predictedDueDate = now + (winningDaysRemaining * 1000L * 60 * 60 * 24)
        val limitingFactor = if (isKmFirst) {
            "Quilometragem (Média: ${"%.1f".format(dailyKm)} km/dia)"
        } else {
            "Tempo (${reminderType.defaultMonthsInterval} meses)"
        }

        val urgency = when {
            winningDaysRemaining <= 0 || kmRemaining <= 0 -> UrgencyLevel.OVERDUE
            winningDaysRemaining <= 20 || kmRemaining <= 800 -> UrgencyLevel.WARNING
            else -> UrgencyLevel.OK
        }

        val explanation = when (urgency) {
            UrgencyLevel.OVERDUE -> "Atenção: Limite de ${if (isKmFirst) "quilometragem" else "tempo"} ultrapassado!"
            UrgencyLevel.WARNING -> "Previsão de vencimento em $winningDaysRemaining dias ou ${maxOf(0, kmRemaining)} km."
            UrgencyLevel.OK -> "Em dia. Próxima parada estimada em $winningDaysRemaining dias."
        }

        return PredictionResult(
            reminderType = reminderType,
            title = reminderType.label,
            predictedDueDate = predictedDueDate,
            predictedDueKm = targetKm,
            limitingFactor = limitingFactor,
            daysRemaining = winningDaysRemaining,
            kmRemaining = kmRemaining,
            dailyKmRate = dailyKm,
            urgency = urgency,
            explanation = explanation
        )
    }

    /**
     * Gera entidades ReminderEntity a partir dos cálculos preditivos
     */
    fun generateSmartReminders(
        vehicle: VehicleEntity,
        serviceRecords: List<ServiceRecordEntity>
    ): List<ReminderEntity> {
        val typesToMonitor = listOf(
            ReminderType.OIL_CHANGE,
            ReminderType.PREVENTIVE_REVISION,
            ReminderType.BRAKES,
            ReminderType.TIMING_BELT
        )

        return typesToMonitor.map { type ->
            val prediction = predictRevision(vehicle, serviceRecords, type)
            ReminderEntity(
                vehicleId = vehicle.id,
                clientId = vehicle.clientId,
                title = prediction.title,
                description = "${prediction.explanation} Limite: ${prediction.limitingFactor}.",
                predictedDueDate = prediction.predictedDueDate,
                predictedDueKm = prediction.predictedDueKm,
                reminderType = type.name,
                status = "PENDING"
            )
        }
    }
}
