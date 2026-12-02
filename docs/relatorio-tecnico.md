# Relatório Técnico — Missão Marte Unifor

02/12/2026 · Lucas e João Pedro Palhano Militão

## 1. Visão geral

O Missão Marte Unifor saiu de um jogo de console em Java e chegou a um jogo gráfico em libGDX para desktop e Android, com servidor de ranking em Spring Boot. A evolução foi incremental: em 8 fases e 5 sprints (03/11 a 03/12/2026), cada fase partiu da anterior em vez de reescrever o jogo, e todas ficaram preservadas na pasta `fases/` do repositório.

No jogo, o piloto resgata 10 passageiros em Marte e os entrega na base, desviando de asteroides e inimigos. Cada movimento custa 1 ponto, cada colisão tira 1 vida e 5 pontos, e a partida termina com a entrega de todos ou com a perda das 3 vidas.

| Fase | Entrega principal | Sprint |
| --- | --- | --- |
| 0 · Console original | Jogo em texto, todo em um `Main.java` de 570 linhas | 1 |
| 1 · Refatoração | Camadas `domain`, `application`, `console` e `infrastructure` | 1 |
| 2 · Gradle | Build com Gradle Wrapper e testes com JUnit 5 | 1 |
| 3 · libGDX | Primeira versão gráfica, com o domínio reaproveitado sem mudanças | 2 |
| 4 · Interface gráfica | Sprites, sons, HUD, efeitos e patrulha inimiga em tempo real | 2 |
| 5 · Servidor e ranking | API REST com cadastro, login por token, histórico e ranking global | 3 |
| 6 · Android | Módulo Android, controles por toque, PostgreSQL e Docker | 4 |
| 7 · Evolução livre | Fase Evoluída, com nave 3×3 e inimigos que perseguem a nave | 4 |

## 2. Arquitetura e principais decisões

A decisão central foi manter as regras do jogo num módulo `core` sem dependência de libGDX. Por isso o mesmo jogo roda no PC e no celular, e o servidor é uma aplicação separada que só conversa com o jogo pela API REST.

```mermaid
flowchart TB
    desktop["Desktop (lwjgl3)<br/>teclado"]
    android["Android<br/>toque vira as mesmas teclas"]

    subgraph core["core: o mesmo código nas duas plataformas"]
        gdx["gdx<br/>telas, HUD, som, entrada e cliente HTTP"]
        app["application + infrastructure<br/>Partida, CriadorMissao, RankingService, ranking.json"]
        domain["domain (sem libGDX)<br/>Nave, Missao, Inimigo, Passageiro"]
        gdx --> app --> domain
    end

    subgraph servidor["Servidor Spring Boot"]
        api["API REST<br/>5 rotas e DTOs"]
        seg["Segurança<br/>BCrypt e token JWT"]
        dados["Dados<br/>JPA + H2 ou PostgreSQL"]
    end

    desktop --> core
    android --> core
    gdx <-- "HTTP + JSON" --> api
```

Os dois launchers abrem o mesmo `core`; dentro dele, cada camada só depende da camada de baixo, e o servidor conversa apenas pela API.

**Camadas do cliente.** Dentro do `core`, cada pacote tem um papel:

- `domain`: regras e entidades (`Nave`, `Missao`, `Inimigo`, `Passageiro`), sem nenhuma classe de interface.
- `application`: fluxo da partida (`Partida`, `CriadorMissao`, `RankingService`) e o contrato com o servidor (`ServidorDoJogo`).
- `infrastructure`: o ranking local salvo em JSON.
- `gdx`: telas, desenho, HUD, áudio, entrada e o cliente HTTP.

As telas só convertem a entrada em `Comando` e desenham o estado. A regra fica na `Partida`:

```java
Comando c = TecladoParaComando.converter(tecla);   // tela: só traduz a tecla
ResultadoTurno resultado = partida.executar(c);    // aplicação: aplica a regra
```

**Um launcher por plataforma.** O desktop e o Android só montam as dependências e abrem o mesmo `MissaoMarteGame`. A única diferença real entre eles é onde fica o ranking local:

