package com.eduwifi.security.model

import org.junit.Assert.assertEquals
import org.junit.Test

class NetworkInfoTest {

    @Test
    fun `2_4GHz channels map correctly including the special-case channel 14`() {
        assertEquals(1, channelFromFrequency(2412))
        assertEquals(6, channelFromFrequency(2437))
        assertEquals(11, channelFromFrequency(2462))
        assertEquals(13, channelFromFrequency(2472))
        // Regressão: a fórmula genérica calculava canal 15 (inexistente) aqui.
        assertEquals(14, channelFromFrequency(2484))
    }

    @Test
    fun `5GHz channels map correctly`() {
        assertEquals(36, channelFromFrequency(5180))
        assertEquals(149, channelFromFrequency(5745))
    }

    @Test
    fun `out of range frequency returns -1`() {
        assertEquals(-1, channelFromFrequency(1000))
        assertEquals(-1, channelFromFrequency(2485))
    }

    @Test
    fun `signal quality thresholds`() {
        assertEquals(SignalQuality.GOOD, signalQualityFor(-50))
        assertEquals(SignalQuality.MEDIUM, signalQualityFor(-70))
        assertEquals(SignalQuality.WEAK, signalQualityFor(-90))
    }
}
