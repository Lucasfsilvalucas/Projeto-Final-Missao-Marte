# Fase 7 — Tela de partida sem painel lateral

- A área do mapa mudou de 418 × 418 em (18,100) para **600 × 600 em (100,0)** dentro da janela lógica 800 × 600.
- O painel lateral, barra de ajuda, instruções de teclas, placar e mensagens permanentes foram retirados da renderização da partida.
- Apenas `Vidas: N` aparece no canto superior esquerdo da janela, com fundo escuro discreto para leitura.
- Sons, mensagens flutuantes de pontos, explosões, confete de embarque, animação das naves e telas de vitória/derrota foram mantidos.
- O modelo de regras e os dados do servidor não foram alterados.

## Verificações pendentes

A inspeção dos fontes e dos recursos foi feita, mas o projeto disponibilizado não inclui `gradle-wrapper.jar`. É necessário compilar e abrir o cliente no Windows com o wrapper restaurado ou Gradle instalado, para validar visualmente a interface.