```java
// AndroidLauncher
initialize(new MissaoMarteGame(new CriadorMissao(random),
    new RankingService(new ArquivoRankingRepository(new File(getFilesDir(), "ranking.json").toPath())),
    random, false, new ServidorHttp(BuildConfig.SERVIDOR_PADRAO)), cfg);
```

No celular, a classe `ControleDeToque` transforma cada toque nas mesmas teclas que o desktop usa (`keyDown`/`keyUp`). Assim, nenhuma regra mudou para o Android.

**Rede sem travar o jogo.** As requisições rodam fora da thread de desenho, e a resposta volta para ela com `postRunnable`. Se o servidor estiver fora do ar, o jogador vê uma mensagem e o modo convidado continua disponível.

```java
private void concluir(Resposta<T> resposta) {
    Gdx.app.postRunnable(() -> retorno.accept(resposta));
}
```

**Servidor Spring Boot.** O servidor é independente do código do cliente, organizado por assunto (`usuario`, `auth`, `partida`, `ranking`, `seguranca`, `erro`):

- As senhas são guardadas como hash BCrypt. O login responde com a mesma mensagem para usuário inexistente e para senha errada.
- As rotas protegidas exigem token JWT, validado pelo Spring Security a cada requisição.
- A API responde com DTOs (records como `Partida.Registro` e `PosicaoRanking`), nunca com as entidades JPA.
- Os erros seguem um formato padrão (`application/problem+json`), e as entradas são validadas com Bean Validation.
- O mesmo resultado enviado duas vezes, por exemplo depois de uma queda de rede, não vira duas partidas: o cliente manda um `idEnvio` único.

| Rota | Token | Função |
| --- | --- | --- |
| `POST /api/usuarios` | Não | Cadastro |
| `POST /api/auth/login` | Não | Login, devolve o token |
| `POST /api/partidas` | Sim | Registra o resultado de uma partida |
| `GET /api/partidas/minhas` | Sim | Histórico do jogador |
| `GET /api/ranking` | Sim | Top 10, com a melhor vitória de cada piloto |

O banco padrão é o H2 local. Na Fase 6, o servidor também aceita PostgreSQL por variáveis de ambiente e ganhou um Dockerfile para publicação.

## 3. Padrões e princípios aplicados

O princípio que mais rendeu foi a inversão de dependência: como as regras não conhecem a interface nem a persistência, trocamos console por libGDX, desktop por Android e arquivo por servidor sem mexer no domínio.

| Princípio ou padrão | Onde aparece | Por que foi útil |
| --- | --- | --- |
| SRP (responsabilidade única) | `HudRenderer`, `MundoRenderer`, `GerenciadorDeSom` e `RankingService`, cada um com uma tarefa | O `Main.java` de 570 linhas da Fase 0 virou classes pequenas, que dá para testar uma a uma |
| OCP e Polimorfismo | `Passageiro` define a pontuação de cada tipo; `InimigoEvoluido` sobrescreve o movimento de `Inimigo` | A melhoria da Fase 7 entrou sem alterar `Missao` nem `Partida` |
| DIP e Indirection | `RankingService` depende da interface `RankingRepository`; o jogo depende de `ServidorDoJogo`, não da implementação HTTP | O ranking local e o servidor encaixam no mesmo jogo, e os testes usam implementações falsas |
| Information Expert | `Nave` controla vidas e passageiros a bordo; `Missao` controla embarque, entrega e colisões | Cada regra fica em quem tem os dados para aplicá-la |
| Creator | `CriadorMissao` monta nave, passageiros, asteroides e inimigos | A criação do mapa fica num lugar só, inclusive o da Fase Evoluída |
| Controller | `Partida` recebe cada comando e coordena o turno | As telas não tomam nenhuma decisão de regra |
| Adapter | `TecladoParaComando` e `ControleDeToque` convertem teclado e toque em `Comando` | O Android reaproveitou o jogo inteiro com uma classe de entrada nova |
| DTO | Records como `Credenciais`, `ResultadoRecebido` e `PosicaoRanking` na API | O contrato da API não expõe a senha nem a estrutura do banco |

A análise completa, com os limites de cada princípio, está em `fases/fase-07-evolucao-livre/AUDITORIA-SOLID-GRASP.md`.

