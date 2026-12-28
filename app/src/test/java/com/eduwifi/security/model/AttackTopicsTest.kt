package com.eduwifi.security.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AttackTopicsTest {

    @Test
    fun `all topics have unique non-blank ids`() {
        val ids = AttackTopics.all.map { it.id }
        assertTrue(ids.all { it.isNotBlank() })
        assertTrue(ids.distinct().size == ids.size)
    }

    @Test
    fun `every topic has at least one section and one defense tip`() {
        AttackTopics.all.forEach { topic ->
            assertFalse("topic ${topic.id} has no sections", topic.sections.isEmpty())
            assertFalse("topic ${topic.id} has no defense tips", topic.defenseTips.isEmpty())
            topic.sections.forEach {
                assertFalse(it.heading.isBlank())
                assertFalse(it.body.isBlank())
            }
        }
    }

    @Test
    fun `expected topics are present`() {
        val ids = AttackTopics.all.map { it.id }.toSet()
        assertTrue(
            ids.containsAll(
                listOf(
                    "deauth", "mac_spoofing", "wps", "bruteforce", "handshake",
                    "evil_twin", "krack", "captive_portal_phishing", "vpn_secure_dns"
                )
            )
        )
    }
}
