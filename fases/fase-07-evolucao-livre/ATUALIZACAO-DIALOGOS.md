# Código-fonte — Fase 7: diálogos do professor

Projeto Gradle do cliente e servidor, com os recursos gráficos e sonoros. Base: código-fonte da atualização dos passageiros. As correções posteriores foram recuperadas dos arquivos Java usados na atualização do executável e integradas à fonte. As alterações anteriormente feitas no bytecode foram reconstruídas em Java, incluindo a orientação e perseguição dos inimigos, a quantidade de inimigos, e os pontos de integração dos diálogos e da temporização.

## Executar no Windows

Requer JDK 17. Em um terminal na pasta `cliente`, execute `gradlew.bat :lwjgl3:run`. Na pasta `servidor`, execute `gradlew.bat run` para o servidor, se desejar usar os recursos online. O Gradle Wrapper baixa as dependências quando necessário.

## Arquivos principais
- `cliente/core/src/main/java/missaomarte/gdx/DialogoFase.java`: zoom, falas progressivas, escolha e avanço.
- `cliente/core/src/main/java/missaomarte/gdx/GameScreen.java`: integração da transição com o jogo.
- `cliente/core/src/main/resources/dialogo/professor.png`: retrato utilizado no diálogo.
- `cliente/core/src/main/java/missaomarte/domain/InimigoEvoluido.java`: atraso de 0,4 segundos antes de perseguir.

## Validação
A compilação Java de todo o código principal do cliente e launcher foi verificada com `javac --release 17` e as bibliotecas do executável, sem usar as classes compiladas do próprio jogo. A equivalência binária com o executável não foi verificada; não foi realizado teste completo do Gradle, do servidor ou de uma partida Windows nesta reconstrução.
