package com.eduwifi.security.model

/**
 * Conteúdo 100% didático (texto) sobre como certos ataques de rede
 * funcionam na teoria, para fins de estudo em cibersegurança.
 *
 * Nenhuma classe deste arquivo executa, envia pacotes ou interage com
 * qualquer rede - é só um catálogo de texto exibido na aba "Aprenda".
 */
data class AttackSection(val heading: String, val body: String)

data class AttackTopic(
    val id: String,
    val title: String,
    val tagline: String,
    val sections: List<AttackSection>,
    val defenseTips: List<String>
)

object AttackTopics {

    val deauth = AttackTopic(
        id = "deauth",
        title = "Desautenticação (Deauth) e DoS",
        tagline = "Como e por que um dispositivo pode ser forçado a desconectar de uma rede",
        sections = listOf(
            AttackSection(
                "O que é",
                "No padrão 802.11 (Wi-Fi), existem três tipos de quadros: de dados, de controle e de " +
                    "gerenciamento. O quadro de 'deauthentication' é um quadro de gerenciamento que diz a um " +
                    "dispositivo 'você não está mais autenticado nesta rede, desconecte'. Esse recurso existe " +
                    "legitimamente para o próprio roteador encerrar sessões (por exemplo, ao reiniciar)."
            ),
            AttackSection(
                "Por que é um problema",
                "Nas versões originais do 802.11, esses quadros de gerenciamento não eram autenticados nem " +
                    "criptografados. Isso significa que, tecnicamente, qualquer transmissor dentro do alcance " +
                    "de rádio poderia forjar um quadro de deauth alegando vir do roteador ou do cliente, " +
                    "derrubando a conexão de terceiros sem precisar da senha da rede - um ataque de negação " +
                    "de serviço (DoS), não uma invasão."
            ),
            AttackSection(
                "Para que isso é usado na prática (bom e mau uso)",
                "Pesquisadores de segurança usam esse conhecimento para testar a resiliência de uma rede e " +
                    "demonstrar a importância do 802.11w. De forma maliciosa, é usado para forçar a " +
                    "reconexão de um dispositivo e assim capturar o handshake de autenticação (ver o tópico " +
                    "'Handshake e parsing'), ou simplesmente para incomodar/sabotar uma rede."
            ),
            AttackSection(
                "Como isso foi corrigido",
                "O padrão 802.11w (Management Frame Protection) assina criptograficamente os quadros de " +
                    "gerenciamento, incluindo o de deauth, tornando a falsificação detectável/inválida. O " +
                    "WPA3 exige 802.11w; em redes WPA2 ele costuma ser opcional, então nem todo roteador " +
                    "antigo está protegido mesmo que suporte a função."
            )
        ),
        defenseTips = listOf(
            "Use WPA3 quando o roteador e os dispositivos suportarem.",
            "Se estiver em WPA2, verifique se há opção de ativar '802.11w' / 'Protected Management Frames' nas configurações do roteador.",
            "Mantenha o firmware do roteador atualizado.",
            "Desconexões repentinas e repetidas em uma rede específica são um sinal para investigar, não necessariamente um ataque."
        )
    )

    val macSpoofing = AttackTopic(
        id = "mac_spoofing",
        title = "MAC Spoofing (falsificação de endereço MAC)",
        tagline = "Por que o endereço MAC não é uma identidade confiável",
        sections = listOf(
            AttackSection(
                "O que é um endereço MAC",
                "Cada interface de rede tem um endereço MAC (Media Access Control) de 48 bits, teoricamente " +
                    "único, gravado de fábrica. Ele é usado na camada de enlace para identificar dispositivos " +
                    "dentro de uma rede local."
            ),
            AttackSection(
                "Por que pode ser falsificado",
                "Diferente de um número de série gravado em hardware de forma imutável, o endereço MAC " +
                    "usado pelo sistema operacional é apenas um valor configurável em software na maioria " +
                    "das placas de rede. Trocar esse valor ('spoofing') é tecnicamente simples e, inclusive, " +
                    "é um recurso legítimo oferecido por sistemas operacionais modernos para proteger a " +
                    "privacidade do usuário ao se conectar em redes públicas (MAC aleatório por rede)."
            ),
            AttackSection(
                "Uso malicioso",
                "Se um roteador usa filtro de MAC (uma lista de endereços permitidos) como única camada de " +
                    "segurança, um atacante que descubra um MAC autorizado - simplesmente observando o " +
                    "tráfego da rede, já que o MAC trafega sem criptografia mesmo em redes WPA2 - pode " +
                    "falsificar esse endereço para contornar o filtro."
            )
        ),
        defenseTips = listOf(
            "Nunca use filtro de MAC como única proteção da rede - trate-o como uma camada extra, não a principal.",
            "A criptografia (WPA2/WPA3 com senha forte) é a proteção real; o filtro de MAC é só obscuridade.",
            "Monitore dispositivos conectados periodicamente pelo app do roteador ou um scanner de rede."
        )
    )

