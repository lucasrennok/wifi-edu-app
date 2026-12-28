package com.eduwifi.security.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.eduwifi.security.util.AppDataManager
import com.eduwifi.security.util.ReportLogger
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var usage by remember { mutableStateOf(AppDataManager.SpaceInfo(0, 0)) }
    var message by remember { mutableStateOf<String?>(null) }
    var confirmAction by remember { mutableStateOf<ConfirmAction?>(null) }
    var isBusy by remember { mutableStateOf(false) }

    fun refreshUsage() {
        scope.launch {
            usage = withContext(Dispatchers.IO) { AppDataManager.currentSpaceUsage(context) }
        }
    }

    // Calcula o uso de armazenamento em background - isto varre toda a
    // pasta de dados do app (files/reports pode acumular muitos
    // arquivos), então fazer isso na thread principal travaria a UI por
    // um instante perceptível a cada vez que a tela abre.
    LaunchedEffect(Unit) { refreshUsage() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar") }
            Text("Configurações", style = MaterialTheme.typography.titleLarge)
        }

        Spacer(Modifier.height(16.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(16.dp)) {
                Text("Uso de armazenamento", style = MaterialTheme.typography.titleMedium)
                Text("Cache: ${formatBytes(usage.cacheBytes)}")
                Text("Dados/relatórios: ${formatBytes(usage.filesBytes)}")
            }
        }

        Spacer(Modifier.height(16.dp))

        SettingsAction(
            title = "Limpar cache",
            description = "Remove arquivos temporários. Não afeta relatórios salvos.",
            buttonLabel = "Limpar cache",
            enabled = !isBusy
        ) { confirmAction = ConfirmAction.CLEAR_CACHE }

        SettingsAction(
            title = "Apagar logs e relatórios",
            description = "Remove todos os relatórios e logs gerados pelo app.",
            buttonLabel = "Apagar logs/relatórios",
            enabled = !isBusy
        ) { confirmAction = ConfirmAction.CLEAR_LOGS }

        SettingsAction(
            title = "Apagar relatórios antigos (30+ dias)",
            description = "Mantém só o histórico recente, libera espaço automaticamente.",
            buttonLabel = "Limpar antigos",
            enabled = !isBusy
        ) { confirmAction = ConfirmAction.CLEAR_OLD }

        SettingsAction(
            title = "Apagar todos os dados do app",
            description = "Remove cache, configurações e relatórios. Ação irreversível.",
            buttonLabel = "Apagar tudo",
            danger = true,
            enabled = !isBusy
        ) { confirmAction = ConfirmAction.CLEAR_ALL }

        message?.let {
            Spacer(Modifier.height(16.dp))
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
    }

    confirmAction?.let { action ->
        AlertDialog(
            onDismissRequest = { confirmAction = null },
            title = { Text("Confirmar ação") },
            text = { Text(action.confirmText) },
            confirmButton = {
                TextButton(onClick = {
                    confirmAction = null
                    isBusy = true
                    scope.launch {
                        message = withContext(Dispatchers.IO) { performAction(context, action) }
                        isBusy = false
                        refreshUsage()
                    }
                }) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { confirmAction = null }) { Text("Cancelar") }
            }
        )
    }
}

/** Executa a ação destrutiva de fato - sempre chamada de dentro de Dispatchers.IO. */
private fun performAction(context: Context, action: ConfirmAction): String = when (action) {
    ConfirmAction.CLEAR_CACHE ->
        if (AppDataManager.clearCache(context)) "Cache limpo." else "Falha ao limpar cache."
    ConfirmAction.CLEAR_LOGS ->
        if (AppDataManager.clearLogsAndReports(context)) "Logs e relatórios apagados." else "Falha ao apagar logs."
    ConfirmAction.CLEAR_OLD -> {
        val n = AppDataManager.clearOldReports(context)
        ReportLogger.logEvent(context, "Limpeza automática: $n relatório(s)/log(s) antigo(s) removido(s).")
        "Removidos $n relatório(s) antigo(s)."
    }
    ConfirmAction.CLEAR_ALL ->
        if (AppDataManager.clearAllAppData(context)) "Todos os dados do app foram apagados." else "Falha ao apagar dados."
}

private enum class ConfirmAction(val confirmText: String) {
    CLEAR_CACHE("Isso vai apagar os arquivos de cache do app. Continuar?"),
    CLEAR_LOGS("Isso vai apagar TODOS os logs e relatórios salvos. Continuar?"),
    CLEAR_OLD("Isso vai apagar relatórios/logs com mais de 30 dias. Continuar?"),
    CLEAR_ALL("Isso vai apagar TODOS os dados do app (cache, configurações, relatórios). Essa ação não pode ser desfeita. Continuar?")
}

@Composable
private fun SettingsAction(
    title: String,
    description: String,
    buttonLabel: String,
    danger: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Card(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(8.dp))
            if (danger) {
                OutlinedButton(onClick = onClick, enabled = enabled) { Text(buttonLabel) }
            } else {
                Button(onClick = onClick, enabled = enabled) { Text(buttonLabel) }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    if (bytes < 1024) return "$bytes B"
    val kb = bytes / 1024.0
    if (kb < 1024) return "%.1f KB".format(kb)
    val mb = kb / 1024.0
    return "%.1f MB".format(mb)
}
