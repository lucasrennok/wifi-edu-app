package com.eduwifi.security.ui.screens

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.eduwifi.security.util.ReportLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class LogsTab { REPORTS, LOGS }

/** Snapshot carregado em background; evita I/O de arquivo na thread principal. */
private data class LogsData(
    val reports: List<ReportLogger.ReportSummary> = emptyList(),
    val logLines: List<String> = emptyList(),
    val loading: Boolean = true
)

private suspend fun loadLogsData(context: Context): LogsData = withContext(Dispatchers.IO) {
    LogsData(
        reports = ReportLogger.listReports(context),
        logLines = ReportLogger.readLogs(context),
        loading = false
    )
}

@Composable
fun LogsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(LogsTab.REPORTS) }
    var data by remember { mutableStateOf(LogsData()) }

    fun refresh() {
        scope.launch { data = loadLogsData(context) }
    }

    // Carrega uma vez, em background, ao abrir a tela - antes isto rodava
    // de forma síncrona na thread principal logo na primeira composição.
    LaunchedEffect(Unit) { refresh() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar") }
            Text("Relatórios e logs", style = MaterialTheme.typography.titleLarge)
        }

        TabRow(selectedTabIndex = tab.ordinal, modifier = Modifier.padding(vertical = 8.dp)) {
            Tab(selected = tab == LogsTab.REPORTS, onClick = { tab = LogsTab.REPORTS }) {
                Text("Relatórios", Modifier.padding(12.dp))
            }
            Tab(selected = tab == LogsTab.LOGS, onClick = { tab = LogsTab.LOGS }) {
                Text("Logs", Modifier.padding(12.dp))
            }
        }

        if (data.loading) {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        when (tab) {
            LogsTab.REPORTS -> ReportsList(data.reports) { refresh() }
            LogsTab.LOGS -> LogsList(data.logLines) {
                scope.launch {
                    withContext(Dispatchers.IO) { ReportLogger.clearLogFile(context) }
                    refresh()
                }
            }
        }
    }
}

@Composable
private fun ReportsList(reports: List<ReportLogger.ReportSummary>, onChanged: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    if (reports.isEmpty()) {
        Text(
            "Nenhum relatório salvo ainda. Na aba Scanner, toque no ícone de salvar " +
                "depois de um scan para gerar um relatório aqui.",
            style = MaterialTheme.typography.bodyMedium
        )
        return
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(reports, key = { it.file.name }) { report ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text(report.displayDate, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${report.networkCount} rede(s) • ${report.openOrWepCount} aberta(s)/WEP • ${report.wpsCount} com WPS",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Row(Modifier.padding(top = 8.dp)) {
                        TextButton(onClick = {
                            scope.launch {
                                val text = withContext(Dispatchers.IO) {
                                    ReportLogger.reportToShareText(ReportLogger.readReportDetail(report.file))
                                }
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(intent, "Compartilhar relatório"))
                            }
                        }) {
                            Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Compartilhar")
                        }
                        TextButton(onClick = {
                            scope.launch {
                                withContext(Dispatchers.IO) { ReportLogger.deleteReport(context, report.file) }
                                onChanged()
                            }
                        }) {
                            Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Apagar")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LogsList(lines: List<String>, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("${lines.size} linha(s) de log", style = MaterialTheme.typography.bodySmall)
            TextButton(onClick = onClear) { Text("Limpar logs") }
        }
        if (lines.isEmpty()) {
            Text("Nenhum log registrado ainda.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                items(lines) { line ->
                    Text(line, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
