# Tamanho dos inimigos na Fase 7

- Inimigo básico: ocupa **1 × 1 célula**.
- Inimigo evoluído: ocupa **1 × 2 células** (cabeça na posição da entidade, cauda na célula logo abaixo).
- Nave do jogador na fase evoluída: **3 × 3 células**.

O renderizador dimensiona o sprite do inimigo evoluído para 1 × 2 células. A lógica de colisão verifica qualquer célula ocupada por ele, e o gerador de fases reserva todas essas células, evitando sobreposições na distribuição inicial. A zona segura da base e os limites do mapa também consideram a cauda dos inimigos evoluídos.

O estilo do sprite não foi alterado, apenas suas dimensões na apresentação e ocupação lógica. Ainda é preciso confirmar a proporção visual no Windows.
