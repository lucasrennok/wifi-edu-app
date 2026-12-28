# WifiSec

Aplicativo Android (Kotlin + Jetpack Compose) educacional sobre segurança
de redes Wi-Fi, feito para quem estuda cibersegurança.

## ⚠️ Escopo e propósito deste projeto

Este app **não é** uma ferramenta de ataque. Ele foi projetado deliberadamente
para não realizar:

- Ataques de desautenticação (deauth / DoS)
- Spoofing de MAC ativo
- Quebra de PIN WPS (online ou offline)
- Força bruta contra redes de terceiros
- Captura/crack de handshake
- Qualquer envio de pacote direcionado a uma rede que não seja a do próprio
  aparelho

Tudo que o app faz nesse sentido é **passivo** (lê beacons públicos que o
rádio Wi-Fi do celular já recebe normalmente, igual qualquer app de
"analisador de wifi") ou **didático** (texto e diagramas explicando como
esses ataques funcionam, para fins de estudo e para você entender como se
defender deles).

Se você está estudando para uma certificação (Security+, CEH, OSCP) ou
projetos acadêmicos, use este app para reforçar teoria e pratique os
ataques de verdade apenas em laboratórios próprios, isolados, com
ferramentas estabelecidas da área (aircrack-ng suite, Wireshark) rodando
em ambiente controlado — nunca contra redes de terceiros sem autorização
explícita por escrito.

## Status do projeto

Entregue em etapas (3 de 3 concluídas). Este pacote já traz o projeto
completo, acumulado de todas as etapas.

### ✅ Etapa 1
- Estrutura base do projeto (Gradle + Kotlin + Jetpack Compose)
- **Scanner Wi-Fi**: lista redes ao alcance com SSID, BSSID, criptografia
  (Aberta/WEP/WPA/WPA2/WPA3), força de sinal (dBm) e canal
- **Analisador de força de senha**: entropia e tempo estimado de quebra
  por cenário (local, sem rede, sem persistência)
- **Configurações**: visualizar uso de armazenamento, limpar cache, apagar
  logs/relatórios, apagar relatórios antigos (30+ dias), apagar todos os
  dados do app
- Workflow de CI no GitHub Actions (lint + testes + build do APK debug)

### ✅ Etapa 2
- **Verificação de WPS** (aba "WPS"): lista redes que anunciam WPS
  habilitado, lendo só a flag pública do beacon — nenhum PIN é testado
- **Aba "Aprenda"**: conteúdo didático expansível (accordion) cobrindo:
  - Deauth / DoS (por que quadros de gerenciamento não autenticados são
    um problema, e como o 802.11w corrige isso)
  - MAC Spoofing (por que o MAC não é uma identidade confiável)
  - WPS (falha estrutural do PIN, ataque online com lockout, ataque
    offline tipo Pixie Dust, PINs padrão de fábrica, PIN nulo)
  - Força bruta e dicionários (wordlists, regras de mutação, online vs.
    offline)
  - Handshake de 4 vias e parsing (o que cada mensagem prova, o que uma
    ferramenta de auditoria faz com os pacotes capturados)
  - Cada tópico termina com uma caixa "Como se defender"
- Testes unitários para o catálogo de conteúdo didático

### ✅ Site complementar (GitHub Pages)
- Site estático em `docs/` com telas do app, teste de força de senha no
  navegador (mesma conta do `PasswordStrengthAnalyzer`), os nove tópicos
  da aba "Aprenda", link para baixar o APK e recursos externos
- Workflow `.github/workflows/release-and-pages.yml` publica o site a cada
  push na `main`, depois de gerar o APK

  **Configuração única necessária no repositório** (não dá para automatizar
  isso via workflow): vá em `Settings → Pages → Build and deployment →
  Source` e selecione **GitHub Actions**. Depois disso, todo push na
  `main` publica o site sozinho.

### ✅ Etapa 3
- **Aba "Mais"** reorganiza a navegação (5 abas no total) e dá acesso a:
  - **Relatórios e logs**: histórico de scans salvos localmente (JSON em
    `files/reports/`), com compartilhar (texto) e apagar individualmente;
    e aba de logs de atividade (`files/logs/app.log`), com botão de
    limpar
  - **Recursos para estudar**: os mesmos links do site, visíveis e
    normais dentro do app (TryHackMe, HackTheBox, aircrack-ng, Wireshark,
    Security+, OSCP, OWASP, Wi-Fi Alliance)
  - **Configurações**: inalterado, mas agora também registra eventos de
    limpeza no log
