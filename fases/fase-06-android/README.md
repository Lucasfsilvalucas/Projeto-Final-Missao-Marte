# Missão Marte — Fase 06 (Android e servidor)

Consolidação do código-fonte e das correções de 01/12/2026. A pasta `cliente` contém o jogo desktop/Android compartilhado; `servidor` contém o backend Spring Boot. Envie a pasta `fase-06-android` ao repositório único do projeto, preservando as outras fases.

## Correções consolidadas

- Controles por toque, menus e formulário de conta com entrada nativa de texto; botão Trocar modo para alternar entre cadastro e login.
- Legendas de teclado ocultadas no modo toque; desktop normal preservado.
- Botões direcionais centralizados na parte inferior da tela, setas desenhadas, remoção do botão Embarcar da tela da partida, transparência de 65% nos botões da tela de jogo.
- Servidor configurado para escutar em todas as interfaces; porta configurável, H2 local e suporte ao PostgreSQL por variáveis de ambiente.
- Dockerfile, .dockerignore e scripts de recuperação do Gradle Wrapper.

## Windows — Java 17

Em PowerShell, na pasta `servidor`:

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-wrapper.ps1
.\gradlew.bat bootRun
```

Swagger: http://localhost:8080/swagger-ui/index.html

Em outro PowerShell, na pasta `cliente`, com Android SDK configurado (Android Studio, SDK 35, JDK 17):

```powershell
powershell -ExecutionPolicy Bypass -File .\preparar-wrapper.ps1
.\gradlew.bat :android:assembleDebug
```

APK: `cliente/android/build/outputs/apk/debug/android-debug.apk` (confira o nome efetivo na pasta).

Para desktop: `.\gradlew.bat :lwjgl3:run`.

Para compilar o APK apontando para o servidor publicado, use `-PservidorPadrao=https://SEU-SERVICO.onrender.com` no comando `assembleDebug`. Substitua o exemplo pela URL real. O endereço padrão enquanto a publicação não estiver pronta continua localhost; no celular físico isso não aponta para o computador.

## Situação em 01/12/2026

O usuário confirmou a execução do APK com as correções mobile e os retornos 200/201 das cinco rotas via Swagger local; o servidor também compilou com `BUILD SUCCESSFUL` e gerou `missao-marte-servidor-0.5.0.jar`. O acesso pelo celular na rede local não funcionou. A publicação Render, PostgreSQL remoto e teste de ponta a ponta pelo Android estão pendentes. Este ZIP recompõe os arquivos disponíveis e não foi recompilado neste ambiente. Não inclui APK, banco de dados, credenciais nem JAR binário do Wrapper; os scripts de preparação recuperam o Wrapper oficial pela internet. O Dockerfile também obtém o Wrapper automaticamente. A documentação histórica em `docs/` pode descrever etapas anteriores, não constitui evidência de novos testes.
