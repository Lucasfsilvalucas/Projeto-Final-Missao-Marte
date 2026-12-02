# Diagnóstico inicial da evolução livre

## Origem

Esta fase parte da Fase 05, antes da adaptação Android. A cópia do código original foi preservada, exceto pelo nome do projeto Gradle e por este material de planejamento.

## Pontos confirmados no código

- `Nave.java`: a nave tem posição, direção, cauda e ocupa **2 células**; capacidade inicial de passageiros é 5 e vidas iniciais são 3.
- `CriadorMissao.java`: cria `new Nave("A-1", 5)` e reserva posição e cauda na geração do mapa.
- `Missao.java`: testa colisões com `nave.ocupa(posicao)` e opera embarque/desembarque.
- `core/assets/imagens`: há `nave.png`, `nave_basica.png`, `fundo_mapa_basico.png` e outros recursos.
- `gdx/GameScreen.java`, `gdx/MapaGeometria.java` e `gdx/hud/HudRenderer.java`: partes a inspecionar ao introduzir tamanhos de nave e mapas diferentes.

## Decisões pendentes de design

Ainda não há especificação detalhada das naves evoluídas, dimensões finais do mapa ou regras dos novos inimigos. Esses valores devem ser escolhidos antes de mudar as regras e os testes.

## Critérios de aceite para a primeira mecânica

- Compilar com JDK 17 / Gradle 8.7.
- Manter comportamento existente como padrão; acrescentar variantes sem quebrar os testes antigos.
- Cobrir com testes tamanho/ocupação, limites do mapa, colisão e embarque.
- Não alterar as rotas REST do servidor só por uma melhoria visual.
