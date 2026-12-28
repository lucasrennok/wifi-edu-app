package com.eduwifi.security.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.spacedBy
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.eduwifi.security.model.EncryptionType
import com.eduwifi.security.model.NetworkInfo
import com.eduwifi.security.model.SignalQuality
import com.eduwifi.security.model.signalQualityFor
import com.eduwifi.security.ui.theme.SignalGood
import com.eduwifi.security.ui.theme.SignalMedium
import com.eduwifi.security.ui.theme.SignalWeak

/**
 * Componentes de UI reutilizados pelas telas Scanner e WPS (antes cada
 * tela tinha sua própria cópia quase idêntica - duplicação que, além de
 * aumentar a superfície de manutenção, já tinha causado inconsistência
 * entre as duas telas).
 */
@Composable
fun NetworkCard(net: NetworkInfo) {
    val quality = signalQualityFor(net.signalLevelDbm)
    val signalColor = when (quality) {
        SignalQuality.GOOD -> SignalGood
        SignalQuality.MEDIUM -> SignalMedium
        SignalQuality.WEAK -> SignalWeak
    }

    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(net.ssid, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${net.signalLevelDbm} dBm",
                    color = signalColor,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Text(net.bssid, style = MaterialTheme.typography.bodySmall)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                EncryptionBadge(net.encryption)
                if (net.wpsAdvertised) {
                    AssistChipLike("WPS ativo", MaterialTheme.colorScheme.error)
                }
                if (net.channel > 0) {
                    AssistChipLike("Canal ${net.channel}", MaterialTheme.colorScheme.secondary)
                }
            }
            if (net.encryption == EncryptionType.OPEN || net.encryption == EncryptionType.WEP) {
                Spacer(Modifier.height(6.dp))
                Text(
                    "⚠ ${net.encryption.riskLabel}",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

@Composable
fun EncryptionBadge(encryption: EncryptionType) {
    val color = when (encryption) {
        EncryptionType.WPA3 -> SignalGood
        EncryptionType.WPA2 -> SignalGood
        EncryptionType.WPA -> SignalMedium
        EncryptionType.WEP, EncryptionType.OPEN -> SignalWeak
        EncryptionType.UNKNOWN -> MaterialTheme.colorScheme.outline
    }
    AssistChipLike(encryption.label, color)
}

@Composable
fun AssistChipLike(text: String, color: Color) {
    Surface(
        color = color.copy(alpha = 0.15f),
        contentColor = color,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelSmall
        )
    }
}