## 4. Evolução livre: a Fase Evoluída

A melhoria da equipe é uma segunda fase, liberada para quem vence a missão no Difícil. Ao entregar o último passageiro, o jogo pergunta se o piloto quer continuar.

| Elemento | Fase normal | Fase Evoluída |
| --- | --- | --- |
| Nave | A-1, ocupa 1×2 células | A-2, ocupa 3×3 células (as asas também embarcam e colidem) |
| Mapa | 19×19 células | 27×27 células |
| Passageiros | 10 | 16 |
| Perigos | 8 asteroides e 8 inimigos (Difícil) | 10 inimigos comuns e 3 evoluídos, sem asteroides |
| Pontos e vidas | Começa com 45 pontos e 3 vidas | Mantém os pontos da fase anterior; as vidas voltam a 3 |

**Inimigo evoluído.** Ele patrulha ao acaso como um inimigo comum. Quando a nave chega a 2 células dele, entra em alerta por 0,4 segundo, o que dá ao jogador um instante para fugir, e depois passa a perseguir a nave. Ele também se move duas vezes mais rápido que um inimigo comum.

```mermaid
flowchart LR
    patrulha["Patrulha<br/>anda ao acaso pelo mapa"]
    alerta["Alerta<br/>fica parado por 0,4 s"]
    perseguicao["Perseguição<br/>segue a nave até o fim"]
    patrulha -- "nave a 2 células" --> alerta
    alerta -- "0,4 s depois" --> perseguicao
```

No código, o comportamento é só uma especialização de `Inimigo`:

```java
public final class InimigoEvoluido extends Inimigo {
    @Override public void executarPatrulha(Random random, int limite, Posicao base, Nave nave) {
        atualizarEstadoPerseguicao(nave);
        if (estado == Estado.PATRULHA) super.mover(random, limite, base);
    }
}
```

`Missao` chama `executarPatrulha` em cada inimigo sem saber qual é o tipo dele. Por isso a fase nova entrou sem mudar as classes que coordenam a partida.

**Outras melhorias da Fase 7:** embarque automático quando um passageiro encosta em qualquer célula da nave, propulsão animada em 15 quadros, explosão que destrói o perigo na colisão (sem dano repetido no mesmo lugar) e diálogos de transição entre as fases. Cada uma tem testes próprios, e o modo clássico continua funcionando como antes.

## 5. Testes realizados e resultados

Todos os testes automatizados passam: 66 de 66 no cliente das Fases 6 e 7 e os 5 cenários de API do servidor. Os testes do cliente rodam sem abrir janela nem depender de OpenGL, o que mostra que as regras não dependem da interface.

| Fase | Testes automatizados | Resultado |
| --- | --- | --- |
| 1 · Refatoração | Testes de regressão das regras, sem dependências externas | Aprovados |
| 2 · Gradle | Regressão migrada para JUnit 5 | Aprovados |
| 3 · libGDX | 12 testes em 5 classes | 12 de 12 |
| 4 · Interface gráfica | 26 testes em 8 classes | 26 de 26 |
| 5 · Servidor e ranking | 36 testes no cliente + 5 cenários de API no servidor | Todos aprovados |
| 6 e 7 · Android e evolução | 66 testes em 19 classes no cliente + 5 cenários de API no servidor | Todos aprovados |

**O que os testes do cliente cobrem:**

- **Regras:** movimento, embarque automático, entrega na base, colisão que destrói o perigo, zona protegida da base, Fase Evoluída e perseguição do inimigo evoluído.
- **Ranking local:** Top 5, só vitórias com pontuação positiva.
- **Partes visuais testáveis sem janela:** geometria do mapa, quadros da propulsão, sequência de diálogos, tradução do teclado e presença dos arquivos de imagem e som.
- **Integração com o servidor:** leitura e escrita do JSON da API e a tela de resultados online.

**O que os testes do servidor cobrem** (Spring Boot Test com MockMvc e H2 em memória):

- Cadastro valida os campos e guarda a senha como hash com sal.
- Login devolve a mesma mensagem para usuário inexistente e senha errada.
- Ranking recusa requisição sem token, com token inválido ou com token expirado.
- Histórico é isolado por jogador e paginado, e o reenvio do mesmo resultado não duplica a partida.
- Ranking ordena pela melhor vitória, depois pelo menor tempo, e limita a 10 pilotos.

