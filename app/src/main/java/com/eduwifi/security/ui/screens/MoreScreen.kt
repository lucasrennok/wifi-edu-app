package com.eduwifi.security.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

@Composable
fun MoreScreen(
    onOpenLogs: () -> Unit,
    onOpenResources: () -> Unit,
    onOpenSettings: () -> Unit
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Mais", style = MaterialTheme.typography.titleLarge)
        Spacer(Modifier.height(16.dp))

        MoreItem(Icons.Filled.Description, "Relatórios e logs", "Histórico de scans salvos e registro de atividade", onOpenLogs)
        MoreItem(Icons.Filled.Link, "Recursos para estudar", "Links para labs, documentação e certificações", onOpenResources)
        MoreItem(Icons.Filled.Settings, "Configurações", "Armazenamento, cache e dados do app", onOpenSettings)

        Spacer(Modifier.height(24.dp))
        Text(
            "WiFiSec Edu é um projeto educacional de código aberto. Veja o README " +
                "do repositório para o aviso de uso ético completo.",
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun MoreItem(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().padding(vertical = 4.dp).clickable(onClick = onClick)) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null)
        }
    }
}
