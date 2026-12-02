# Correcao: mapa evoluido com camera

- A fase basica continua com 19 x 19 celulas (limite = 9).
- A fase evoluida passou a usar 27 x 27 celulas (limite = 13).
- A janela do jogo continua mostrando 19 x 19 celulas de cada vez, na mesma escala visual da fase basica, sem comprimir o mapa.
- A camera segue a posicao interpolada da nave e para nos limites do mapa, evitando mostrar area fora do cenario.
- Adicionado `fundo_mapa_evoluido.png` com campo de estrelas proprio da segunda fase.
- Permanecem 15 inimigos basicos, 3 inimigos evoluidos e nenhum asteroide.
- O mapa da fase basica, a pontuacao acumulada e a nave evoluida 3 x 3 permanecem inalterados.

Verificacao: compilacao do cliente com JDK 21 usando `--release 17` e bibliotecas da versao executavel anterior; verificacao programatica de camera, dimensoes, inimigos e ausencia de asteroides. O jogo completo ainda precisa ser verificado visualmente no Windows.