**Testes manuais:** as cinco rotas foram chamadas pelo Swagger, com respostas 200 e 201; o jogo foi jogado no desktop nas três dificuldades, com capturas de tela em `fases/fase-04-interface-grafica/docs/imagens`; e o APK de debug foi instalado e executado no celular. O roteiro manual está em `fases/fase-04-interface-grafica/docs/guia-de-testes-para-equipe.md`.

Para rodar os testes, use `.\gradlew.bat test` na pasta do cliente ou do servidor de cada fase.

## 6. Dificuldades, limitações e melhorias futuras

A maior limitação é de projeto: como a partida roda no cliente, o servidor valida o formato e os limites dos dados, mas não consegue provar que uma pontuação foi obtida numa partida real.

**Dificuldades**

- **Rede local no Android:** o APK aponta por padrão para `localhost`, que no celular é o próprio celular. Foi preciso compilar com `-PservidorPadrao=http://IP-DO-PC:8080`, liberar a porta 8080 no firewall e deixar o servidor escutando em todas as interfaces.
- **Ambiente do Android:** instalar o Android SDK 35, ajustar o `local.properties` e manter o build do desktop funcionando com o módulo novo.
- **Gradle Wrapper:** o binário `gradle-wrapper.jar` não estava em todas as pastas, e criamos um script (`preparar-wrapper.ps1`) para recuperá-lo.
- **Histórico de fases:** cada fase é uma cópia da anterior, então uma correção numa fase precisa ser repetida nas outras que a usam.
- **Contas no laboratório:** alguns commits saíram com outra conta do Git logada no computador do laboratório. O arquivo `.mailmap` atribui esses commits ao autor correto.

**Limitações conhecidas**

| Limitação | Efeito |
| --- | --- |
| O servidor não verifica a pontuação | Um cliente modificado pode enviar uma pontuação falsa ao ranking |
| Publicação em nuvem não realizada | O servidor tem Dockerfile, suporte a PostgreSQL e um guia no `DEPLOY.md`, mas a demonstração usa o servidor local |
| Endereço do servidor fixo no APK | No Android, ele é definido na compilação; não há tela para trocá-lo com o app aberto |
| Sem verificação de saúde | O servidor não tem uma rota de health check para o serviço de nuvem monitorar |
| Ranking único | O ranking global junta as três dificuldades numa lista só |
| Resultado da campanha | Quem vence o Difícil e perde na Fase Evoluída fica registrado como derrota, e a vitória da primeira fase não entra no ranking |

**Melhorias futuras**

1. Mandar ao servidor a sequência de comandos da partida, para ele refazer a partida e conferir a pontuação.
2. Publicar o servidor no Render com PostgreSQL e adicionar a rota `/actuator/health`.
3. Criar uma tela de configurações no app para trocar o endereço do servidor.
4. Registrar a vitória da primeira fase no momento em que o piloto escolhe continuar.
5. Separar o ranking por dificuldade.
6. Rodar os testes automaticamente a cada push, com GitHub Actions.

## 7. Participação dos integrantes

O trabalho foi dividido por fases: o Lucas conduziu as Fases 0 a 5, e o João Pedro as Fases 6 e 7, a documentação final e a apresentação.

| Integrante | GitHub | Contribuições |
| --- | --- | --- |
| Lucas | Lucasfsilvalucas | Fases 0 a 5: estudo do jogo original, refatoração em camadas, migração para Gradle, versão libGDX, interface gráfica, servidor Spring Boot, integração cliente-servidor e executáveis da Fase 5 |
| João Pedro Palhano Militão (Red) | yyRed / yyRed-dev | Fases 6 e 7: módulo Android, controles por toque, suporte a PostgreSQL e Docker, Fase Evoluída e inimigo evoluído; README principal, organização do repositório e apresentação final |

No histórico do Git, os commits do João Pedro aparecem com três nomes (yyRed, yyRed-dev e Mikidiasc, uma conta que estava logada no computador do laboratório). O `.mailmap` do repositório junta esses commits no nome correto.