    val wps = AttackTopic(
        id = "wps",
        title = "WPS: PINs padrão, PIN nulo e ataques online/offline",
        tagline = "Por que o Wi-Fi Protected Setup é considerado uma falha de design",
        sections = listOf(
            AttackSection(
                "O que é o WPS",
                "O WPS foi criado para facilitar a conexão de dispositivos sem digitar a senha completa: " +
                    "basta inserir um PIN numérico de 8 dígitos (ou apertar um botão físico no roteador - o " +
                    "modo 'push-button', que não tem essa falha)."
            ),
            AttackSection(
                "A falha estrutural do PIN",
                "No modo PIN, o protocolo original confirma a primeira metade (4 dígitos) e a segunda " +
                    "metade (os últimos 3 dígitos, já que o 8º é um checksum) de forma separada, cada uma " +
                    "com sua própria mensagem de confirmação. Isso reduz o espaço de busca de 10^8 " +
                    "combinações para, na prática, 10^4 + 10^3 tentativas no pior caso - uma diferença " +
                    "enorme, documentada publicamente desde 2011 (pesquisa de Stefan Viehböck)."
            ),
            AttackSection(
                "Ataque 'online' (tentativa direta contra o roteador)",
                "Consiste em testar PINs diretamente contra o roteador, um de cada vez, explorando a falha " +
                    "acima. É chamado de 'online' porque cada tentativa depende de uma resposta em tempo " +
                    "real do roteador. A maioria dos roteadores modernos se defende com 'lockout': após " +
                    "algumas tentativas (tipicamente 3), bloqueia novas tentativas de WPS por um tempo."
            ),
            AttackSection(
                "Ataque 'offline' (ex: Pixie Dust)",
                "Alguns roteadores com firmware antigo geram os números aleatórios (nonces) do protocolo " +
                    "WPS de forma previsível (baixa entropia). Nesses casos, basta capturar uma única troca " +
                    "de mensagens WPS e calcular o PIN matematicamente offline, sem precisar continuar " +
                    "interagindo com o roteador - e por isso não é bloqueado pelo lockout. Isso ficou " +
                    "conhecido como ataque 'Pixie Dust' (2014) e só afeta implementações com essa falha de " +
                    "geração aleatória, não o protocolo WPS como um todo."
            ),
            AttackSection(
                "PINs padrão de fábrica",
                "Pesquisadores identificaram que vários fabricantes geravam o PIN padrão a partir de um " +
                    "algoritmo previsível aplicado ao endereço MAC do próprio roteador (documentado " +
                    "publicamente). Um roteador que nunca teve o PIN alterado manualmente pode ter seu PIN " +
                    "'adivinhado' apenas calculando a partir do MAC, sem nenhuma tentativa de força bruta."
            ),
            AttackSection(
                "PIN nulo / vazio",
                "Uma falha de implementação (não do protocolo) encontrada em alguns firmwares antigos " +
                    "aceitava um PIN vazio como válido para autenticação WPS, um bug de validação básico " +
                    "que foi corrigido em atualizações posteriores dos fabricantes afetados."
            )
        ),
        defenseTips = listOf(
            "A recomendação mais simples e eficaz: desative o WPS inteiramente nas configurações do roteador.",
            "Se precisar do WPS, prefira o modo 'push-button' (botão físico) ao invés do modo PIN.",
            "Atualize o firmware do roteador - fabricantes já corrigiram boa parte das falhas de entropia conhecidas.",
            "Troque o PIN padrão se o roteador permitir e não desativar o WPS."
        )
    )

