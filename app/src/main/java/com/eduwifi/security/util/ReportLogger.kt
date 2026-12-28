package com.eduwifi.security.util

import android.content.Context
import com.eduwifi.security.model.NetworkInfo
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Relatórios e logs - tudo salvo LOCALMENTE no armazenamento privado do
 * app (files/reports, files/logs). Nada é enviado para nenhum servidor.
 *
 * Um "relatório" é só um retrato (snapshot) do resultado de um scan de
 * Wi-Fi no momento em que o usuário pediu para salvar - útil para
 * comparar o estado da rede ao longo do tempo (ex: "o WPS estava
 * habilitado semana passada e eu desativei").
 */
object ReportLogger {

    private val fileNameFormat = SimpleDateFormat("yyyy-MM-dd_HHmmss", Locale.US)
    private val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.US)

    // BUG CORRIGIDO (performance): o arquivo de log crescia para sempre -
    // cada `logEvent` só acrescentava texto, nunca removia nada, e
    // `readLogs` lia o arquivo INTEIRO na memória (readLines()) antes de
    // pegar só as últimas linhas. Num app usado por meses, isso ia
    // ficando cada vez mais lento a cada leitura e ocupando espaço à toa.
    // Agora o próprio `logEvent` recorta o arquivo quando ele passa de
    // ~200 KB, mantendo só as linhas mais recentes.
    private const val MAX_LOG_FILE_BYTES = 200_000L
    private const val LINES_TO_KEEP_ON_TRIM = 1000

    data class ReportSummary(
        val file: File,
        val timestamp: Date,
        val networkCount: Int,
        val openOrWepCount: Int,
        val wpsCount: Int
    ) {
        val displayDate: String get() = displayFormat.format(timestamp)
    }

    data class ReportDetail(
        val timestamp: Date,
        val networks: List<NetworkSnapshot>
    )

    data class NetworkSnapshot(
        val ssid: String,
        val bssid: String,
        val encryption: String,
        val signalLevelDbm: Int,
        val wpsAdvertised: Boolean
    )

    private fun reportsDir(context: Context): File =
        File(context.filesDir, "reports").apply { mkdirs() }

    private fun logsDir(context: Context): File =
        File(context.filesDir, "logs").apply { mkdirs() }

    private fun logFile(context: Context): File = File(logsDir(context), "app.log")

    /**
     * Registra uma linha de log (ação do usuário, não dado sensível).
     *
     * Nota de uso: isto faz I/O de arquivo síncrono. Chame de dentro de
     * uma coroutine em `Dispatchers.IO` a partir de código de UI (as
     * telas deste app já fazem isso) para não travar a thread principal.
     */
    fun logEvent(context: Context, message: String) {
        val file = logFile(context)
        runCatching {
            file.appendText("${displayFormat.format(Date())}  $message\n")
            trimLogIfTooBig(file)
        }
    }

    private fun trimLogIfTooBig(file: File) {
        if (file.length() <= MAX_LOG_FILE_BYTES) return
        val keptLines = file.readLines().takeLast(LINES_TO_KEEP_ON_TRIM)
        file.writeText(keptLines.joinToString(separator = "\n", postfix = "\n"))
    }

    fun readLogs(context: Context, maxLines: Int = 500): List<String> {
        val file = logFile(context)
        if (!file.exists()) return emptyList()
        return file.readLines().takeLast(maxLines).reversed()
    }

    fun clearLogFile(context: Context): Boolean = runCatching { logFile(context).delete() }.getOrDefault(false)

    /** Salva um retrato do scan atual como relatório JSON local. */
    fun saveScanReport(context: Context, networks: List<NetworkInfo>): File {
        val now = Date()
        val json = JSONObject().apply {
            put("timestamp", now.time)
            put("networks", JSONArray().apply {
                networks.forEach { net ->
                    put(JSONObject().apply {
                        put("ssid", net.ssid)
                        put("bssid", net.bssid)
                        put("encryption", net.encryption.name)
                        put("signalLevelDbm", net.signalLevelDbm)
                        put("wpsAdvertised", net.wpsAdvertised)
                    })
                }
            })
        }
        val file = File(reportsDir(context), "report_${fileNameFormat.format(now)}.json")
        file.writeText(json.toString())
        logEvent(context, "Relatório salvo: ${file.name} (${networks.size} rede(s))")
        return file
    }

    fun listReports(context: Context): List<ReportSummary> {
        val dir = reportsDir(context)
        val files = dir.listFiles { f -> f.extension == "json" } ?: emptyArray()
        return files.mapNotNull { f -> runCatching { parseSummary(f) }.getOrNull() }
            .sortedByDescending { it.timestamp }
    }

    fun readReportDetail(file: File): ReportDetail {
        val json = JSONObject(file.readText())
        val timestamp = Date(json.getLong("timestamp"))
        val networksJson = json.getJSONArray("networks")
        val networks = (0 until networksJson.length()).map { i ->
            val n = networksJson.getJSONObject(i)
            NetworkSnapshot(
                ssid = n.getString("ssid"),
                bssid = n.getString("bssid"),
                encryption = n.getString("encryption"),
                signalLevelDbm = n.getInt("signalLevelDbm"),
                wpsAdvertised = n.getBoolean("wpsAdvertised")
            )
        }
        return ReportDetail(timestamp, networks)
    }

    fun deleteReport(context: Context, file: File): Boolean {
        val ok = file.delete()
        if (ok) logEvent(context, "Relatório removido: ${file.name}")
        return ok
    }

    private fun parseSummary(file: File): ReportSummary {
        val detail = readReportDetail(file)
        val openOrWep = detail.networks.count { it.encryption == "OPEN" || it.encryption == "WEP" }
        val wps = detail.networks.count { it.wpsAdvertised }
        return ReportSummary(file, detail.timestamp, detail.networks.size, openOrWep, wps)
    }

    /** Resumo em texto simples, pronto para compartilhar (Intent.ACTION_SEND). */
    fun reportToShareText(detail: ReportDetail): String = buildString {
        appendLine("Relatório WiFiSec Edu - ${displayFormat.format(detail.timestamp)}")
        appendLine("Redes detectadas: ${detail.networks.size}")
        appendLine()
        detail.networks.forEach { n ->
            appendLine("- ${n.ssid} (${n.bssid})")
            appendLine("  Criptografia: ${n.encryption} | Sinal: ${n.signalLevelDbm} dBm | WPS: ${if (n.wpsAdvertised) "sim" else "não"}")
        }
    }
}
