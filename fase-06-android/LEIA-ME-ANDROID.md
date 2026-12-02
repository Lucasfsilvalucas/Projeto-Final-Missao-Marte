# Fase 06 — primeira etapa do porte

Base: Fase 7 desktop, versão controle-dialogo. O domínio e os assets originais foram preservados. Adicionado módulo Android, launcher, manifesto, ícone derivado do sprite original, dependências nativas e configurações do SDK. Ainda NÃO é o porte final: controles touchscreen, formulários nativos, configuração de servidor e publicação ainda precisam ser implementados. O servidor continua sendo o original.

## Abrir no Windows
1. Extraia este ZIP. Abra PowerShell na pasta `fase-06-android/cliente`.
2. O ZIP original não contém gradle-wrapper.jar. Execute `powershell -ExecutionPolicy Bypass -File .\preparar-wrapper.ps1` para obter o wrapper oficial 8.7 (internet necessária).
3. No Android Studio, Open > selecione a pasta `cliente` (a que contém settings.gradle).
4. Se necessário, configure `cliente/local.properties` com `sdk.dir=C:/Users/SEU_USUARIO/AppData/Local/Android/Sdk`.
5. Selecione JDK 17 como Gradle JDK. Sincronize o projeto.
6. Execute ` .\gradlew.bat :android:assembleDebug` no terminal de cliente.

A compilação Android não foi executada neste ambiente (sem SDK Android, JDK 17 ou acesso às dependências). APIs Java em aparelhos antigos e a execução em celular ainda precisam ser verificadas. Não há APK neste pacote. Os documentos anteriores descrevem a versão desktop; não são evidências do porte.