- Botão "salvar relatório" na aba Scanner
- **`SECURITY.md`**: modelo de ameaça, dados tratados, permissões e
  decisões de segurança do projeto
- **`TESTING.md`**: checklist manual completo + descrição dos testes
  automatizados (unitários e instrumentados) e requisitos de ambiente
- Testes instrumentados de UI (`app/src/androidTest/`) cobrindo navegação
  e o fluxo de confirmação de ações destrutivas em Configurações
- **Release automática**: workflow `.github/workflows/release.yml` -
  criar uma tag `vX.Y.Z` e enviá-la ao GitHub gera automaticamente um
  APK de release e o anexa a uma GitHub Release. Assinatura com chave
  própria é suportada via Secrets (opcional); sem ela, usa assinatura
  debug e isso fica explícito no nome do arquivo gerado (veja
  `SECURITY.md`)

### ✅ Conteúdo didático expandido (pós-Etapa 3)
Quatro novos tópicos na aba "Aprenda" e no site, cobrindo cenários muito
comuns em Wi-Fi público:
- **Evil Twin / ponto de acesso falso**: por que um SSID não é uma
  identidade confiável e como redes falsas enganam reconexão automática
- **KRACK**: a falha de 2017 no próprio protocolo WPA2 (já corrigida),
  ótimo exemplo didático de por que atualizações importam
- **Phishing em portais cativos**: como páginas de login falsas de Wi-Fi
  público são usadas para roubar credenciais - sinais de alerta
- **VPN e DNS seguro**: o único tópico de defesa pura, explicando o que
  uma VPN realmente protege (e o que não protege) e o que é DoH/DoT

## Revisão de código (bugs corrigidos + otimizações)

Uma passada de revisão encontrou e corrigiu estes problemas reais (não
só estilo):

| # | Problema | Onde | Correção |
|---|---|---|---|
| 1 | Redes **abertas (sem senha)** nunca eram detectadas como tal - a lógica só marcava `OPEN` quando `capabilities` vinha em branco, o que o Android quase nunca faz (normalmente vem `[ESS]`). Toda rede aberta caía em `UNKNOWN`, escondendo o alerta de risco mais importante do app. | `WifiScanHelper.parseEncryption` | Reescrita: `OPEN` agora é o fallback quando nenhum token de segurança conhecido (WPA/WPA2/WPA3/WEP) está presente. |
| 2 | Canal 14 (2.4GHz) calculado errado (dava canal 15, que não existe) | `channelFromFrequency` | Caso especial para `2484 MHz → canal 14`; teste de regressão adicionado. |
| 3 | **Condição de corrida**: `startScan()` é assíncrono, mas o código lia os resultados imediatamente depois, pegando o scan *anterior* em vez do que acabou de pedir | `ScannerScreen` e `WpsCheckScreen` (duplicado nas duas) | Novo `WifiScanController` compartilhado, que só atualiza a lista quando o Android confirma via broadcast `SCAN_RESULTS_AVAILABLE_ACTION`. `isScanning` agora reflete isso na UI (indicador de carregamento) - antes era uma variável sem uso. |
| 4 | Mesmo bloco de lógica de permissão + scan duplicado em duas telas (risco de divergir ao corrigir só uma) | idem | Extraído para `rememberWifiScanController()`, usado pelas duas telas. |
| 5 | Bug introduzido *durante a própria correção do #3*: inicializar a permissão fora do bloco `remember` que cria o controller fazia o valor reverter para "sem permissão" a cada recomposição, destruindo a concessão que o usuário acabara de dar | `WifiScanController` | Inicialização movida para dentro do único bloco `remember` que cria o controller. |
| 6 | Arquivo de log crescia para sempre, e cada leitura carregava o arquivo inteiro na memória antes de pegar só as últimas linhas | `ReportLogger` | Log é recortado automaticamente ao passar de ~200 KB. |
| 7 | I/O de arquivo (salvar relatório, listar relatórios/logs, calcular uso de armazenamento, limpar dados) rodava **na thread principal**, podendo travar a UI por um instante perceptível | `ScannerScreen`, `LogsScreen`, `SettingsScreen` | Todo esse trabalho agora roda em `Dispatchers.IO` via coroutines; telas mostram um indicador de carregamento enquanto isso. |
| 8 | Botões de ação destrutiva em Configurações podiam ser tocados várias vezes em sequência rápida | `SettingsScreen` | Botões desabilitados (`isBusy`) enquanto uma ação está em andamento. |
| 9 | `NetworkCard`/`EncryptionBadge` duplicados entre telas | `ScannerScreen` | Extraídos para `ui/components/NetworkCards.kt`, reutilizados. |
| 10 | Listas (`LazyColumn`) sem `key` estável, forçando recomposição desnecessária de itens ao reordenar | Scanner/WPS | `key = { it.bssid }` adicionado (BSSID é único por rede). |

