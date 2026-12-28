# Testes e checklist de qualidade — WiFiSec Edu

## Automatizados (rodam no CI a cada push/PR)

| Tipo | Ferramenta | O que cobre |
|---|---|---|
| Lint Android | `gradle lint` | Problemas de código, recursos não usados, acessibilidade básica, uso de APIs depreciadas |
| Testes unitários | JUnit (`src/test`) | `PasswordStrengthAnalyzer` (entropia, classificação, sugestões), `AttackTopics` (integridade do conteúdo didático) |
| Build de release | `gradle assembleRelease` | Garante que o ProGuard/R8 não quebra a compilação com `isMinifyEnabled = true` |

### Rodando localmente

```bash
gradle testDebugUnitTest
gradle lint
gradle connectedAndroidTest   # requer emulador/dispositivo conectado
```

## Testes instrumentados (UI)

Local: `app/src/androidTest/java/com/eduwifi/security/`

- `AppLaunchTest`: verifica que o app abre sem crash e que a barra de
  navegação inferior mostra as 5 abas esperadas (Scanner, WPS, Senha,
  Aprenda, Mais).
- `SettingsScreenTest`: verifica que a tela de Configurações mostra os
  botões de limpeza esperados e que o diálogo de confirmação aparece
  antes de qualquer ação destrutiva.

## Checklist manual (feito antes de cada release)

### Funcional
- [ ] Scanner lista redes reais do ambiente de teste e atualiza ao tocar no botão de atualizar
- [ ] Permissão de localização é solicitada corretamente na primeira vez e a tela se recupera se negada
- [ ] Analisador de senha calcula entropia coerente para senhas de teste conhecidas (ex: "123456" = fraca, senha aleatória de 16 caracteres = forte)
- [ ] Verificação de WPS reflete corretamente redes com e sem WPS habilitado no ambiente de teste
- [ ] Salvar relatório no Scanner cria um arquivo visível em Mais → Relatórios e Logs
- [ ] Compartilhar relatório abre o seletor de apps do Android com o texto correto
- [ ] Apagar relatório individual remove só aquele relatório
- [ ] Configurações → Limpar cache / logs / antigos / tudo funcionam e atualizam o contador de uso de armazenamento
- [ ] Todos os links da aba Recursos abrem no navegador padrão

### Segurança / privacidade
- [ ] Nenhuma senha digitada no Analisador aparece em `adb logcat` durante o uso
- [ ] Nenhum arquivo de relatório contém a senha de nenhuma rede (só metadados: SSID, BSSID, tipo de criptografia, sinal, flag de WPS)
- [ ] `adb backup` não extrai dados do app (valida `allowBackup="false"`)
- [ ] App funciona sem a permissão `INTERNET` declarada (confirma que não há como vazar dados pela rede mesmo que houvesse um bug)
- [ ] Rodar `gradle lint` sem alertas de segurança não resolvidos (ex: `TrustAllX509TrustManager`, `HardcodedDebugMode`)

### Compatibilidade
- [ ] Testado em pelo menos um dispositivo/emulador Android 8 (API 26, `minSdk`) e um Android 14 (API 34, `targetSdk`)
- [ ] Rotação de tela não perde o estado da tela atual nem derruba a sessão de scan
- [ ] Modo escuro e modo claro renderizam corretamente em todas as abas

## Requisitos de ambiente para desenvolver/testar

- Android Studio Koala (2024.1) ou mais recente
- JDK 17
- Android SDK Platform 34 + Build-Tools correspondentes
- Um dispositivo físico ou emulador com rádio Wi-Fi (emuladores do
  Android Studio simulam uma rede Wi-Fi fictícia por padrão, suficiente
  para testar a UI, mas não substitui testar em hardware real para
  validar os dados de scan)

## O que ainda não está automatizado (próximos passos)

- Testes instrumentados cobrindo a aba WPS e o fluxo completo de salvar/
  compartilhar/apagar relatório (hoje só há checklist manual para isso)
- Teste de carga do parsing de relatórios JSON com um histórico muito
  grande (centenas de arquivos)
- Verificação automatizada de acessibilidade (TalkBack) além do que o
  lint padrão já cobre
