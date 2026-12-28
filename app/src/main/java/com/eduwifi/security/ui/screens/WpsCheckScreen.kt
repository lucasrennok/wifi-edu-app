package com.eduwifi.security.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eduwifi.security.ui.components.rememberWifiScanController

/**
 * Verificação de WPS - 100% PASSIVA.
 *
 * O que esta tela faz: lê a flag "WPS" que o próprio roteador já anuncia
 * publicamente dentro do quadro de beacon (parte do campo "capabilities"
 * retornado pela API padrão do Android), exatamente como qualquer app
 * "analisador de wifi" da Play Store mostra.
 *
 * O que esta tela NUNCA faz: enviar um PIN, tentar autenticar via WPS,
 * medir tempo de resposta para inferir lockout, ou qualquer outra forma
 * de interação ativa com o roteador. Não existe, neste app, nenhum
 * caminho de código que implemente isso - é só leitura do scan.
 */
@Composable
fun WpsCheckScreen() {
    val controller = rememberWifiScanController()
    val wpsNetworks = controller.networks.filter { it.wpsAdvertised }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Verificação de WPS", style = MaterialTheme.typography.titleLarge)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (controller.isScanning) {
                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                IconButton(onClick = { controller.refresh() }) {
                    Icon(Icons.Filled.Refresh, contentDescription = "Atualizar")
                }
            }
        }

        Card(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    "Isto é uma checagem passiva: só lê a flag que o próprio roteador já " +
                        "transmite publicamente dizendo que o WPS está habilitado. Nenhum PIN é " +
                        "testado e nenhuma ação é enviada ao roteador.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        if (!controller.hasPermission) {
            Button(onClick = { controller.refresh() }) {
                Text("Conceder permissão de localização")
            }
            return@Column
        }

        if (controller.networks.isEmpty()) {
            Text(
                if (controller.isScanning) "Escaneando..." else "Nenhum dado de scan ainda. Toque em atualizar.",
                style = MaterialTheme.typography.bodyMedium
            )
            return@Column
        }

        if (wpsNetworks.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer,
                shape = MaterialTheme.shapes.medium
            ) {
                Text(
                    "Nenhuma rede ao alcance está anunciando WPS habilitado. Bom sinal.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            Text(
                "${wpsNetworks.size} rede(s) anunciando WPS habilitado:",
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(wpsNetworks, key = { it.bssid }) { net ->
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(16.dp)) {
                            Text(net.ssid, style = MaterialTheme.typography.titleMedium)
                            Text(net.bssid, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "⚠ Se esta for a SUA rede, considere desativar o WPS nas " +
                                    "configurações do roteador (veja a aba Aprenda para entender por quê).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