    val bruteforce = AttackTopic(
        id = "bruteforce",
        title = "Força bruta e ataques de dicionário",
        tagline = "Por que o comprimento e a aleatoriedade da senha importam mais que a 'complexidade'",
        sections = listOf(
            AttackSection(
                "Força bruta pura",
                "Testa sistematicamente todas as combinações possíveis de caracteres até encontrar a " +
                    "senha correta. O tempo necessário cresce exponencialmente com o comprimento da senha e " +
                    "o tamanho do alfabeto usado (minúsculas, maiúsculas, números, símbolos) - é por isso " +
                    "que o Analisador de Senha deste app mostra a 'entropia' em bits como métrica principal."
            ),
            AttackSection(
                "Ataque de dicionário",
                "Em vez de tentar tudo, usa listas de senhas reais já vazadas em outros incidentes " +
                    "(wordlists), porque pessoas tendem a reutilizar padrões previsíveis (nomes, datas, " +
                    "'123456', nome do provedor de internet). É muito mais rápido que força bruta pura " +
                    "justamente porque explora o comportamento humano, não a matemática da senha."
            ),
            AttackSection(
                "Wordlists e como se integram a um ataque",
                "Uma wordlist é só um arquivo de texto com uma senha candidata por linha. Ferramentas de " +
                    "auditoria testam cada linha contra o alvo (online) ou contra um hash capturado " +
                    "(offline). Wordlists conhecidas publicamente incluem listas de senhas vazadas em " +
                    "incidentes de segurança já tornados públicos (ex: rockyou.txt) e coleções como o " +
                    "SecLists, mantidas pela comunidade de segurança para fins de teste. Ferramentas também " +
                    "aplicam 'regras de mutação' (mangling rules) sobre uma wordlist base - por exemplo, " +
                    "trocar letras por números parecidos (leetspeak: 'senha' → 's3nh4') ou adicionar um ano " +
                    "no final - para cobrir variações comuns sem precisar de uma lista maior."
            ),
            AttackSection(
                "Online vs. offline",
                "Um ataque 'online' testa senhas diretamente contra o serviço alvo (ex: tela de login do " +
                    "roteador), limitado pela velocidade de resposta e por eventuais bloqueios de tentativa. " +
                    "Um ataque 'offline' testa senhas contra um hash ou handshake já capturado, sem " +
                    "depender do alvo responder - por isso pode ser muito mais rápido (limitado só pelo " +
                    "hardware do atacante) e não é detectado pela rede alvo."
            )
        ),
        defenseTips = listOf(
            "Use senhas longas (16+ caracteres) e geradas aleatoriamente, não memoráveis.",
            "Nunca reutilize a senha do Wi-Fi em outros serviços.",
            "Evite palavras de dicionário, nomes, datas e sequências óbvias.",
            "Use o Analisador de Senha deste app para checar a entropia antes de definir a senha do seu roteador."
        )
    )

    val handshake = AttackTopic(
        id = "handshake",
        title = "Handshake de 4 vias e parsing",
        tagline = "Como cliente e roteador provam que conhecem a senha, sem transmiti-la",
        sections = listOf(
            AttackSection(
                "O que o handshake prova",
                "Ao se conectar a uma rede WPA/WPA2, cliente e roteador trocam 4 mensagens (o '4-way " +
                    "handshake') para derivar uma chave de sessão a partir da senha da rede (PSK) - sem " +
                    "nunca transmitir a senha em si pelo ar."
            ),
            AttackSection(
                "As 4 mensagens, resumidamente",
                "1) O roteador envia um número aleatório (ANonce). 2) O cliente gera seu próprio número " +
                    "aleatório (SNonce), calcula a chave temporária (PTK) combinando PSK + ANonce + SNonce " +
                    "+ os endereços MAC de ambos, e envia o SNonce de volta junto com um código de " +
                    "integridade (MIC) calculado com a PTK. 3) O roteador, que agora também consegue " +
                    "calcular a PTK, confirma e instala a chave. 4) O cliente confirma a instalação."
            ),
            AttackSection(
                "O que uma ferramenta de auditoria faz com isso",
                "Ferramentas como o aircrack-ng capturam esses 4 pacotes (o 'parsing' é simplesmente " +
                    "extrair ANonce, SNonce, MIC e os endereços MAC desses pacotes) e depois tentam, " +
                    "offline, recalcular a PTK e o MIC para cada senha candidata de uma wordlist. Quando o " +
                    "MIC calculado bate com o MIC capturado, a senha candidata está correta. Isso é " +
                    "possível porque capturar o handshake não exige estar 'conectado' à rede, só estar " +
                    "ouvindo o tráfego no momento em que um dispositivo se associa (por isso um deauth é " +
                    "às vezes combinado com essa técnica: forçar uma reconexão para capturar o handshake " +
                    "de novo)."
            ),
            AttackSection(
                "Por que a força da senha ainda importa",
                "O protocolo em si (o cálculo matemático do handshake) é considerado seguro; o que " +
                    "determina se o ataque offline tem sucesso é unicamente se a senha testada está na " +
                    "wordlist do atacante ou é curta o suficiente para força bruta. WPA3 (com SAE) resolve " +
                    "esse ponto ao tornar o processo resistente a esse tipo de ataque offline mesmo com " +
                    "senhas mais fracas."
            )
        ),
        defenseTips = listOf(
            "Use WPA3-SAE quando disponível - foi desenhado especificamente para resistir a esse tipo de ataque offline.",
            "Em WPA2, uma senha com entropia alta (ver Analisador de Senha) é sua principal defesa.",
            "Desconfie de quedas de conexão inesperadas e repetidas - pode indicar tentativa de forçar reconexão."
        )
    )

