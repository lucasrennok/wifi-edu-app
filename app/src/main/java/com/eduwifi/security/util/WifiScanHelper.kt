package com.eduwifi.security.util

import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiManager
import com.eduwifi.security.model.EncryptionType
import com.eduwifi.security.model.NetworkInfo
import com.eduwifi.security.model.channelFromFrequency

/**
 * Wrapper fino sobre a API pública WifiManager.getScanResults().
 *
 * IMPORTANTE (escopo do app): isto é 100% passivo. Lê os resultados do
 * último scan que o próprio rádio Wi-Fi do aparelho já fez (ou dispara um
 * novo scan via startScan(), que é uma chamada padrão de sistema). Não
 * envia nenhum frame de ataque, não tenta se associar a nenhuma rede, e
 * não interage com nenhuma rede que não seja aquela que o usuário já
 * está autorizado a ver pelo próprio rádio do celular.
 */
class WifiScanHelper(context: Context) {

    private val appContext = context.applicationContext
    private val wifiManager =
        appContext.getSystemService(Context.WIFI_SERVICE) as WifiManager

    /** Dispara um novo scan. Retorna false se o sistema recusou (ex: throttling). */
    fun requestScan(): Boolean = wifiManager.startScan()

    /** Lê os resultados do scan mais recente disponível ao sistema. */
    fun getLastResults(): List<NetworkInfo> {
        val results: List<ScanResult> = try {
            wifiManager.scanResults
        } catch (_: SecurityException) {
            emptyList()
        }

        return results.map { it.toNetworkInfo() }
            .distinctBy { it.bssid }
            .sortedByDescending { it.signalLevelDbm }
    }

    private fun ScanResult.toNetworkInfo(): NetworkInfo {
        val caps = capabilities ?: ""
        return NetworkInfo(
            ssid = SSID.takeIf { it.isNotBlank() } ?: "(SSID oculto)",
            bssid = BSSID ?: "??:??:??:??:??:??",
            capabilities = caps,
            signalLevelDbm = level,
            frequencyMHz = frequency,
            channel = channelFromFrequency(frequency),
            encryption = parseEncryption(caps),
            wpsAdvertised = caps.contains("WPS")
        )
    }

    /**
     * BUG CORRIGIDO: o Android nunca retorna uma `capabilities` em branco
     * para uma rede aberta - uma rede sem senha normalmente ainda vem com
     * algo como "[ESS]" (só não tem nenhum token de segurança: WPA/WPA2/
     * WPA3/WEP). A verificação antiga `capabilities.isBlank()` por isso
     * praticamente nunca era verdadeira, e toda rede aberta acabava caindo
     * em UNKNOWN - escondendo justamente o alerta de risco mais
     * importante do app. A detecção correta é: se nenhum token de
     * segurança conhecido está presente, a rede é aberta.
     */
    private fun parseEncryption(capabilities: String): EncryptionType {
        val caps = capabilities.uppercase()
        return when {
            caps.contains("WPA3") || caps.contains("SAE") -> EncryptionType.WPA3
            caps.contains("WPA2") || caps.contains("RSN") -> EncryptionType.WPA2
            caps.contains("WPA") -> EncryptionType.WPA
            caps.contains("WEP") -> EncryptionType.WEP
            else -> EncryptionType.OPEN
        }
    }
}
