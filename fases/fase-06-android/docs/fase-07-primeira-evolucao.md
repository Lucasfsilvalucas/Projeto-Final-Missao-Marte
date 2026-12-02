# Primeira evolução — recursos visuais integrados

- 15 quadros progressivos do fogo azul com contorno azul no casco.
- Quadros em `cliente/core/assets/imagens/nave_primeira_evolucao_propulsao.png` (15x128 por 160).
- Mesma progressão da nave básica via `QuadroDePropulsao`.
- Teste visual no desktop: `cd cliente` e `./gradlew.bat :lwjgl3:run -Dmissaomarte.nave=evoluida`.
- O modo visual evoluído é demonstração, não upgrade jogável: o domínio e a colisão seguem iguais à nave básica. A implementação das regras virá em etapa posterior.
- Ainda requer validação com Gradle e execução no Windows; wrapper JAR não estava no arquivo de origem.