    val evilTwin = AttackTopic(
        id = "evil_twin",
        title = "Evil Twin / ponto de acesso falso (Rogue AP)",
        tagline = "Como um roteador falso pode se passar por uma rede legítima",
        sections = listOf(
            AttackSection(
                "O que é",
                "Um 'Evil Twin' é um ponto de acesso Wi-Fi criado por um atacante usando o mesmo nome " +
                    "(SSID) de uma rede legítima e confiável - por exemplo, o Wi-Fi de um aeroporto, café ou " +
                    "hotel. Dispositivos próximos, ou pessoas escolhendo manualmente a rede na lista, podem " +
                    "se conectar a ele pensando ser a rede real."
            ),
            AttackSection(
                "Por que funciona",
                "O protocolo Wi-Fi não garante que um SSID pertence a um único dono: qualquer roteador " +
                    "pode anunciar o nome que quiser. Em redes abertas (sem senha), que são a maioria das " +
                    "redes públicas, não há nenhuma verificação criptográfica de que o ponto de acesso é " +
                    "'o de verdade'. Muitos dispositivos também reconectam automaticamente a SSIDs já " +
                    "conhecidos, o que o atacante explora replicando o nome de uma rede que a vítima já " +
                    "usou antes."
            ),
            AttackSection(
                "O que o atacante ganha",
                "Uma vez que o tráfego passa pelo ponto de acesso falso, o atacante pode inspecionar " +
                    "conexões não criptografadas, redirecionar para páginas de login falsas (ver o tópico " +
                    "'Phishing em portais cativos') ou tentar ataques adicionais de MITM contra o tráfego " +
                    "que não usa HTTPS/TLS de ponta a ponta."
            )
        ),
        defenseTips = listOf(
            "Desative a reconexão automática a redes Wi-Fi abertas conhecidas nas configurações do celular.",
            "Prefira sempre HTTPS - verifique o cadeado do navegador; isso protege o conteúdo mesmo numa rede comprometida.",
            "Use uma VPN confiável em redes públicas (ver tópico 'VPN e DNS seguro').",
            "Se um SSID familiar aparecer sem senha onde antes pedia senha, ou duplicado na lista, desconfie."
        )
    )

    val krack = AttackTopic(
        id = "krack",
        title = "KRACK (Key Reinstallation Attack)",
        tagline = "Uma falha de 2017 no próprio protocolo WPA2, já corrigida",
        sections = listOf(
            AttackSection(
                "O que é",
                "KRACK (2017, pesquisa de Mathy Vanhoef) explorou uma falha na forma como o 4-way " +
                    "handshake do WPA2 era implementado: um atacante posicionado entre cliente e roteador " +
                    "podia manipular a retransmissão da terceira mensagem do handshake para forçar o " +
                    "dispositivo a reinstalar uma chave de criptografia já usada, com um contador de nonce " +
                    "reiniciado - quebrando a garantia de que cada pacote usa uma chave única."
            ),
            AttackSection(
                "Por que foi grave",
                "Diferente de um ataque de senha, o KRACK não precisava da senha da rede: explorava o " +
                    "protocolo em si, afetando praticamente todo dispositivo com WPA2 na época (clientes, " +
                    "não só roteadores). Isso permitia, em certas condições, decifrar ou injetar pacotes na " +
                    "comunicação."
            ),
            AttackSection(
                "Status atual",
                "Foi corrigido via atualizações de software/firmware em praticamente todos os sistemas " +
                    "operacionais e fabricantes de roteador logo após a divulgação responsável da falha. O " +
                    "WPA3 foi desenhado considerando essa classe de problema e é estruturalmente mais " +
                    "resistente. Hoje o KRACK serve principalmente como exemplo didático de por que manter " +
                    "tudo atualizado importa mesmo quando a senha da rede é forte."
            )
        ),
        defenseTips = listOf(
            "Mantenha o sistema operacional de todos os seus dispositivos atualizado, não só o roteador.",
            "Atualize o firmware do roteador regularmente - a maioria dos fabricantes já corrigiu isso há anos.",
            "Prefira WPA3 quando disponível, desenhado para evitar essa classe de falha."
        )
    )

