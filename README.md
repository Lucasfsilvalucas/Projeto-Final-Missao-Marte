# 🚀 Missão Marte Unifor — Projeto Integrador
 
Evolução incremental do jogo **Missão Marte Unifor**: de uma aplicação Java executada no console até um jogo gráfico multiplataforma (desktop e Android), com servidor de ranking em Spring Boot e uma melhoria própria da equipe.
 
O trabalho foi feito em etapas. Em cada fase, a equipe estudou o código existente, preservou o comportamento que já funcionava e aplicou novos conceitos de arquitetura e tecnologia. Cada fase fica numa pasta própria, para que o histórico da evolução continue visível.
 
---
 
## 📑 Sumário
 
- [O jogo](#-o-jogo)
- [Fases do projeto](#️-fases-do-projeto)
- [Tecnologias](#️-tecnologias)
- [Requisitos de ambiente](#-requisitos-de-ambiente)
- [Como executar](#️-como-executar)
- [Controles](#-controles)
- [Arquitetura](#️-arquitetura)
- [API REST](#-api-rest)
- [Configurações](#️-configurações)
- [Testes](#-testes)
- [Organização do trabalho](#-organização-do-trabalho)
- [Limitações conhecidas](#️-limitações-conhecidas)
- [Integrantes](#-integrantes)
- [Download da versão final](#-download-da-versão-final)
---
 
## 🎮 O jogo
 
O jogador pilota uma nave em um mapa de Marte. O objetivo é **resgatar os 10 passageiros espalhados pelo mapa e entregá-los na base de pouso**, desviando de asteroides e inimigos.
 
| Elemento | Regra |
| --- | --- |
| Passageiros | Professor (+40), Astronauta (+20), Engenheiro (+15). A nave leva até 5 por vez. |
| Base de pouso | Fica no centro do mapa. Ao chegar nela, os passageiros a bordo são entregues. A área ao redor da base é protegida contra inimigos. |
| Movimento | Cada movimento custa 1 ponto. |
| Colisão | Cada colisão com asteroide ou inimigo tira 1 vida e 5 pontos, e destrói o obstáculo. |
| Vitória | Entregar todos os passageiros na base. |
| Derrota | Perder as 3 vidas ou zerar a pontuação. |
 
| Dificuldade | Pontos iniciais | Asteroides | Inimigos |
| --- | --- | --- | --- |
| Fácil | 30 | 2 | 2 |
| Médio | 20 | 4 | 4 |
| Difícil | 45 | 8 | 8 |
 
**Evolução livre (melhoria da equipe):**
- Animação de propulsão da nave.
- Embarque automático: o passageiro sobe a bordo ao tocar a nave.
- **Fase evoluída**, que fica disponível depois de vencer no Difícil:
  - nova nave A-2, que ocupa 3 × 3 células;
  - mapa ampliado com 16 passageiros;
  - **inimigos evoluídos** que patrulham, entram em alerta e perseguem a nave;
  - diálogos de transição entre as fases.
---
 
## 🗂️ Fases do projeto
 
| Fase | Pasta | Conteúdo |
| --- | --- | --- |
| 0 — Projeto inicial | [`fase-00-oopuro`](fase-00-oopuro/) | Versão original orientada a objetos, executada no console. |
| 1 — Refatoração | [`fase-01-refatoracao`](fase-01-refatoracao/) | Separação em camadas (`domain`, `application`, `console`, `infrastructure`) preservando as regras do jogo. |
| 2 — Gradle | [`fase-02-gradle`](fase-02-gradle/) | Build e execução com Gradle Wrapper e testes com JUnit 5. |
| 3 — libGDX | [`fase-03-libgdx-com-evidencias-github`](fase-03-libgdx-com-evidencias-github/) | Primeira versão gráfica desktop, com o domínio reaproveitado sem alterações. |
| 4 — Interface gráfica | [`missao-marte-fase-04-jogo-base`](missao-marte-fase-04-jogo-base/) e [`fase-04-interface-grafica-com-guia-de-testes`](fase-04-interface-grafica-com-guia-de-testes/) | Sprites, animações, sons, HUD, efeitos visuais e patrulha inimiga em tempo real. A segunda pasta inclui o guia de testes para a equipe. |
| 5 — Servidor e ranking | [`missao-marte-fase-05-codigo-fonte`](missao-marte-fase-05-codigo-fonte/) e [`missao-marte-fase-05-executaveis (1)`](missao-marte-fase-05-executaveis%20%281%29/) | API REST com Spring Boot (contas, login com token, histórico e ranking global) integrada ao cliente. A segunda pasta tem os executáveis prontos para Windows. |
| 6 — Android | [`fase-06-android`](fase-06-android/) | Módulo Android reaproveitando o código compartilhado e controles por toque. Inclui também o servidor preparado para publicação (PostgreSQL e Docker). |
| 7 — Evolução livre | [`missao-marte-fase-07-evolucao-livre`](missao-marte-fase-07-evolucao-livre/) | Melhoria da equipe: propulsão, embarque automático, fase evoluída e inimigos que perseguem a nave. |
 
Cada pasta tem seu próprio `README.md` e, a partir da Fase 3, uma pasta `docs/` com tutorial e registros técnicos da etapa.
 
---
 
## 🛠️ Tecnologias
 
| Parte | Tecnologias |
| --- | --- |
| Linguagem | Java 17 |
| Build | Gradle Wrapper (8.14.3 na Fase 2, 8.7 no cliente libGDX e 9.8.2 no servidor) |
| Cliente | libGDX 1.12.1 com backend LWJGL3 (desktop) |
| Servidor | Spring Boot 4.1.2, Spring Web MVC, Spring Data JPA, Spring Security (JWT), Bean Validation, springdoc-openapi (Swagger) |
| Banco de dados | H2 (local) e PostgreSQL (opcional, por variáveis de ambiente) |
| Mobile | Android: Android Gradle Plugin 8.6.1, `compileSdk` 35, `minSdk` 26 |
| Testes | JUnit 5 e Spring Boot Test (MockMvc) |
| Publicação | Docker (`fase-06-android/servidor/Dockerfile`) |
 
---
 
## 💻 Requisitos de ambiente
 
- **JDK 17** configurado no `JAVA_HOME` e no `PATH`.
- Placa de vídeo com suporte a **OpenGL 2.0** ou superior, para o cliente gráfico.
- **Internet no primeiro build**, para o Gradle baixar as dependências.
- Para gerar o APK: **Android Studio** com **Android SDK 35** (ou a variável `ANDROID_HOME` apontando para o SDK).
Não é preciso instalar o Gradle: cada fase usa o próprio Gradle Wrapper (`gradlew` / `gradlew.bat`).
 
---
 
## ▶️ Como executar
 
Os comandos abaixo são para o **PowerShell no Windows**. No Linux ou macOS, troque `.\gradlew.bat` por `./gradlew`. As instruções detalhadas de cada etapa estão no README da pasta correspondente.
 
### Fases 0 a 2 — console
 
```powershell
# Fase 0
cd fase-00-oopuro
javac -encoding UTF-8 -d out src\*.java
java -cp out Main
 
# Fase 1
cd fase-01-refatoracao
.\build.ps1 -Run
 
# Fase 2
cd fase-02-gradle
.\gradlew.bat run
```
 
### Fases 3 e 4 — jogo desktop
 
```powershell
cd fase-03-libgdx-com-evidencias-github\fase-03-libgdx   # ou a pasta da Fase 4
.\gradlew.bat :lwjgl3:run --console=plain
```
 
### Fases 5 a 7 — servidor e cliente

**Na versão final da Fase 6, o cliente desktop e o APK já utilizam o servidor online.** Os passos abaixo são para execução local; nesse caso, configure o cliente desktop com `-Dmissaomarte.servidor=http://localhost:8080`.
 
Abra **dois terminais** na pasta da fase desejada.
 
**Terminal 1 — servidor**
 
```powershell
cd servidor
.\gradlew.bat bootRun --console=plain
```
 
**Terminal 2 — cliente desktop**
 
```powershell
cd cliente
.\gradlew.bat :lwjgl3:run --console=plain
```
 
Com o servidor rodando, a documentação interativa da API fica em `http://localhost:8080/swagger-ui.html`. O jogo também funciona **sem servidor, no modo convidado**, usando o ranking local.
 
A Fase 5 também tem uma versão pronta para Windows: na pasta `missao-marte-fase-05-executaveis (1)`, execute `iniciar-servidor.bat` e depois `iniciar-cliente.bat`.
 
### Fase 6 — Android
 
Na Fase 6, caso o Gradle Wrapper ainda não esteja disponível, rode o script de preparação na pasta correspondente:
 
```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-wrapper.ps1
```
 
Depois, gere o APK de debug na pasta `fase-06-android\cliente`:
 
```powershell
.\gradlew.bat :android:assembleDebug
```
 
O APK fica em `cliente/android/build/outputs/apk/debug/`. O endereço do Render já está configurado por padrão. Use `-PservidorPadrao` apenas se desejar substituir esse endereço, por exemplo para testar um servidor local.
 
Para testar os controles por toque no desktop:
 
```powershell
.\gradlew.bat :lwjgl3:run "-Dmissaomarte.toque=true"
```
 
A publicação do servidor na nuvem (Render, com PostgreSQL) está descrita em [`fase-06-android/servidor/DEPLOY.md`](fase-06-android/servidor/DEPLOY.md).
 
---
 
## 🕹️ Controles
 
### Teclado (desktop)
 
| Tela | Teclas |
| --- | --- |
| Menu (convidado) | `1` jogar · `2` ranking local · `3` limpar ranking local · `4` entrar ou criar conta · `5` sair |
| Menu (com conta) | `1` jogar · `2` ranking global · `3` meu histórico · `4` sair da conta · `5` sair |
| Conta | `Tab` ou setas trocam o campo · `Alt` alterna entre login e cadastro · `Enter` confirma · `Esc` volta |
| Nova missão | Setas escolhem a dificuldade · `Enter` inicia |
| Partida | `W` `A` `S` `D` ou setas movem a nave · `M` liga/desliga o som · `Q` ou `Esc` abortam a missão |
| Fim de partida | `Enter` volta ao menu · `R` reenvia o resultado ao servidor, se o envio não tiver sido concluído |
 
Até a Fase 5, o embarque de passageiros é feito com `E`. Nas Fases 6 e 7, o embarque é automático, por contato.
 
### Toque (Android)
 
- Os menus viram botões na tela.
- Na partida, um direcional fica na parte inferior da tela, com os botões **Som** e **Abortar** ao lado.
- Na tela de conta, tocar num campo abre o teclado do celular, e o botão **Trocar modo** alterna entre login e cadastro.
- O botão **Voltar** do Android funciona como `Esc`.
---
 
## 🏗️ Arquitetura
 
O cliente e o servidor são **aplicações independentes**: o servidor não depende do código do cliente, e os dois se comunicam só pela API REST.
 
### Cliente (libGDX)
 
```
cliente/
├── core/                  código compartilhado entre desktop e Android
│   ├── domain/            regras do jogo: Nave, Missao, Inimigo, Passageiro... (sem libGDX)
│   ├── application/       fluxo da partida: Partida, CriadorMissao, RankingService, Comando
│   ├── application/servidor/  contrato com o servidor (ServidorDoJogo, Sessao, Resposta)
│   ├── infrastructure/    persistência do ranking local em arquivo JSON
│   └── gdx/               telas, desenho, HUD, áudio, entrada e cliente HTTP
├── lwjgl3/                launcher desktop
└── android/               launcher Android (Fase 6)
```
 
- **As regras do jogo ficam no `domain` e na `application`.** As telas só traduzem a entrada do jogador em `Comando` e desenham o estado da partida. Por isso o domínio é testado sem abrir janela nem depender de OpenGL.
- **Os launchers só montam as dependências.** O desktop (`Lwjgl3Launcher`) e o Android (`AndroidLauncher`) criam o mesmo `MissaoMarteGame`, que é todo o jogo. O código do jogo é o mesmo nas duas plataformas.
- **O cliente não bloqueia o jogo enquanto fala com o servidor.** As requisições HTTP rodam fora da thread de renderização e as respostas voltam para ela com `Gdx.app.postRunnable`. Se o servidor estiver fora do ar, o jogador recebe uma mensagem e o modo convidado continua disponível.
### Servidor (Spring Boot)
 
```
servidor/src/main/java/missaomarte/servidor/
├── usuario/     cadastro e autenticação de jogadores
├── auth/        login e emissão do token JWT
├── partida/     registro de partidas e histórico
├── ranking/     ranking global
├── seguranca/   configuração do Spring Security, JWT e BCrypt
└── erro/        respostas de erro padronizadas (Problem Details)
```
 
- As senhas são guardadas como **hash BCrypt**. A senha nunca é armazenada nem devolvida pela API.
- As rotas protegidas exigem **token JWT** no cabeçalho `Authorization`. O token é validado pelo Spring Security a cada requisição.
- A API usa **DTOs (records)** nas entradas e respostas. As entidades JPA não são expostas diretamente.
- As entradas são validadas com **Bean Validation**, e os erros seguem um formato padronizado (`application/problem+json`).
### Princípios e padrões aplicados
 
| Princípio / padrão | Onde aparece |
| --- | --- |
| SRP (Responsabilidade Única) | `HudRenderer`, `MundoRenderer`, `GerenciadorDeSom` e `RankingService` têm responsabilidades separadas. |
| OCP e Polimorfismo | `Passageiro` define a pontuação de cada tipo. `InimigoEvoluido` especializa o comportamento de `Inimigo` sem alterar `Missao` nem `Partida`. |
| DIP e Indirection | `RankingService` depende da interface `RankingRepository`. O cliente depende de `ServidorDoJogo`, não da implementação HTTP. |
| Information Expert | `Nave` controla vidas e passageiros. `Missao` controla embarque, entrega e colisões. |
| Creator | `CriadorMissao` monta a nave, os passageiros, os asteroides e os inimigos de cada missão. |
| Controller | `Partida` recebe os comandos e coordena cada turno. |
| Adapter | `TecladoParaComando` e `ControleDeToque` convertem teclado e toque nos mesmos comandos do jogo. |
 
A análise completa está em [`AUDITORIA-SOLID-GRASP.md`](missao-marte-fase-07-evolucao-livre/AUDITORIA-SOLID-GRASP.md) e nos tutoriais de cada fase.
 
---
 
## 🌐 API REST
 
| Método e rota | Requer token | Resposta de sucesso |
| --- | --- | --- |
| `POST /api/usuarios` | Não | `201` com ID e nome do jogador |
| `POST /api/auth/login` | Não | `200` com token Bearer, nome e validade (2 horas) |
| `POST /api/partidas` | Sim | `201` com a partida registrada |
| `GET /api/partidas/minhas?pagina=0&tamanho=10` | Sim | `200` com o histórico do jogador, mais recente primeiro |
| `GET /api/ranking` | Sim | `200` com o Top 10 global (melhor vitória de cada jogador) |
 
Envie o token no cabeçalho `Authorization: Bearer <token>`. Exemplos prontos de requisições estão em `servidor/requests.http`, e a documentação interativa fica no Swagger UI (`/swagger-ui.html`).
 
Exemplo de corpo para registrar uma partida:
 
```json
{
  "dificuldade": "MEDIO",
  "resultado": "VITORIA",
  "pontuacao": 120,
  "duracaoSegundos": 95,
  "movimentos": 31
}
```
 
---
 
## ⚙️ Configurações
 
### Servidor (variáveis de ambiente)
 
| Variável | Uso | Padrão |
| --- | --- | --- |
| `MISSAOMARTE_JWT_SEGREDO` | Segredo para assinar os tokens (mínimo de 32 bytes). | Gerado a cada execução |
| `MISSAOMARTE_DADOS` | Pasta do banco H2 local. | `./dados` |
| `PORT` | Porta HTTP (Fase 6). | `8080` |
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | Conexão com outro banco, como PostgreSQL (Fase 6). | H2 local |
 
Nenhum segredo é versionado no repositório. Senhas e chaves de produção devem ser configuradas só como variáveis de ambiente.
 
### Cliente
 
| Opção | Efeito |
| --- | --- |
| `-Dmissaomarte.servidor=http://localhost:8080` | Endereço da API no desktop |
| `-Dmissaomarte.semente=4` | Gera sempre o mesmo mapa, para reproduzir cenários |
| `-Dmissaomarte.semaudio=true` | Desliga o áudio |
| `-Dmissaomarte.toque=true` | Simula os controles por toque no desktop (Fase 6) |
| `-PservidorPadrao=https://...` | Endereço do servidor embutido no APK Android (Fase 6) |
 
---
 
## 🧪 Testes
 
Os testes automatizados cobrem:
- **Domínio e aplicação:** movimento, embarque, entrega, colisões, zona protegida da base, fase evoluída, perseguição dos inimigos e ranking local.
- **Partes visuais testáveis sem janela:** geometria do mapa, animação de propulsão, sequência de diálogos e tradução do teclado.
- **Servidor:** cadastro com hash de senha, login, proteção por token, histórico isolado por jogador, envio repetido sem duplicação e regras do ranking.
```powershell
# Fase 1
.\build.ps1 -Test
 
# Fases 2 a 4 e clientes das Fases 5 a 7
.\gradlew.bat test
 
# Servidores das Fases 5 a 7 (na pasta servidor)
.\gradlew.bat test
```
 
O relatório do JUnit fica em `build/reports/tests/test/index.html`, dentro de cada projeto.
 
---
 
## 📋 Organização do trabalho
 
**Acompanhamento do projeto:** [GitHub Projects — Backlog, responsáveis e progresso das sprints](https://github.com/users/Lucasfsilvalucas/projects/2)

O projeto foi organizado com Scrum, em cinco sprints:
 
| Sprint | Período | Etapas |
| --- | --- | --- |
| 🚀 Sprint 1 | 03/11 a 08/11/2026 | Fases 0, 1 e 2 — compreensão do sistema, refatoração e Gradle |
| 🎮 Sprint 2 | 09/11 a 15/11/2026 | Fases 3 e 4 — libGDX e interface gráfica |
| 🌐 Sprint 3 | 16/11 a 22/11/2026 | Fase 5 — servidor e ranking global |
| 📱 Sprint 4 | 23/11 a 29/11/2026 | Fases 6 e 7 — Android e evolução livre |
| 🏁 Sprint 5 | 30/11 a 03/12/2026 | Estabilização, documentação e apresentação |
 
---
 
## ⚠️ Limitações conhecidas
 
- **O servidor não verifica se a pontuação é legítima.** A partida é simulada no cliente, e o servidor só valida o formato e os limites dos dados recebidos. Ele não executa a lógica do jogo para conferir a pontuação enviada.
- **Hospedagem gratuita no Render.** O servidor está publicado com PostgreSQL. A primeira conexão após inatividade pode demorar, e o banco gratuito está previsto para expirar em 31/12/2026.
- **No Android, o endereço do servidor é definido ao gerar o APK** (`-PservidorPadrao`). A versão final utiliza o Render por padrão. Ainda não há uma tela para alterá-lo com o aplicativo aberto.
- **O ranking global junta todas as dificuldades** numa lista só.
---
 
## 👥 Integrantes
 
| Nome | GitHub |
| --- | --- |
| Lucas | [Lucasfsilvalucas](https://github.com/Lucasfsilvalucas) |
| João Pedro Palhano Militão | [yyRed-dev](https://github.com/yyRed-dev) |
 
Projeto Integrador desenvolvido na Unifor — 2026.

---

## 📥 Download da versão final

As duas versões estão integradas ao mesmo servidor Spring Boot hospedado no Render, com autenticação, histórico de partidas e ranking global compartilhado via HTTPS. Não é necessário iniciar o servidor localmente para jogar online.

| 📱 Android | 💻 Desktop — Windows |
| :---: | :---: |
| **[⬇ Baixar APK Android](https://github.com/Lucasfsilvalucas/Projeto-Final-Missao-Marte/raw/refs/heads/main/downloads/Missao-Marte-Android.apk)** | **[⬇ Baixar versão desktop (ZIP)](https://github.com/Lucasfsilvalucas/Projeto-Final-Missao-Marte/raw/refs/heads/main/downloads/Missao-Marte-Desktop.zip)** |
| 2,40 MB · Android 8.0 ou superior | 13,4 MB · Java 17 |

### Como instalar e executar

| 📱 Android | 💻 Desktop — Windows |
| --- | --- |
| **1.** Baixe o arquivo `Missao-Marte-Android.apk` no celular. | **1.** Baixe `Missao-Marte-Desktop.zip`. |
| **2.** Abra o APK e, se solicitado, autorize a instalação de aplicativos dessa fonte. | **2.** Clique com o botão direito no ZIP e selecione **Extrair Tudo**. |
| **3.** Instale e abra o Missão Marte. | **3.** Abra a pasta extraída `lwjgl3` e entre em `bin`. |
| **4.** Entre ou crie uma conta para usar o ranking online. | **4.** Execute `lwjgl3.bat` com o Java 17 instalado. Entre ou crie uma conta. |

**Importante:** mantenha as pastas `bin` e `lib` juntas na versão desktop. A conexão com a internet é necessária para login, histórico e ranking global. A primeira conexão pode demorar devido à suspensão por inatividade do plano gratuito do Render.

- [Servidor online](https://projeto-final-missao-marte.onrender.com)
- [Documentação da API (Swagger)](https://projeto-final-missao-marte.onrender.com/swagger-ui/index.html)
