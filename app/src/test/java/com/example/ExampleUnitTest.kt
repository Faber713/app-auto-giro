package com.example

import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleEntity
import com.example.domain.engine.PredictiveMaintenanceEngine
import com.example.domain.model.MaskUtils
import com.example.domain.model.ReminderType
import com.example.domain.model.UrgencyLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testYearFabModMaskAndValidation() {
        // Formatação inteligente
        assertEquals("2010/2011", MaskUtils.formatYearFabMod("20102011"))
        assertEquals("2010", MaskUtils.formatYearFabMod("2010"))
        assertEquals("2018/2019", MaskUtils.formatYearFabMod("2018/2019"))

        // Validação estrita
        assertTrue(MaskUtils.isValidYearFabMod("2010/2011"))
        assertTrue(MaskUtils.isValidYearFabMod("2023/2024"))
        assertTrue(MaskUtils.isValidYearFabMod("1998/1999"))
        assertFalse(MaskUtils.isValidYearFabMod("20102011"))
        assertFalse(MaskUtils.isValidYearFabMod("2010/"))
        assertFalse(MaskUtils.isValidYearFabMod("ABCD/2020"))
    }

    @Test
    fun testPlateFormattingAndValidation() {
        // Padrão Mercosul
        assertTrue(MaskUtils.isValidPlate("BRA2E19"))
        assertTrue(MaskUtils.isValidPlate("bra2e19"))

        // Padrão Antigo
        assertTrue(MaskUtils.isValidPlate("ABC1234"))
        assertTrue(MaskUtils.isValidPlate("ABC-1234"))

        // Exibição formatada
        assertEquals("ABC-1234", MaskUtils.displayPlate("ABC1234"))
        assertEquals("BRA2E19", MaskUtils.displayPlate("BRA2E19"))
    }

    @Test
    fun testPredictiveEngineDailyKmCalculation() {
        val vehicle = VehicleEntity(
            id = 1L,
            clientId = 1L,
            brand = "Fiat",
            model = "Strada",
            plate = "ABC1234",
            yearFabMod = "2020/2021",
            currentKm = 50000,
            lastKmUpdateDate = System.currentTimeMillis(),
            dailyKmEstimated = 35.0
        )

        val oneDay = 1000L * 60 * 60 * 24
        val now = System.currentTimeMillis()

        // 2 serviços com 100 dias de diferença e 4.000 km rodados = 40 km/dia
        val records = listOf(
            ServiceRecordEntity(
                vehicleId = 1L,
                serviceDate = now - (100 * oneDay),
                kmAtService = 46000,
                title = "Troca de Óleo",
                description = ""
            ),
            ServiceRecordEntity(
                vehicleId = 1L,
                serviceDate = now,
                kmAtService = 50000,
                title = "Troca de Óleo e Filtros",
                description = ""
            )
        )

        val dailyKm = PredictiveMaintenanceEngine.calculateDailyKm(vehicle, records)
        assertEquals(40.0, dailyKm, 1.0)
    }

    @Test
    fun testPredictiveEngineWinningFactor() {
        val now = System.currentTimeMillis()
        val vehicle = VehicleEntity(
            id = 1L,
            clientId = 1L,
            brand = "Toyota",
            model = "Corolla",
            plate = "BRA2E19",
            yearFabMod = "2021/2022",
            currentKm = 59000,
            lastKmUpdateDate = now,
            dailyKmEstimated = 50.0 // 50 km/dia
        )

        // Última troca de óleo aos 50.000 km há 30 dias atrás
        val records = listOf(
            ServiceRecordEntity(
                vehicleId = 1L,
                serviceDate = now - (30L * 24 * 60 * 60 * 1000),
                kmAtService = 50000,
                title = "Troca de Óleo",
                description = ""
            )
        )

        // Meta de óleo: 10.000 km (60.000 km) ou 6 meses (180 dias)
        // KM restante: 60.000 - 59.000 = 1.000 km
        // Dias por KM: 1.000 / 50 = 20 dias
        // Dias por Tempo: 180 - 30 = 150 dias
        // Vencedor: QUILOMETRAGEM (20 dias < 150 dias)
        val prediction = PredictiveMaintenanceEngine.predictRevision(
            vehicle = vehicle,
            serviceRecords = records,
            reminderType = ReminderType.OIL_CHANGE
        )

        assertTrue("Deveria vencer por quilometragem", prediction.limitingFactor.contains("Quilometragem"))
        assertEquals(UrgencyLevel.WARNING, prediction.urgency)
    }
}
