# Fase 7 — Colisão destrutiva

A cada impacto entre a nave e um perigo, os asteroides e inimigos atingidos são removidos imediatamente da missão. Assim, o mesmo objeto não pode provocar dano novamente por sobreposição da nave (inclusive quando ela ocupar 3×3 células futuramente).

- `Missao.destruirPerigosEmContato()` percorre os asteroides e inimigos que ocupam células da nave, remove-os e retorna as posições.
- `Partida` registra uma única perda de vida e penalidade de cinco pontos por evento de contato, independentemente de quantos perigos foram eliminados simultaneamente.
- `ResultadoTurno.impactos()` carrega os pontos da colisão.
- `GameScreen` produz a animação `EXPLOSAO` no local de cada objeto destruído, sem deixar o sprite original no mapa.
- O mesmo procedimento se aplica a inimigos que se deslocam para dentro da nave.

Ainda não altera o tamanho lógico das naves: a nave básica continua 1×2, e a primeira evolução 3×3 será implementada depois. Nenhum sprite novo de explosão é necessário, pois a animação `explosao` já existe no projeto.

Validação: código de domínio/aplicação compilado com `javac` e executado teste mínimo sem JUnit; compilação do projeto libGDX e testes Gradle completos não executados, pois não foi fornecido `gradle-wrapper.jar` no pacote de origem.
