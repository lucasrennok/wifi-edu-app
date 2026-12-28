# Segurança do projeto WiFiSec Edu

Este documento descreve o modelo de ameaça, os dados tratados pelo app e
as decisões de segurança tomadas no código — tanto para transparência de
quem for auditar o projeto quanto como referência de boas práticas.

## O que o app faz e não faz

| Capacidade | Status |
|---|---|
| Ler resultados de scan Wi-Fi já recebidos pelo rádio do aparelho | ✅ Sim (passivo) |
| Mostrar criptografia/sinal/canal de redes ao alcance | ✅ Sim |
| Detectar se WPS está anunciado como habilitado | ✅ Sim (lê só a flag pública do beacon) |
| Analisar entropia de uma senha digitada pelo usuário | ✅ Sim (local, em memória) |
| Enviar frames de deauth / DoS | ❌ Nunca |
| Testar PIN WPS contra um roteador | ❌ Nunca |
| Força bruta / dicionário contra uma rede real | ❌ Nunca |
| Capturar ou tentar quebrar handshakes de terceiros | ❌ Nunca |
| Spoofing ativo de MAC | ❌ Nunca |
| Enviar qualquer dado para servidores externos | ❌ Nunca (o app não tem backend; `usesCleartextTraffic="false"` no manifesto) |

## Dados tratados e onde ficam

- **Resultados de scan**: lidos via `WifiManager`, mantidos em memória
  (estado do Compose) enquanto a tela está aberta. Não são persistidos a
  menos que o usuário toque explicitamente em "salvar relatório".
- **Senha digitada no Analisador de Força**: nunca sai do processo do
  app, nunca é gravada em disco, nunca é enviada a lugar nenhum. É
  descartada quando a tela é fechada ou o app vai para segundo plano
  (estado do Compose não sobrevive a isso).
- **Relatórios salvos** (`files/reports/*.json`): snapshot do resultado
  de um scan (SSID, BSSID, criptografia, sinal, flag de WPS) no
  armazenamento privado do app (`Context.filesDir`), não acessível a
  outros apps em um aparelho não rootado. Não contêm senhas.
- **Logs** (`files/logs/app.log`): registram ações do usuário dentro do
  app (ex: "scan executado", "relatório salvo") para fins de
  depuração/histórico, nunca conteúdo sensível como senhas.
- **Backup**: `android:allowBackup="false"` e regras de
  `data_extraction_rules.xml` excluem explicitamente arquivos, banco de
  dados e preferências do backup automático do Android, para que
  relatórios locais não acabem replicados em backups na nuvem do usuário
  sem controle explícito.

## Permissões e por que são mínimas

Veja a tabela completa no `README.md`. Resumo: só permissões de leitura
de estado de Wi-Fi e localização (exigida pelo próprio Android para
expor SSID/BSSID em resultados de scan desde a API 26 — não é uma
escolha deste app, é uma regra do sistema operacional). Nenhuma
permissão de rede "perigosa" é declarada:

- Sem `CHANGE_NETWORK_STATE` além do necessário para iniciar um scan
- Sem acesso a `INTERNET` com propósito de envio de dados (o app não
  declara `android.permission.INTERNET`, então nem conseguiria enviar
  nada mesmo que quisesse — único "acesso à rede" é abrir links externos
  do navegador do sistema, que usa seu próprio processo)
- Sem exigência de root

## Build e cadeia de confiança

- `isMinifyEnabled = true` no build de release, com regras de ProGuard
  mínimas e explícitas (`app/proguard-rules.pro`)
- CI (`build.yml`) roda lint + testes unitários antes de qualquer build
- Dependências vêm só do Google Maven e Maven Central (repositórios
  padrão declarados em `settings.gradle.kts`), sem repositórios de
  terceiros não auditados
- O workflow de release (`release.yml`) só assina o APK com uma chave de
  release se os segredos `RELEASE_KEYSTORE_*` estiverem configurados no
  repositório; caso contrário, cai para a assinatura debug padrão do
  Android e isso fica explícito no nome do artefato gerado

## Reportando problemas de segurança

Este é um projeto educacional mantido por estudantes/entusiastas, sem
SLA formal. Para reportar uma vulnerabilidade real no código do app
(não no conteúdo educacional), abra uma *issue* no repositório descrevendo
o problema, ou contate o mantenedor diretamente se preferir não tornar o
problema público antes de uma correção.

## Aviso legal

O conteúdo educacional deste projeto (aba "Aprenda" e o site) explica
*conceitos* de segurança de redes Wi-Fi para fins de estudo. O app não
fornece, e nunca fornecerá, ferramentas operacionais de ataque. O uso de
qualquer conhecimento aqui contido contra redes de terceiros sem
autorização explícita é de responsabilidade exclusiva de quem o fizer.
