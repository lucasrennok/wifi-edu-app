package com.eduwifi.security.model

/**
 * Representa uma rede Wi-Fi detectada passivamente pelo scan padrão do
 * Android (android.net.wifi.WifiManager#getScanResults).
 *
 * Isso é só leitura de beacons/probe-responses que o rádio do próprio
 * aparelho já recebe normalmente - o mesmo dado que qualquer app de
 * "analisador de wifi" na Play Store mostra. Não envia nada para a rede.
 */
data class NetworkInfo(
    val ssid: String,
    val bssid: String,
    val capabilities: String,
    val signalLevelDbm: Int,
    val frequencyMHz: Int,
    val channel: Int,
    val encryption: EncryptionType,
    val wpsAdvertised: Boolean
)

enum class EncryptionType(val label: String, val riskLabel: String) {
    OPEN("Aberta (sem senha)", "Risco alto"),
    WEP("WEP", "Risco alto - protocolo quebrado desde ~2001"),
    WPA("WPA", "Risco médio-alto - obsoleto"),
    WPA2("WPA2", "Risco baixo se a senha for forte"),
    WPA3("WPA3", "Risco baixo - protocolo atual"),
    UNKNOWN("Desconhecida", "Não foi possível determinar")
}

/** Classificação simples de qualidade de sinal para a UI. */
enum class SignalQuality { GOOD, MEDIUM, WEAK }

fun signalQualityFor(dbm: Int): SignalQuality = when {
    dbm >= -60 -> SignalQuality.GOOD
    dbm >= -75 -> SignalQuality.MEDIUM
    else -> SignalQuality.WEAK
}

fun channelFromFrequency(freqMHz: Int): Int = when {
    // Canal 14 é um caso especial no 2.4GHz (espaçamento diferente dos
    // demais) - a fórmula genérica abaixo dava canal 15, que não existe.
    freqMHz == 2484 -> 14
    freqMHz in 2412..2472 -> (freqMHz - 2407) / 5
    freqMHz in 5160..5885 -> (freqMHz - 5000) / 5
    freqMHz in 5955..7115 -> (freqMHz - 5950) / 5 + 1 // Wi-Fi 6E
    else -> -1
}
