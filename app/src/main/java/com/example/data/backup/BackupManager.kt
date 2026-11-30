package com.example.data.backup

import com.example.data.local.AppDatabase
import com.example.data.local.entity.ClientEntity
import com.example.data.local.entity.ReminderEntity
import com.example.data.local.entity.ServiceRecordEntity
import com.example.data.local.entity.VehicleEntity
import com.example.domain.engine.PredictiveMaintenanceEngine
import org.json.JSONArray
import org.json.JSONObject

data class BackupStats(
    val clientsCount: Int,
    val vehiclesCount: Int,
    val servicesCount: Int,
    val remindersCount: Int,
    val exportedAt: Long
)

class BackupManager(private val db: AppDatabase) {

    suspend fun exportToJson(): String {
        val clients = db.clientDao().getAllClientsList()
        val vehicles = db.vehicleDao().getAllVehiclesList()
        val services = db.serviceRecordDao().getAllServiceRecordsList()
        val reminders = db.reminderDao().getAllRemindersList()

        val root = JSONObject()
        root.put("version", 1)
        root.put("appName", "AutoGiro Pós-Venda")
        root.put("exportedAt", System.currentTimeMillis())

        val clientsArray = JSONArray()
        clients.forEach { c ->
            val obj = JSONObject()
            obj.put("id", c.id)
            obj.put("name", c.name)
            obj.put("phone", c.phone)
            obj.put("email", c.email)
            obj.put("notes", c.notes)
            obj.put("createdAt", c.createdAt)
            clientsArray.put(obj)
        }
        root.put("clients", clientsArray)

        val vehiclesArray = JSONArray()
        vehicles.forEach { v ->
            val obj = JSONObject()
            obj.put("id", v.id)
            obj.put("clientId", v.clientId)
            obj.put("brand", v.brand)
            obj.put("model", v.model)
            obj.put("plate", v.plate)
            obj.put("yearFabMod", v.yearFabMod)
            obj.put("currentKm", v.currentKm)
            obj.put("lastKmUpdateDate", v.lastKmUpdateDate)
            obj.put("dailyKmEstimated", v.dailyKmEstimated)
            obj.put("notes", v.notes)
            vehiclesArray.put(obj)
        }
        root.put("vehicles", vehiclesArray)

        val servicesArray = JSONArray()
        services.forEach { s ->
            val obj = JSONObject()
            obj.put("id", s.id)
            obj.put("vehicleId", s.vehicleId)
            obj.put("serviceDate", s.serviceDate)
            obj.put("kmAtService", s.kmAtService)
            obj.put("title", s.title)
            obj.put("description", s.description)
            obj.put("replacedParts", s.replacedParts)
            obj.put("laborCost", s.laborCost)
            obj.put("partsCost", s.partsCost)
            obj.put("totalCost", s.totalCost)
            obj.put("warrantyDays", s.warrantyDays)
            obj.put("recommendedNextKm", s.recommendedNextKm ?: JSONObject.NULL)
            obj.put("recommendedNextMonths", s.recommendedNextMonths ?: JSONObject.NULL)
            obj.put("mechanicNotes", s.mechanicNotes)
            servicesArray.put(obj)
        }
        root.put("services", servicesArray)

        val remindersArray = JSONArray()
        reminders.forEach { r ->
            val obj = JSONObject()
            obj.put("id", r.id)
            obj.put("vehicleId", r.vehicleId)
            obj.put("clientId", r.clientId)
            obj.put("title", r.title)
            obj.put("description", r.description)
            obj.put("predictedDueDate", r.predictedDueDate)
            obj.put("predictedDueKm", r.predictedDueKm)
            obj.put("reminderType", r.reminderType)
            obj.put("status", r.status)
            obj.put("lastContactDate", r.lastContactDate ?: JSONObject.NULL)
            obj.put("createdAt", r.createdAt)
            remindersArray.put(obj)
        }
        root.put("reminders", remindersArray)

        return root.toString(2)
    }

