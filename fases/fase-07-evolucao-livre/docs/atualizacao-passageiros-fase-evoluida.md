# Fase 7 — atualização dos passageiros

Na fase evoluída, acessada após concluir a dificuldade Difícil, o jogo agora gera **16 passageiros**: **2 professores**, **7 engenheiros** e **7 astronautas**, com posições distintas. A fase básica continua com 10 passageiros.

A nave evoluída permanece com capacidade de 5 passageiros por viagem, exigindo voltar à base para entregar os resgatados. Os inimigos da fase evoluída permanecem em 15 básicos e 3 evoluídos; nenhum asteroide é gerado. A conclusão da fase continua exigindo a entrega de todos os passageiros.

Verificação: `javac --release 17` compilou o código principal; foram verificadas 500 gerações da fase evoluída com sementes distintas. Execução gráfica completa no Windows e testes JUnit da suíte inteira não foram realizados nesta atualização.
