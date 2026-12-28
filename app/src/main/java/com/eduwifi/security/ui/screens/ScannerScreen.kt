package com.eduwifi.security.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.eduwifi.security.ui.components.NetworkCard
import com.eduwifi.security.ui.components.rememberWifiScanController
import com.eduwifi.security.util.ReportLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Tela "Scanner": lista redes Wi-Fi ao alcance com criptografia e sinal.
 * Passiva - só lê o que o rádio do aparelho já recebe (beacons públicos).
 */
@Composable
fun ScannerScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val controller = rememberWifiScanController()

    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Redes Wi-Fi ao alcance", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (controller.isScanning) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                if (controller.networks.isNotEmpty()) {
                    IconButton(onClick = {
                        // I/O de arquivo fora da thread principal - evita
                        // travar a UI ao gravar o relatório em disco.
                        val snapshot = controller.networks
                        scope.launch {
                            withContext(Dispatchers.IO) { ReportLogger.saveScanReport(context, snapshot) }
                            snackbarMessage = "Relatório salvo em Mais > Relatórios e Logs"
                        }
                    }) {
                        Icon(Icons.Filled.Save, contentDescription = "Salvar relatório")
                    }
                }
                IconButton(onClick = {
                    controller.refresh()
                    scope.launch {
                        withContext(Dispatchers.IO) {
                            ReportLogger.logEvent(context, "Scan de redes solicitado")
                        }
                    }
                }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Atualizar scan")
                }
            }
        }

        snackbarMessage?.let {
            Text(it, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(8.dp))

        if (!controller.hasPermission) {
            PermissionExplainerCard { controller.refresh() }
        } else if (controller.networks.isEmpty()) {
            Text(
                if (controller.isScanning) "Escaneando..." else "Nenhuma rede encontrada ainda. Toque em atualizar.",
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(controller.networks, key = { it.bssid }) { net -> NetworkCard(net) }
            }
        }
    }
}

@Composable
private fun PermissionExplainerCard(onRequest: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "O Android exige permissão de localização para que apps possam " +
                    "ler o SSID/BSSID de redes Wi-Fi nos resultados de scan " +
                    "(é uma regra do sistema, não algo específico deste app).",
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRequest) { Text("Conceder permissão") }
        }
    }
}
