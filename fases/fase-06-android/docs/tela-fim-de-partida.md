# Tela de fim de partida — Fase 7

Quando o estado da partida é `VITORIA` ou `DERROTA`, o mapa deixa de receber atualizações das regras e a tela exibe um painel escuro centralizado com o resultado, a pontuação final e a instrução `ENTER - Voltar ao menu inicial`.

- `ENTER`: retorna ao menu inicial (após terminar o envio de resultado, caso haja uma sessão online).
- `ESC`: retorna ao menu inicial.
- `R`: tenta enviar a pontuação novamente se a integração online falhou.
- O resultado da partida segue sendo registrado no ranking local (convidado/vitória) ou enviado ao servidor (usuário autenticado), como antes.

O HUD de vidas continua no canto superior esquerdo **durante** a partida e é substituído pelo painel final ao concluir.

## Validação pendente

O código e os recursos foram inspecionados, mas a compilação Gradle e o teste visual no desktop devem ser realizados na máquina com JDK 17 e wrapper configurado.
