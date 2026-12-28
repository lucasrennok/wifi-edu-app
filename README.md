<img src="docs/img/icone.svg" width="96" alt="Ícone do WifiSec">

# WifiSec

App Android que mostra como as redes Wi-Fi à sua volta estão protegidas, testa a força da sua senha e explica como os ataques mais comuns funcionam e como se defender deles.

[Baixar o APK](https://github.com/lucasrennok/wifi-edu-app/releases/latest/download/app-debug.apk) | [Site do projeto](https://lucasrennok.github.io/wifi-edu-app/) | [Todas as versões](https://github.com/lucasrennok/wifi-edu-app/releases)

<p>
  <img src="docs/img/tela-scanner.webp" width="24%" alt="Tela Scanner">
  <img src="docs/img/tela-wps.webp" width="24%" alt="Tela WPS">
  <img src="docs/img/tela-senha.webp" width="24%" alt="Tela Senha">
  <img src="docs/img/tela-aprenda.webp" width="24%" alt="Tela Aprenda">
</p>

## O que o app faz

| Aba | Para que serve |
|---|---|
| **Scanner** | Lista as redes ao alcance com criptografia, sinal e canal, e alerta sobre redes abertas ou WEP. O resultado pode ser salvo como relatório. |
| **WPS** | Mostra quais redes anunciam o WPS ligado, para você saber se precisa desligar o do seu roteador. |
| **Senha** | Calcula a entropia da senha, estima o tempo para adivinhá-la e sugere melhorias. |
| **Aprenda** | Nove tópicos sobre ataques e defesa: deauth, MAC spoofing, WPS, força bruta, handshake, Evil Twin, KRACK, phishing em redes públicas, VPN e DNS seguro. |
| **Mais** | Relatórios e logs, links de estudo e limpeza dos dados do app. |

## Instalar no celular

Precisa de Android 8 ou mais novo.

1. Baixe o [`app-debug.apk`](https://github.com/lucasrennok/wifi-edu-app/releases/latest/download/app-debug.apk) pelo celular e abra o arquivo.
2. Se o Android pedir, permita instalar apps do navegador que você usou.
3. Abra o WifiSec, ligue a localização do celular e conceda a permissão. O Android exige isso para mostrar o nome das redes.
4. Na aba Scanner, toque no botão de atualizar.

Se o Android recusar uma atualização, desinstale a versão anterior e instale a nova. Isso apaga os relatórios salvos.

## Como funciona

O app usa a API de Wi-Fi do próprio Android para ler os anúncios que os roteadores já transmitem. A partir deles, identifica o tipo de criptografia, o canal, a força do sinal e se o WPS está ligado. O Android limita a frequência dos scans, então a lista pode demorar a mudar se você atualizar várias vezes seguidas.

O teste de senha roda na memória do celular, e a senha não é salva. Os relatórios ficam no armazenamento privado do app e só saem dali se você compartilhar.

O WifiSec não é uma ferramenta de ataque. Ele não derruba conexões, não testa PIN nem senha em roteadores, não captura handshakes e não pede root.

| Permissão | Motivo |
|---|---|
| `ACCESS_WIFI_STATE` | Ler o resultado do scan |
| `CHANGE_WIFI_STATE` | Pedir um novo scan |
| `ACCESS_FINE_LOCATION` e `ACCESS_COARSE_LOCATION` | Exigidas pelo Android para mostrar o nome e o endereço das redes |

O app não pede permissão de internet. Mais detalhes em [SECURITY.md](SECURITY.md).

## Executar o código

Pelo **Android Studio**: clone o repositório, abra a pasta, espere a sincronização e clique em Run com um celular conectado. O emulador abre o app, mas não enxerga as redes reais à sua volta.

```bash
git clone https://github.com/lucasrennok/wifi-edu-app.git
```

Pelo **terminal**, você precisa do JDK 17, do Gradle 8.7 e do Android SDK 34:

```bash
cd wifi-edu-app
gradle assembleDebug        # gera app/build/outputs/apk/debug/app-debug.apk
gradle installDebug         # instala no celular conectado por USB
gradle testDebugUnitTest    # roda os testes unitários
```

O `gradle-wrapper.jar` não está no repositório. Para usar `./gradlew`, rode antes `gradle wrapper --gradle-version 8.7`.

Para abrir o **site** localmente:

```bash
cd docs
python -m http.server 8000
```

Depois acesse `http://localhost:8000`.

## Estrutura

```
app/src/main/java/com/eduwifi/security/
├── MainActivity.kt   navegação entre as abas
├── model/            dados das redes e textos da aba Aprenda
├── ui/               telas, componentes e tema (Jetpack Compose)
└── util/             scan, análise de senha, relatórios e limpeza
app/src/test/         testes unitários
docs/                 site publicado no GitHub Pages
```

A cada push na `main`, o [workflow](.github/workflows/release-and-pages.yml) gera o APK, publica uma release e atualiza o site.

## Uso responsável

Este projeto é para estudo e para auditar redes suas ou com autorização explícita do responsável. Usar técnicas de ataque em redes de terceiros pode ser crime. No Brasil, veja a Lei 12.737/2012 e o art. 154-A do Código Penal.
