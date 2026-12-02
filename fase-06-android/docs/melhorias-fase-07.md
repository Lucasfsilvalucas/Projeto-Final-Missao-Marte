
## Movimento dos inimigos proximo a base

A zona de pouso 3 x 3 permanece proibida tanto na criacao quanto na movimentacao.
Quando o movimento aleatorio apontar para uma celula protegida, o inimigo
executa um passo na direcao oposta, em vez de ficar parado. O rebote
na borda do mapa continua funcionando. Se nenhuma posicao valida for
possivel, o inimigo fica onde esta para preservar a seguranca da base.
Os testes `ZonaSeguraPousoTest` cobrem o rebote horizontal, vertical,
o limite do mapa e a proibicao da zona de pouso.
