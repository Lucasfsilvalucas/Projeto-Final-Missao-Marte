# Fase 7 — primeira implementação: nave básica

Aprovada a folha com 15 estágios de chama azul e pequeno contorno azul do casco.

A animação foi extraída da folha visual aprovada e normalizada em 15 quadros de 48x128. O renderer utiliza a animação integrada (nave + chama), alinhada ao centro da nave, com rotação em torno do mesmo pivô. Não altera o servidor nem domínio.

Validação: rodar no Windows `cd cliente; .\gradlew.bat clean test :lwjgl3:run`. A nave deve começar sem chama, acender quando se movimenta, alcançar chama forte caso continue em movimento e apagar gradualmente ao parar.

O gradle-wrapper.jar não está incluído no ZIP de origem; se o comando Gradle falhar por ausência desse arquivo, restaure o JAR oficial do Gradle wrapper 8.7 no caminho `cliente/gradle/wrapper/gradle-wrapper.jar` antes de testar.
