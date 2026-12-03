<p align="center">
  <img src="docs/images/banner.png" alt="Teleponto — teleprompter por voz para Android" width="100%">
</p>

<h1 align="center">Teleponto — teleprompter por voz para Android</h1>

<p align="center">
  <a href="LICENSE"><img alt="Licença: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue?style=flat-square"></a>
  <img alt="Android 10+" src="https://img.shields.io/badge/Android-10%2B-3DDC84?style=flat-square&logo=android&logoColor=white">
  <a href="PRIVACY.md"><img alt="Sem permissão de internet" src="https://img.shields.io/badge/network-none-9F7AEA?style=flat-square"></a>
</p>

<p align="center"><b>Português (Brasil)</b> · <a href="README.en.md">English</a></p>

---

**Teleponto** é um aplicativo de **teleprompter gratuito e de código aberto para Android que acompanha a sua voz**, criado como um *fork* do [Suflyor (`olerast67/voice-teleprompter-android`)](https://github.com/olerast67/voice-teleprompter-android) e **otimizado para uso em teleprompters tradicionais de vidro (*beam-splitter*)**. Ele coloca o modo em tela inteira como função principal e também funciona em janela flutuante sobre o Instagram, TikTok ou o app de câmera, rolando o roteiro automaticamente conforme você fala — 100% offline e sem permissão de acesso à internet.

### Principais diferenças em relação ao projeto original
- **Tela inteira como função primária:** o botão principal do roteiro é **Iniciar em tela inteira** (com modo espelho para vidro de teleprompter, texto de até 80 sp e opção de ocultar os controles), deixando **Iniciar no modo janela** como opção secundária.
- **Comandos por voz sem usar as mãos:** controle a leitura à distância falando frases configuráveis (*Pausar / continuar*, *Linha anterior*, *Próxima linha*, *Voltar ao início*) — ideal quando o celular está montado dentro do teleprompter de vidro —, além de gerenciamento individual de botões físicos (chips removíveis e padrão limpo para evitar conflitos).
- **Experiência otimizada em modo paisagem:** layout em duas colunas na tela do roteiro quando o aparelho está na horizontal, rolagem nos menus inferiores e barra de controles compacta na tela inteira para aproveitar melhor a largura do vidro.
- **Padrões pensados para leitura fluida:** *Uma frase por linha* desativado por padrão (texto corrido) e antecipação padrão de 3 palavras para uma rolagem natural durante a gravação.
- **Idiomas integrados:** interface e modelos de voz embutidos em **Português (Brasil)** e **Inglês**, com ordenação de idiomas priorizando os já instalados e ordem alfabética latina.

Foi feito para criadores que gravam com um teleprompter de vidro convencional na horizontal — sem abrir mão de poder segurar o celular, ler olhando para a lente ou usar a janela flutuante. Se você errar e recomeçar uma frase, o texto volta junto com você; se pular um parágrafo, ele se ajusta ao novo ponto.

> [!NOTE]
> **Idiomas integrados: Português (Brasil) e Inglês.** A interface do aplicativo e os modelos de reconhecimento de voz embutidos vêm prontos em **português brasileiro** e **inglês** (sem necessidade de downloads extras). Outros 12 idiomas continuam disponíveis como pacotes de voz opcionais.

## Capturas de tela

<p align="center">
  <img src="docs/images/screens-pt-BR.png" alt="Roteiros, roteiro, editor e configurações de voz do Teleponto em Português" width="100%">
</p>

| Roteiros | Roteiro | Editor | Seguir a voz |
|:---:|:---:|:---:|:---:|
| Todos os seus roteiros importados de quase qualquer formato | Pré-visualização, tempo de leitura e **Iniciar em tela inteira** como ação principal | Texto simples com `**negrito**`, `# título` e `[nota]` | Português e Inglês integrados, antecipação padrão de 3 palavras e pacotes opcionais |

## Recursos

**Acompanha a sua voz**
- Reconhecimento de voz em tempo real no próprio aparelho ([sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx)) com modelos já inclusos para **Português** (Kroko) e **Inglês** (LibriSpeech). Sem nuvem, sem conta e sem latência de rede.
- Pesquisa no roteiro inteiro, não apenas nas próximas palavras. Palavras raras têm peso maior que palavras comuns, evitando saltos acidentais.
- Ao recomeçar uma linha, o texto volta após cerca de duas palavras; ao pular um trecho, encontra a nova posição após três ou quatro.
- Pausas e comentários fora do roteiro mantêm o texto parado onde está.
- Linhas já lidas ficam esmaecidas. `[Indicações entre colchetes]` permanecem visíveis sem serem cobradas na leitura.

**Tela inteira ou janela flutuante sobre qualquer câmera**
- **Iniciar em tela inteira:** modo principal dentro do app, com texto de até 80 sp, controles remotos e modo espelho para vidro de teleprompter.
- **Iniciar no modo janela:** janela flutuante que continua ouvindo enquanto o Instagram, TikTok ou a câmera nativa gravam vídeo, posicionada logo abaixo da câmera frontal.
- **Modo bloqueio:** os toques atravessam a janela flutuante para os botões do app de câmera.
- **Paisagem e Bloco de Configurações Rápidas:** ajuste de largura e orientação em paisagem, além de atalho na barra de notificações.
- **Ajustes rápidos (`Aa`) na janela:** tamanho da fonte, número de linhas, opacidade do fundo e velocidade.

**Controles remotos e rolagem**
- Teclas de volume, disparadores Bluetooth, anéis, passadores de slide e teclados (cada tecla pode ser configurada em Configurações).
- Rolagem temporizada por velocidade (ppm) com contagem regressiva 3-2-1, ou rolagem ativada por som para qualquer idioma.

**Seus roteiros são seus**
- Compartilhe um roteiro, duplique para testar outra versão ou faça backup da biblioteca inteira em um arquivo `.zip` com arquivos Markdown.
- Importação de **TXT**, **Markdown** (incluindo notas do Obsidian), **DOCX**, **ODT**, **RTF**, **HTML** e **PDF** (Android 15 ou Android 12–14 com Google Play system updates recentes).

## Como funciona

```mermaid
flowchart LR
    Mic["Microfone"] --> ASR["sherpa-onnx<br/>reconhecimento local<br/>(no aparelho)"]
    ASR -->|"últimas palavras ouvidas"| Tracker["Rastreador de roteiro<br/>alinhamento local no texto"]
    Tracker -->|"posição"| View["Teleprompter<br/>(tela inteira ou janela)"]
    Script["Seu roteiro"] --> Tracker
```

## Privacidade

**Tudo permanece no seu celular.** O aplicativo não declara a permissão `INTERNET`, portanto o Android impede qualquer conexão de rede.

- O áudio do microfone é usado apenas durante uma sessão ativa e nunca é gravado, armazenado ou enviado.
- O serviço de acessibilidade fica ativo apenas durante a sessão, **não lê o conteúdo da tela**, e serve exclusivamente para manter o microfone ativo enquanto outros apps gravam, exibir a janela flutuante e capturar teclas de controle remoto.
- Sem anúncios, sem contas e sem rastreadores. Consulte [PRIVACY.md](PRIVACY.md).

## Compilar a partir do código-fonte

Você precisa do **JDK 17** e do **Android SDK (plataforma 36)**.

```bash
git clone https://github.com/rodolfostanic/voice-teleprompter-android.git
cd voice-teleprompter-android
./gradlew assembleDebug testDebugUnitTest
```

- **Download automático na primeira compilação:** a task `fetchSpeechAssets` baixa automaticamente a biblioteca `sherpa-onnx` (1.13.8) e os modelos de **inglês** e **português** com verificação de SHA-256.
- **Builds de release** (`./gradlew assembleRelease`) são assinados apenas quando uma chave é configurada via `keystore.properties` ou variáveis de ambiente. Consulte [RELEASING.md](RELEASING.md).
- **Instalação via ADB:** `adb install -r app/build/outputs/apk/debug/app-debug.apk` (pacote debug: `com.rodolfostanic.teleponto.debug`, pacote release: `com.rodolfostanic.teleponto`).

## Estrutura do projeto

| Caminho | Conteúdo |
|---|---|
| `app/src/main/java/com/rodolfostanic/teleponto/ui` | Telas em Jetpack Compose: biblioteca, roteiro, tela inteira, editor, configurações e registro |
| `.../overlay` | Janela flutuante, serviço de acessibilidade, visualização do prompter e tile de Configurações Rápidas |
| `.../track/ScriptTracker.kt` | Alinhamento de palavras faladas contra o roteiro |
| `.../speech` | Captura de áudio e reconhecedor `sherpa-onnx` |
| `.../session` | Motor de sessão e serviço em primeiro plano |
| `.../doc` | Importadores: TXT, Markdown, DOCX, ODT, RTF, HTML, PDF |
| `.../script` | Normalização de texto e layout de frases |
| `app/src/test` | Testes unitários do rastreador e dos importadores |

## Créditos

- [sherpa-onnx](https://github.com/k2-fsa/sherpa-onnx) pela equipe k2-fsa: reconhecimento de fala em streaming (Apache-2.0).
- [icefall](https://github.com/k2-fsa/icefall) streaming Zipformer treinado no LibriSpeech: modelo de inglês (Apache-2.0).
- [Kroko ASR](https://huggingface.co/Banafo/Kroko-ASR) community model por Banafo: modelo de português (CC BY-SA).
- [ONNX Runtime](https://github.com/microsoft/onnxruntime) (MIT) e Jetpack Compose (Apache-2.0).
- A lista completa está em [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## Licença

[GNU General Public License v3.0](LICENSE). Você pode usar, estudar, compartilhar e modificar o Teleponto, mantendo versões modificadas distribuídas sob a mesma licença.