    suspend fun importFromJson(jsonString: String, replaceAll: Boolean = false): BackupStats {
        val root = JSONObject(jsonString)
        val clientsArray = root.optJSONArray("clients") ?: JSONArray()
        val vehiclesArray = root.optJSONArray("vehicles") ?: JSONArray()
        val servicesArray = root.optJSONArray("services") ?: JSONArray()
        val remindersArray = root.optJSONArray("reminders") ?: JSONArray()

        if (replaceAll) {
            db.reminderDao().deleteAll()
            db.serviceRecordDao().deleteAll()
            db.vehicleDao().deleteAll()
            db.clientDao().deleteAll()
        }

        val clients = mutableListOf<ClientEntity>()
        for (i in 0 until clientsArray.length()) {
            val obj = clientsArray.getJSONObject(i)
            clients.add(
                ClientEntity(
                    id = obj.optLong("id", 0L),
                    name = obj.getString("name"),
                    phone = obj.getString("phone"),
                    email = obj.optString("email", ""),
                    notes = obj.optString("notes", ""),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }
        db.clientDao().insertAll(clients)

        val vehicles = mutableListOf<VehicleEntity>()
        for (i in 0 until vehiclesArray.length()) {
            val obj = vehiclesArray.getJSONObject(i)
            vehicles.add(
                VehicleEntity(
                    id = obj.optLong("id", 0L),
                    clientId = obj.getLong("clientId"),
                    brand = obj.getString("brand"),
                    model = obj.getString("model"),
                    plate = obj.getString("plate"),
                    yearFabMod = obj.getString("yearFabMod"),
                    currentKm = obj.getInt("currentKm"),
                    lastKmUpdateDate = obj.optLong("lastKmUpdateDate", System.currentTimeMillis()),
                    dailyKmEstimated = obj.optDouble("dailyKmEstimated", 35.0),
                    notes = obj.optString("notes", "")
                )
            )
        }
        db.vehicleDao().insertAll(vehicles)

        val services = mutableListOf<ServiceRecordEntity>()
        for (i in 0 until servicesArray.length()) {
            val obj = servicesArray.getJSONObject(i)
            services.add(
                ServiceRecordEntity(
                    id = obj.optLong("id", 0L),
                    vehicleId = obj.getLong("vehicleId"),
                    serviceDate = obj.getLong("serviceDate"),
                    kmAtService = obj.getInt("kmAtService"),
                    title = obj.getString("title"),
                    description = obj.optString("description", ""),
                    replacedParts = obj.optString("replacedParts", ""),
                    laborCost = obj.optDouble("laborCost", 0.0),
                    partsCost = obj.optDouble("partsCost", 0.0),
                    totalCost = obj.optDouble("totalCost", 0.0),
                    warrantyDays = obj.optInt("warrantyDays", 90),
                    recommendedNextKm = if (obj.isNull("recommendedNextKm")) null else obj.optInt("recommendedNextKm"),
                    recommendedNextMonths = if (obj.isNull("recommendedNextMonths")) null else obj.optInt("recommendedNextMonths"),
                    mechanicNotes = obj.optString("mechanicNotes", "")
                )
            )
        }
        db.serviceRecordDao().insertAll(services)

        val reminders = mutableListOf<ReminderEntity>()
        for (i in 0 until remindersArray.length()) {
            val obj = remindersArray.getJSONObject(i)
            reminders.add(
                ReminderEntity(
                    id = obj.optLong("id", 0L),
                    vehicleId = obj.getLong("vehicleId"),
                    clientId = obj.getLong("clientId"),
                    title = obj.getString("title"),
                    description = obj.optString("description", ""),
                    predictedDueDate = obj.getLong("predictedDueDate"),
                    predictedDueKm = obj.getInt("predictedDueKm"),
                    reminderType = obj.getString("reminderType"),
                    status = obj.optString("status", "PENDING"),
                    lastContactDate = if (obj.isNull("lastContactDate")) null else obj.optLong("lastContactDate"),
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            )
        }
        db.reminderDao().insertAll(reminders)

        return BackupStats(
            clientsCount = clients.size,
            vehiclesCount = vehicles.size,
            servicesCount = services.size,
            remindersCount = reminders.size,
            exportedAt = root.optLong("exportedAt", System.currentTimeMillis())
        )
    }

    /**
     * Gera base inicial de demonstração realista para avaliação imediata da oficina
     */
    suspend fun populateSampleData() {
        val now = System.currentTimeMillis()
        val oneDay = 1000L * 60 * 60 * 24

        // 1. Clientes
        val c1Id = db.clientDao().insertClient(
            ClientEntity(
                name = "Carlos Eduardo Santos",
                phone = "(11) 98765-4321",
                email = "carlos.santos@email.com",
                notes = "Cliente assíduo, usa o carro para viagens frequentes."
            )
        )
        val c2Id = db.clientDao().insertClient(
            ClientEntity(
                name = "Mariana Alencar Ribeiro",
                phone = "(11) 97123-9876",
                email = "mariana.ribeiro@email.com",
                notes = "Prefere contato pelo WhatsApp no período da tarde."
            )
        )
        val c3Id = db.clientDao().insertClient(
            ClientEntity(
                name = "Roberto Mendes de Lima",
                phone = "(11) 99456-1122",
                email = "roberto.frota@mendes.com.br",
                notes = "Veículo utilitário de trabalho diário."
            )
        )

        // 2. Veículos
        val v1Id = db.vehicleDao().insertVehicle(
            VehicleEntity(
                clientId = c1Id,
                brand = "Toyota",
                model = "Corolla 2.0 XEi",
                plate = "BRA2E19",
                yearFabMod = "2020/2021",
                currentKm = 59200,
                lastKmUpdateDate = now - (15 * oneDay),
                dailyKmEstimated = 42.0,
                notes = "Câmbio CVT revisado na concessionária até os 40k."
            )
        )

        val v2Id = db.vehicleDao().insertVehicle(
            VehicleEntity(
                clientId = c2Id,
                brand = "Chevrolet",
                model = "Onix Plus 1.0 Turbo",
                plate = "ABC1D23",
                yearFabMod = "2021/2022",
                currentKm = 38400,
                lastKmUpdateDate = now - (5 * oneDay),
                dailyKmEstimated = 32.0,
                notes = "Reclamação de ruído leve na suspensão dianteira direita."
            )
        )

        val v3Id = db.vehicleDao().insertVehicle(
            VehicleEntity(
                clientId = c3Id,
                brand = "Fiat",
                model = "Strada Endurance 1.4",
                plate = "KTM4589",
                yearFabMod = "2019/2020",
                currentKm = 94800,
                lastKmUpdateDate = now - (2 * oneDay),
                dailyKmEstimated = 65.0,
                notes = "Troca periódica de correia e velas essencial para trabalho."
            )
        )

        // 3. Serviços Históricos
        // Corolla
        db.serviceRecordDao().insertServiceRecord(
            ServiceRecordEntity(
                vehicleId = v1Id,
                serviceDate = now - (180 * oneDay),
                kmAtService = 49000,
                title = "Revisão Preventiva & Troca de Óleo",
                description = "Troca completa do óleo 0W20 e todos os filtros.",
                replacedParts = "4L Óleo Sintético 0W20, Filtro de Óleo, Filtro de Ar do Motor, Filtro de Cabine",
                laborCost = 150.0,
                partsCost = 380.0,
                totalCost = 530.0,
                warrantyDays = 90,
                recommendedNextKm = 59000,
                recommendedNextMonths = 6,
                mechanicNotes = "Veículo em perfeito estado mecânico."
            )
        )
        db.serviceRecordDao().insertServiceRecord(
            ServiceRecordEntity(
                vehicleId = v1Id,
                serviceDate = now - (350 * oneDay),
                kmAtService = 40500,
                title = "Inspeção e Troca de Pastilhas de Freio",
                description = "Substituição do jogo dianteiro de pastilhas cerâmicas e sangria de fluido DOT 4.",
                replacedParts = "Jogo Pastilhas Cobreq Cerâmica, 500ml Fluido DOT4",
                laborCost = 180.0,
                partsCost = 290.0,
                totalCost = 470.0,
                warrantyDays = 180,
                recommendedNextKm = 70000,
                recommendedNextMonths = 24,
                mechanicNotes = "Discos de freio dentro da espessura limite de tolerância."
            )
        )

        // Onix
        db.serviceRecordDao().insertServiceRecord(
            ServiceRecordEntity(
                vehicleId = v2Id,
                serviceDate = now - (140 * oneDay),
                kmAtService = 30000,
                title = "Troca de Óleo Dexos1 Gen2 e Alinhamento",
                description = "Lubrificante homologado GM turbo, filtro e alinhamento 3D com balanceamento.",
                replacedParts = "Óleo 5W30 Dexos1 Gen2, Filtro Óleo GM, Chumbos de balanceamento",
                laborCost = 130.0,
                partsCost = 310.0,
                totalCost = 440.0,
                warrantyDays = 90,
                recommendedNextKm = 40000,
                recommendedNextMonths = 6
            )
        )

        // Strada
        db.serviceRecordDao().insertServiceRecord(
            ServiceRecordEntity(
                vehicleId = v3Id,
                serviceDate = now - (220 * oneDay),
                kmAtService = 78000,
                title = "Kit Correia Dentada e Tensor",
                description = "Troca preventiva da correia de sincronismo e tensor móvel Gates.",
                replacedParts = "Kit Correia Gates + Tensor, Correia de Acessórios",
                laborCost = 250.0,
                partsCost = 320.0,
                totalCost = 570.0,
                warrantyDays = 180,
                recommendedNextKm = 128000,
                recommendedNextMonths = 36
            )
        )
        db.serviceRecordDao().insertServiceRecord(
            ServiceRecordEntity(
                vehicleId = v3Id,
                serviceDate = now - (90 * oneDay),
                kmAtService = 88000,
                title = "Troca de Óleo 15W40 e Velas",
                description = "Substituição do óleo semi-sintético, filtro e velas de ignição NGK.",
                replacedParts = "4L Óleo Selenia 15W40, Filtro Óleo, Jogo de Velas NGK BKR6E",
                laborCost = 120.0,
                partsCost = 260.0,
                totalCost = 380.0,
                warrantyDays = 90,
                recommendedNextKm = 98000,
                recommendedNextMonths = 6
            )
        )

        // 4. Lembretes Preditivos Automáticos
        val vehiclesList = db.vehicleDao().getAllVehiclesList()
        for (v in vehiclesList) {
            val records = db.serviceRecordDao().getServiceRecordsForVehicleList(v.id)
            val smartReminders = PredictiveMaintenanceEngine.generateSmartReminders(v, records)
            smartReminders.forEach { r ->
                db.reminderDao().insertReminder(r)
            }
        }
    }
}
