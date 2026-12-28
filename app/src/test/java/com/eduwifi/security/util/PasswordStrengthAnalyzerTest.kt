package com.eduwifi.security.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordStrengthAnalyzerTest {

    @Test
    fun `empty password is very weak`() {
        val result = PasswordStrengthAnalyzer.analyze("")
        assertEquals(PasswordStrengthAnalyzer.Strength.VERY_WEAK, result.strength)
        assertEquals(0.0, result.entropyBits, 0.0001)
    }

    @Test
    fun `short common password is weak`() {
        val result = PasswordStrengthAnalyzer.analyze("12345678")
        assertTrue(
            result.strength == PasswordStrengthAnalyzer.Strength.VERY_WEAK ||
                result.strength == PasswordStrengthAnalyzer.Strength.WEAK
        )
    }

    @Test
    fun `long mixed password scores high entropy`() {
        val result = PasswordStrengthAnalyzer.analyze("K9#mPx2\$vLq8!rTz4")
        assertTrue(result.entropyBits > 60)
        assertTrue(
            result.strength == PasswordStrengthAnalyzer.Strength.STRONG ||
                result.strength == PasswordStrengthAnalyzer.Strength.VERY_STRONG
        )
    }

    @Test
    fun `suggestions flag missing character classes`() {
        val result = PasswordStrengthAnalyzer.analyze("abcdefgh")
        assertTrue(result.suggestions.any { it.contains("números", ignoreCase = true) })
        assertTrue(result.suggestions.any { it.contains("maiúsculas", ignoreCase = true) })
    }
}
