package com.eduwifi.security.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

/**
 * Recursos externos para continuar estudando. Lista visível e normal -
 * de propósito: material educacional não precisa (nem deve) ser
 * escondido dentro do app.
 */
private data class Resource(val title: String, val description: String, val url: String)

private val resources = listOf(
    Resource(
        "TryHackMe",
        "Labs guiados de segurança ofensiva e defensiva, incluindo redes, para todos os níveis.",
        "https://tryhackme.com/"
    ),
    Resource(
        "Hack The Box",
        "Laboratórios práticos de pentest em ambiente legal e isolado.",
        "https://www.hackthebox.com/"
    ),
    Resource(
        "Documentação oficial do aircrack-ng",
        "Referência técnica do conjunto de ferramentas padrão da indústria para auditoria Wi-Fi.",
        "https://www.aircrack-ng.org/documentation.html"
    ),
    Resource(
        "Documentação do Wireshark",
        "Análise de tráfego de rede, para entender protocolos na prática.",
        "https://www.wireshark.org/docs/"
    ),
    Resource(
        "CompTIA Security+",
        "Certificação introdutória de segurança da informação.",
        "https://www.comptia.org/certifications/security"
    ),
    Resource(
        "OSCP (Offensive Security)",
        "Certificação prática de pentest, referência na área.",
        "https://www.offsec.com/courses/pen-200/"
    ),
    Resource(
        "OWASP",
        "Projeto aberto de segurança de aplicações e boas práticas gerais.",
        "https://owasp.org/"
    ),
    Resource(
        "Wi-Fi Alliance — Security",
        "Material oficial sobre WPA2/WPA3 e WPS direto da organização que mantém os padrões.",
        "https://www.wi-fi.org/discover-wi-fi/security"
    )
)

@Composable
fun ResourcesScreen(onBack: () -> Unit) {
    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Filled.ArrowBack, contentDescription = "Voltar") }
            Text("Recursos para estudar", style = MaterialTheme.typography.titleLarge)
        }
        Text(
            "Links externos para aprofundar o estudo de cibersegurança de forma estruturada e legal.",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
        )

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(resources) { res ->
                Card(
                    Modifier.fillMaxWidth().clickable {
                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(res.url)))
                    }
                ) {
                    Row(
                        Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(res.title, style = MaterialTheme.typography.titleMedium)
                            Text(res.description, style = MaterialTheme.typography.bodySmall)
                        }
                        Icon(Icons.Filled.OpenInNew, contentDescription = "Abrir link")
                    }
                }
            }
        }
    }
}
