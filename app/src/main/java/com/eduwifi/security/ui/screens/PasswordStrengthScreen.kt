package com.eduwifi.security.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.eduwifi.security.util.PasswordStrengthAnalyzer

/**
 * Analisador de força de senha. O texto digitado NUNCA sai do processo do
 * app (não é enviado a nenhum servidor, não é salvo em disco) - a análise
 * é feita localmente em memória e descartada quando a tela fecha.
 *
 * Uso pretendido: testar a senha do SEU PRÓPRIO roteador/rede antes de
 * configurá-la, para saber se ela resiste a tentativas de adivinhação.
 */
@Composable
fun PasswordStrengthScreen() {
    var password by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }

    val result = remember(password) { PasswordStrengthAnalyzer.analyze(password) }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Analisador de força de senha", style = MaterialTheme.typography.titleLarge)
        Text(
            "Teste a senha do seu próprio roteador antes de configurá-la. " +
                "Nada aqui é salvo ou enviado - fica só na memória desta tela.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp)
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Senha a analisar") },
            singleLine = true,
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                TextButton(onClick = { visible = !visible }) {
                    Text(if (visible) "Ocultar" else "Mostrar")
                }
            },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        if (password.isNotEmpty()) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Força: ${result.strength.label}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Entropia estimada: ${"%.1f".format(result.entropyBits)} bits",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(Modifier.height(12.dp))
                    Text("Tempo estimado de quebra por força bruta:", style = MaterialTheme.typography.labelLarge)
                    result.crackEstimates.forEach { (scenario, time) ->
                        Text("• $scenario: $time", style = MaterialTheme.typography.bodySmall)
                    }

                    if (result.suggestions.isNotEmpty()) {
                        Spacer(Modifier.height(12.dp))
                        Text("Sugestões:", style = MaterialTheme.typography.labelLarge)
                        result.suggestions.forEach {
                            Text("• $it", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}
