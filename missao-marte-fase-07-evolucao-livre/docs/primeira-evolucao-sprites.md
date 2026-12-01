# Primeira evolução — sprites de propulsão (Fase 7)

- Nave: primeiro modelo evoluído, com asas largas e cinco propulsores.
- Contorno: azul-ciano fino, mantendo o corpo branco/preto.
- Frames: 15 quadros PNG RGBA, 128×160 px, com espaçamento uniforme.
- Quadro 0: motores desligados; quadro 14: máxima potência, sempre com chamas azuis.
- Atlas: `cliente/core/assets/imagens/nave_primeira_evolucao_propulsao.png` (1920×160).
- `Imagem.java` declara os dois recursos.
- Os sprites estão disponíveis mas o jogo continua desenhando a nave básica: a seleção da evolução e a alteração das regras de ocupação do mapa serão implementadas depois.
- A nave da segunda evolução não foi alterada.
