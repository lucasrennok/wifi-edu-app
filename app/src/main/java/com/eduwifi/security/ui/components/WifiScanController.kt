package com.eduwifi.security.ui.components

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.net.wifi.WifiManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.eduwifi.security.model.NetworkInfo
import com.eduwifi.security.util.WifiScanHelper

/**
 * Estado + ações de scan de Wi-Fi, compartilhado entre as telas Scanner e
 * WPS (antes essa lógica estava duplicada em cada tela, com um bug de
 * condição de corrida nas duas cópias - ver nota abaixo).
 *
 * BUG CORRIGIDO: `WifiManager.startScan()` é assíncrono - o resultado só
 * fica pronto quando o sistema transmite o broadcast
 * `SCAN_RESULTS_AVAILABLE_ACTION`. O código original chamava
 * `getLastResults()` imediatamente após `requestScan()`, o que na
 * prática devolvia o resultado do scan ANTERIOR (ou uma lista vazia na
 * primeiríssima vez), não o scan que acabou de ser pedido. Esta classe
 * registra um BroadcastReceiver para atualizar o estado só quando o scan
 * realmente termina, e usa `isScanning` corretamente para refletir isso
 * na UI (antes essa variável era lida por ninguém).
 */
class WifiScanController internal constructor(
    private val scanHelper: WifiScanHelper
) {
    var networks by mutableStateOf<List<NetworkInfo>>(emptyList())
        private set
    var hasPermission by mutableStateOf(false)
        internal set
    var isScanning by mutableStateOf(false)
        private set

    internal var requestPermission: () -> Unit = {}

    /** Mostra o último resultado já em cache e, se possível, dispara um novo scan. */
    fun refresh() {
        if (!hasPermission) {
            requestPermission()
            return
        }
        // Feedback imediato com o que já está em cache, enquanto o scan novo roda.
        networks = scanHelper.getLastResults()
        isScanning = true
        val started = scanHelper.requestScan()
        if (!started) {
            // Sistema recusou (throttling - Android permite só 4 scans em
            // 2 min em foreground). Não fica girando o indicador pra sempre.
            isScanning = false
        }
    }

    internal fun onScanResultsAvailable() {
        networks = scanHelper.getLastResults()
        isScanning = false
    }

    internal fun onPermissionGranted() {
        hasPermission = true
        networks = scanHelper.getLastResults()
    }
}

@Composable
fun rememberWifiScanController(): WifiScanController {
    val context = LocalContext.current
    val scanHelper = remember { WifiScanHelper(context) }

    // BUG CORRIGIDO: a inicialização da permissão e do primeiro cache de
    // resultados precisa acontecer UMA VEZ só, dentro do mesmo bloco
    // `remember` que cria o controller. Uma versão anterior fazia
    // `controller.hasPermission = remember { ... }` como uma instrução
    // solta, fora desse bloco - e como esse `remember` (sem chave)
    // devolve sempre o mesmo valor computado na primeira composição, essa
    // atribuição rodava de novo a CADA recomposição e revertia de volta
    // para "sem permissão" assim que o usuário concedia a permissão (o
    // que por si só causa uma recomposição, disparando o bug de novo).
    val controller = remember {
        WifiScanController(scanHelper).apply {
            hasPermission = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            // Popula com o cache já disponível assim que a tela abre, sem
            // esperar o usuário tocar em "atualizar".
            if (hasPermission) onPermissionGranted()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) controller.onPermissionGranted() else controller.hasPermission = false
    }
    controller.requestPermission = { permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }

    DisposableEffect(context) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                controller.onScanResultsAvailable()
            }
        }
        val filter = IntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)
        onDispose { context.unregisterReceiver(receiver) }
    }

    return controller
}
