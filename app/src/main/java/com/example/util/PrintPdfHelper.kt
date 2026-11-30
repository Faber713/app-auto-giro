package com.example.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import com.example.data.local.entity.VehicleWithDetails
import com.example.domain.model.DateKmFormatter
import com.example.domain.model.MaskUtils

object PrintPdfHelper {

    /**
     * Gera o código HTML estruturado e estilizado para folha A4
     */
    fun buildProntuarioHtml(details: VehicleWithDetails, workshopName: String = "AutoGiro Pós-Venda"): String {
        val vehicle = details.vehicle
        val client = details.client
        val services = details.serviceRecords.sortedByDescending { it.serviceDate }
        val formattedPlate = MaskUtils.displayPlate(vehicle.plate)

        val totalSpent = services.sumOf { it.totalCost }

        val servicesHtml = if (services.isEmpty()) {
            """<tr><td colspan="6" style="text-align:center; padding: 16px; color: #64748b;">Nenhum registro de manutenção arquivado até o momento.</td></tr>"""
        } else {
            services.joinToString("\n") { s ->
                """
                <tr>
                    <td style="font-weight: 600;">${DateKmFormatter.formatDate(s.serviceDate)}</td>
                    <td style="font-weight: 600; color: #0284c7;">${DateKmFormatter.formatKm(s.kmAtService)}</td>
                    <td><strong>${escapeHtml(s.title)}</strong><br/><span style="color:#64748b; font-size:11px;">${escapeHtml(s.description)}</span></td>
                    <td style="font-size:11px;">${escapeHtml(s.replacedParts.ifEmpty { "-" })}</td>
                    <td style="text-align:center;">${s.warrantyDays} dias</td>
                    <td style="text-align:right; font-weight: 600;">${DateKmFormatter.formatCurrency(s.totalCost)}</td>
                </tr>
                """.trimIndent()
            }
        }

        return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta charset="utf-8">
            <title>Prontuário Digital - $formattedPlate</title>
            <style>
                @page {
                    size: A4 portrait;
                    margin: 12mm 15mm;
                }
                body {
                    font-family: -apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
                    color: #0f172a;
                    background: #ffffff;
                    margin: 0;
                    padding: 0;
                    font-size: 12px;
                    line-height: 1.4;
                }
                .header {
                    border-bottom: 2px solid #ea580c;
                    padding-bottom: 12px;
                    margin-bottom: 16px;
                    display: flex;
                    justify-content: space-between;
                    align-items: center;
                }
                .title {
                    font-size: 20px;
                    font-weight: 800;
                    color: #ea580c;
                    text-transform: uppercase;
                    letter-spacing: 0.5px;
                }
                .subtitle {
                    font-size: 11px;
                    color: #475569;
                }
                .badge-plate {
                    background: #0284c7;
                    color: white;
                    padding: 4px 12px;
                    border-radius: 4px;
                    font-size: 16px;
                    font-weight: bold;
                    letter-spacing: 1px;
                    display: inline-block;
                }
                .grid {
                    display: table;
                    width: 100%;
                    margin-bottom: 16px;
                }
                .row {
                    display: table-row;
                }
                .col {
                    display: table-cell;
                    width: 50%;
                    vertical-align: top;
                    padding-right: 12px;
                }
                .card {
                    background: #f8fafc;
                    border: 1px solid #e2e8f0;
                    border-radius: 6px;
                    padding: 10px 12px;
                }
                .card-title {
                    font-size: 11px;
                    font-weight: 700;
                    color: #64748b;
                    text-transform: uppercase;
                    margin-bottom: 6px;
                    border-bottom: 1px dashed #cbd5e1;
                    padding-bottom: 3px;
                }
                .info-item {
                    margin-bottom: 3px;
                }
                .info-item strong {
                    color: #334155;
                }
                table {
                    width: 100%;
                    border-collapse: collapse;
                    margin-top: 10px;
                    font-size: 11px;
                }
                th {
                    background: #f1f5f9;
                    color: #334155;
                    font-weight: 700;
                    text-align: left;
                    padding: 8px 6px;
                    border-top: 1px solid #cbd5e1;
                    border-bottom: 2px solid #cbd5e1;
                }
                td {
                    padding: 8px 6px;
                    border-bottom: 1px solid #e2e8f0;
                    vertical-align: top;
                }
                .total-bar {
                    margin-top: 12px;
                    text-align: right;
                    font-size: 13px;
                    padding: 8px 12px;
                    background: #f8fafc;
                    border-radius: 4px;
                    border: 1px solid #e2e8f0;
                }
                .footer {
                    margin-top: 32px;
                    padding-top: 12px;
                    border-top: 1px solid #cbd5e1;
                    font-size: 10px;
                    color: #64748b;
                    display: flex;
                    justify-content: space-between;
                }
                .signatures {
                    margin-top: 40px;
                    display: table;
                    width: 100%;
                }
                .sig-box {
                    display: table-cell;
                    width: 50%;
                    text-align: center;
                    padding: 0 20px;
                }
                .sig-line {
                    border-top: 1px solid #94a3b8;
                    margin-bottom: 4px;
                }
            </style>
        </head>
        <body>
            <div class="header">
                <div>
                    <div class="title">Prontuário Digital de Manutenção</div>
                    <div class="subtitle">$workshopName • Gestão de Pós-Venda Automotiva</div>
                </div>
                <div>
                    <span class="badge-plate">$formattedPlate</span>
                </div>
            </div>

            <div class="grid">
                <div class="row">
                    <div class="col">
                        <div class="card">
                            <div class="card-title">Dados do Veículo</div>
                            <div class="info-item"><strong>Veículo:</strong> ${escapeHtml(vehicle.brand)} ${escapeHtml(vehicle.model)}</div>
                            <div class="info-item"><strong>Placa:</strong> $formattedPlate</div>
                            <div class="info-item"><strong>Ano Fab/Mod:</strong> ${escapeHtml(vehicle.yearFabMod)}</div>
                            <div class="info-item"><strong>Quilometragem Atual:</strong> ${DateKmFormatter.formatKm(vehicle.currentKm)}</div>
                            <div class="info-item"><strong>Média Diária Estimada:</strong> ${"%.1f".format(vehicle.dailyKmEstimated)} km/dia</div>
                        </div>
                    </div>
                    <div class="col" style="padding-right: 0;">
                        <div class="card">
                            <div class="card-title">Proprietário / Cliente</div>
                            <div class="info-item"><strong>Nome:</strong> ${escapeHtml(client.name)}</div>
                            <div class="info-item"><strong>Telefone:</strong> ${MaskUtils.formatPhone(client.phone)}</div>
                            <div class="info-item"><strong>E-mail:</strong> ${escapeHtml(client.email.ifEmpty { "Não informado" })}</div>
                            <div class="info-item"><strong>Observações:</strong> ${escapeHtml(client.notes.ifEmpty { "Nenhuma restrição" })}</div>
                        </div>
                    </div>
                </div>
            </div>

            <div style="margin-top: 16px;">
                <h3 style="font-size: 13px; text-transform: uppercase; color: #1e293b; margin-bottom: 4px;">Histórico de Ordens de Serviço & Intervenções</h3>
                <table>
                    <thead>
                        <tr>
                            <th style="width: 13%;">Data</th>
                            <th style="width: 14%;">KM</th>
                            <th style="width: 32%;">Serviço Executado</th>
                            <th style="width: 23%;">Peças Substituídas</th>
                            <th style="width: 8%; text-align:center;">Garantia</th>
                            <th style="width: 10%; text-align:right;">Valor</th>
                        </tr>
                    </thead>
                    <tbody>
                        $servicesHtml
                    </tbody>
                </table>
            </div>

            <div class="total-bar">
                <strong>Investimento Total em Manutenções:</strong> ${DateKmFormatter.formatCurrency(totalSpent)}
            </div>

            <div class="signatures">
                <div class="sig-box">
                    <div class="sig-line"></div>
                    <div>Responsável Técnico / Mecânica</div>
                </div>
                <div class="sig-box">
                    <div class="sig-line"></div>
                    <div>${escapeHtml(client.name)} (Cliente)</div>
                </div>
            </div>

            <div class="footer">
                <div>Documento gerado via AutoGiro Pós-Venda em ${DateKmFormatter.formatDate(System.currentTimeMillis())}</div>
                <div>Autenticidade e histórico conferidos pela oficina</div>
            </div>
        </body>
        </html>
        """.trimIndent()
    }

    /**
     * Imprime ou exporta para PDF usando o PrintManager nativo do Android
     */
    fun printProntuario(context: Context, details: VehicleWithDetails) {
        val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
        if (printManager == null) {
            Toast.makeText(context, "Serviço de impressão indisponível neste dispositivo.", Toast.LENGTH_SHORT).show()
            return
        }

        val htmlContent = buildProntuarioHtml(details)
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printAdapter = webView.createPrintDocumentAdapter("Prontuario_${details.vehicle.plate}")
                val printAttributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .setResolution(PrintAttributes.Resolution("pdf", "pdf", 300, 300))
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()

                printManager.print(
                    "Prontuário - ${details.vehicle.plate}",
                    printAdapter,
                    printAttributes
                )
            }
        }

        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "utf-8", null)
    }

    private fun escapeHtml(text: String): String {
        return text
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;")
    }
}
