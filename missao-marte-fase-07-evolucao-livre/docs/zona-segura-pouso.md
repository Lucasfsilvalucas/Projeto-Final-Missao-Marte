# Zona segura de pouso — Fase 7

O local de pouso é a posição (0, 0). As naves inimigas não podem surgir nem entrar no quadrado de 3 × 3 células centrado na base: `-1 <= x <= 1` e `-1 <= y <= 1`.

- **Surgimento:** `CriadorMissao` escolhe os inimigos dentre as células livres fora da zona protegida. Caso não haja espaço suficiente, lança uma exceção clara em vez de ficar tentando sortear indefinidamente.
- **Movimento:** `Inimigo.mover` mantém o deslocamento aleatório e os limites do mapa, mas recusa movimentos que entrariam na zona segura. `Missao.moverInimigos` passa a posição da base para o inimigo.
- **Escopo:** a mudança afeta apenas inimigos; não altera o pouso, o movimento da nave, asteroides, a API ou o ranking. A proteção não remove inimigos existentes que tenham sido instanciados manualmente já dentro da zona, mas novas missões nunca os posicionam ali.
- **Testes:** `ZonaSeguraPousoTest` cobre surgimento, deslocamento e integração com o movimento da missão.

**Verificação:** compilação das classes principais de domínio/aplicação e checagens executadas diretamente em Java. A suíte Gradle/JUnit completa não foi executada neste ambiente porque o pacote de origem não inclui `gradle-wrapper.jar`.