    val captivePortalPhishing = AttackTopic(
        id = "captive_portal_phishing",
        title = "Phishing em portais cativos / redes públicas",
        tagline = "Como páginas de login falsas de Wi-Fi público enganam pessoas",
        sections = listOf(
            AttackSection(
                "O que é um portal cativo",
                "Muitas redes Wi-Fi públicas legítimas (hotéis, aeroportos, cafés) redirecionam o primeiro " +
                    "acesso a uma página de login ou termos de uso antes de liberar a internet - isso é " +
                    "chamado de 'portal cativo' e é uma prática normal e esperada."
            ),
            AttackSection(
                "Como isso é abusado",
                "Um atacante pode copiar o visual desse portal cativo (ou de uma rede social, e-mail " +
                    "corporativo etc.) e hospedá-lo numa rede Evil Twin, pedindo credenciais, dados de " +
                    "cartão 'para verificação de identidade', ou instalando um certificado/perfil malicioso " +
                    "no dispositivo sob o pretexto de 'liberar o acesso'. É um ataque de engenharia social " +
                    "que usa a familiaridade com portais cativos legítimos a seu favor."
            ),
            AttackSection(
                "Sinais de alerta",
                "Pedido de senha de e-mail/rede social (portais cativos legítimos nunca pedem isso), " +
                    "solicitação de dados de pagamento para 'Wi-Fi grátis', certificado ou perfil de " +
                    "configuração para instalar, ou URL da página de login que não bate com o nome do " +
                    "estabelecimento."
            )
        ),
        defenseTips = listOf(
            "Nunca digite a senha de e-mail, rede social ou banco numa página de login de Wi-Fi público.",
            "Desconfie de qualquer portal cativo pedindo dados de cartão de crédito.",
            "Nunca instale um certificado ou perfil de configuração sugerido por uma rede Wi-Fi pública.",
            "Prefira usar dados móveis ou uma VPN confiável em vez de confiar cegamente em Wi-Fi público."
        )
    )

    val vpnAndSecureDns = AttackTopic(
        id = "vpn_secure_dns",
        title = "VPN e DNS seguro (defesa, não ataque)",
        tagline = "Como proteger seu tráfego mesmo numa rede Wi-Fi não confiável",
        sections = listOf(
            AttackSection(
                "O que uma VPN realmente protege",
                "Uma VPN (rede privada virtual) cria um túnel criptografado entre seu dispositivo e um " +
                    "servidor remoto. Isso significa que, mesmo numa rede Wi-Fi maliciosa (incluindo um " +
                    "Evil Twin), quem estiver observando o tráfego local vê apenas dados criptografados " +
                    "indo para o servidor da VPN - não o conteúdo real do que você acessa."
            ),
            AttackSection(
                "O que uma VPN não protege",
                "Uma VPN não torna um site inseguro (HTTP, sem TLS) seguro magicamente - ela só protege o " +
                    "trecho entre você e o servidor da VPN; depois disso, a conexão segue as mesmas regras " +
                    "de sempre. Também não protege contra você mesmo fornecer sua senha a um site de " +
                    "phishing, nem contra malware já instalado no dispositivo."
            ),
            AttackSection(
                "DNS seguro (DoH/DoT)",
                "Por padrão, consultas DNS (que traduzem nomes de site para endereços IP) costumam viajar " +
                    "sem criptografia, revelando quais sites você está acessando para qualquer um na mesma " +
                    "rede local. DNS sobre HTTPS (DoH) ou DNS sobre TLS (DoT) criptografam essas consultas, " +
                    "fechando essa fonte específica de vazamento de metadados - a maioria dos navegadores e " +
                    "sistemas operacionais modernos já oferece isso nas configurações."
            )
        ),
        defenseTips = listOf(
            "Use uma VPN de um provedor confiável e com política de privacidade clara em redes públicas.",
            "Ative DNS sobre HTTPS/TLS nas configurações do navegador ou do sistema, se disponível.",
            "Lembre-se: VPN + HTTPS é a combinação, não um substituto do outro.",
            "Desconfie de VPNs 'grátis' sem modelo de negócio claro - seus dados podem ser o produto."
        )
    )

    val all = listOf(
        deauth, macSpoofing, wps, bruteforce, handshake,
        evilTwin, krack, captivePortalPhishing, vpnAndSecureDns
    )
}
