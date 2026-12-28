package com.eduwifi.security.util

import kotlin.math.log2
import kotlin.math.pow

/**
 * Analisador genérico de força de senha (entropia + estimativa de tempo
 * de quebra). Opera só sobre o texto que o próprio usuário digita na tela
 * -- pensado para a pessoa testar a senha do PRÓPRIO roteador/rede antes
 * de configurá-la, não para quebrar senha de terceiros.
 *
 * As estimativas de tempo são aproximações educacionais baseadas em
 * taxas de hash públicas e conhecidas (ordens de grandeza), só para dar
 * noção de escala - não é um cálculo de criptoanálise real.
 */
object PasswordStrengthAnalyzer {

    enum class Strength(val label: String) {
        VERY_WEAK("Muito fraca"),
        WEAK("Fraca"),
        MODERATE("Moderada"),
        STRONG("Forte"),
        VERY_STRONG("Muito forte")
    }

    data class Result(
        val entropyBits: Double,
        val strength: Strength,
        val crackEstimates: List<Pair<String, String>>,
        val suggestions: List<String>
    )

    // Ordens de grandeza aproximadas e públicas de tentativas/segundo por cenário.
    private val scenarios = listOf(
        "Online, 1 tentativa/s (roteador limitando taxa)" to 1.0,
        "Offline, GPU única (~10 bilhões/s, hash rápido)" to 1.0e10,
        "Offline, cluster de GPUs (~1 trilhão/s)" to 1.0e12
    )

    fun analyze(password: String): Result {
        if (password.isEmpty()) {
            return Result(0.0, Strength.VERY_WEAK, emptyList(), listOf("Digite uma senha para analisar."))
        }

        val poolSize = charPoolSize(password)
        val entropy = if (poolSize > 0) password.length * log2(poolSize.toDouble()) else 0.0

        val strength = when {
            entropy < 28 -> Strength.VERY_WEAK
            entropy < 36 -> Strength.WEAK
            entropy < 60 -> Strength.MODERATE
            entropy < 80 -> Strength.STRONG
            else -> Strength.VERY_STRONG
        }

        val combinations = 2.0.pow(entropy)
        val estimates = scenarios.map { (label, ratePerSec) ->
            label to humanReadableDuration(combinations / 2.0 / ratePerSec)
        }

        val suggestions = buildList {
            if (password.length < 12) add("Use pelo menos 12-16 caracteres (Wi-Fi aceita até 63).")
            if (!password.any { it.isDigit() }) add("Inclua números.")
            if (!password.any { it.isUpperCase() }) add("Inclua letras maiúsculas.")
            if (!password.any { !it.isLetterOrDigit() }) add("Inclua símbolos.")
            if (isCommonPattern(password)) add("Evite padrões comuns (datas, sequências, '1234', nome do provedor).")
            if (isEmpty()) add("Boa senha - mantenha-a só nesse roteador, não reutilize em outros serviços.")
        }

        return Result(entropy, strength, estimates, suggestions)
    }

    private fun charPoolSize(password: String): Int {
        var pool = 0
        if (password.any { it.isLowerCase() }) pool += 26
        if (password.any { it.isUpperCase() }) pool += 26
        if (password.any { it.isDigit() }) pool += 10
        if (password.any { !it.isLetterOrDigit() }) pool += 32
        return pool
    }

    private fun isCommonPattern(password: String): Boolean {
        val lower = password.lowercase()
        val commonFragments = listOf("1234", "senha", "password", "wifi", "admin", "qwerty", "0000", "12345678")
        return commonFragments.any { lower.contains(it) }
    }

    private fun humanReadableDuration(seconds: Double): String {
        if (seconds.isInfinite() || seconds.isNaN()) return "incalculável"
        val years = seconds / (3600 * 24 * 365.25)
        return when {
            seconds < 1 -> "< 1 segundo"
            seconds < 60 -> "${seconds.toLong()} segundos"
            seconds < 3600 -> "${(seconds / 60).toLong()} minutos"
            seconds < 86400 -> "${(seconds / 3600).toLong()} horas"
            years < 1 -> "${(seconds / 86400).toLong()} dias"
            years < 1_000 -> "${years.toLong()} anos"
            years < 1_000_000 -> "${(years / 1000).toLong()} mil anos"
            else -> "mais de 1 milhão de anos"
        }
    }
}