## Como publicar uma release (APK automático)

```bash
git tag v0.3.0
git push origin v0.3.0
```

Isso dispara o workflow `release.yml`, que builda o APK e cria uma
GitHub Release com o arquivo anexado automaticamente. Para assinar com
uma chave de release própria (recomendado antes de distribuir fora do
GitHub), configure estes 4 segredos em `Settings → Secrets and
variables → Actions`:

| Secret | Valor |
|---|---|
| `RELEASE_KEYSTORE_BASE64` | Sua keystore `.jks` codificada em base64 (`base64 -i chave.jks`) |
| `RELEASE_KEYSTORE_PASSWORD` | Senha da keystore |
| `RELEASE_KEY_ALIAS` | Alias da chave dentro da keystore |
| `RELEASE_KEY_PASSWORD` | Senha da chave |

Sem esses segredos, a release sai assinada com a chave debug padrão do
Android (funciona para instalar e testar, não deve ir para lojas de apps
— isso fica marcado no nome do arquivo: `*-debug-signed.apk`).

## Requisitos para compilar

- Android Studio (recomendado) **ou** JDK 17 + Gradle 8.7 na linha de comando
- Android SDK (compileSdk 34, minSdk 26)
- O `gradle-wrapper.jar` não está incluído neste pacote (foi gerado em um
  ambiente sem acesso à internet). Antes de usar `./gradlew`, rode uma vez:

  ```bash
  gradle wrapper --gradle-version 8.7
  ```

  Ou simplesmente abra o projeto no Android Studio — ele gera o wrapper
  sozinho na primeira sincronização.

## Permissões usadas

| Permissão | Para quê |
|---|---|
| `ACCESS_WIFI_STATE` | Ler resultados de scan |
| `CHANGE_WIFI_STATE` | Solicitar um novo scan |
| `ACCESS_FINE_LOCATION` / `ACCESS_COARSE_LOCATION` | Exigido pelo próprio Android para expor SSID/BSSID nos resultados de scan (regra do sistema desde o Android 8, não específica deste app) |

Nenhuma permissão de rede "perigosa" (acesso root, modo monitor do rádio,
injeção de pacotes) é solicitada ou usada.

## Estrutura do projeto

```
app/src/main/java/com/eduwifi/security/
├── MainActivity.kt          # navegação (bottom bar + grafo aninhado "Mais")
├── model/
│   ├── NetworkInfo.kt       # modelo de dados de rede + tipos de criptografia
│   └── AttackTopic.kt       # conteúdo didático (texto) dos ataques explicados
├── ui/
│   ├── screens/             # Scanner, WpsCheck, PasswordStrength, Learn,
│   │                        # More, Logs, Resources, Settings
│   ├── components/          # WifiScanController, NetworkCard (compartilhados)
│   └── theme/                # tema Compose
└── util/
    ├── WifiScanHelper.kt         # wrapper passivo sobre WifiManager
    ├── PasswordStrengthAnalyzer.kt
    ├── AppDataManager.kt         # limpeza de cache/logs/dados
    └── ReportLogger.kt           # relatórios (JSON) e logs locais

app/src/test/                # testes unitários (JUnit)
app/src/androidTest/         # testes instrumentados de UI (Compose Test)
docs/                        # site estático para GitHub Pages
SECURITY.md                  # modelo de ameaça e decisões de segurança
TESTING.md                   # checklist de testes e requisitos de ambiente
```

## Licença e aviso legal

Projeto de código aberto para fins educacionais. O uso de qualquer
conhecimento de segurança aprendido aqui contra redes que não sejam suas
ou sem autorização explícita do responsável pode configurar crime (no
Brasil, aplicam-se dispositivos como a Lei 12.737/2012 e o art. 154-A do
Código Penal, entre outros, dependendo da conduta). Os autores não se
responsabilizam pelo uso indevido.
