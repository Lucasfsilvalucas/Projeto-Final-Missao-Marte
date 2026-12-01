# Auditoria SOLID e GRASP — Missão Marte, fase 7
Base: menu-limpo-fonte e menu-limpo-executavel. Refatoração conservadora: sem alteração intencional de regras ou layout.

## SOLID
| Princípio | Evidência e avaliação |
|---|---|
| SRP | HudRenderer, MundoRenderer, GerenciadorDeSom e RankingService separam responsabilidades. SequenciaDialogo agora controla etapas e tempo independentemente do desenho. GameScreen ainda concentra coordenação, efeitos e envio de resultados. |
| OCP | Inimigo.executarPatrulha e atualizarTransicao são pontos de extensão polimórficos; Missao e Partida não precisam conhecer InimigoEvoluido para atualizar o comportamento. CriadorMissao ainda conhece tipos concretos. |
| LSP | Professor, Astronauta e Engenheiro implementam o contrato de Passageiro; InimigoEvoluido especializa a movimentação de Inimigo. A simulação comparativa preservou o comportamento observado; isso não é prova universal de substituição. |
| ISP | EntidadeMapa e RankingRepository têm contratos pequenos; não foi identificada necessidade de fracioná-los nesta revisão. |
| DIP | RankingService depende de RankingRepository, não de ArquivoRankingRepository; MissaoMarteGame recebe serviços por construtor. Dependências gráficas permanecem na camada gdx. |

## GRASP
Information Expert: Nave controla vidas e passageiros; Missao controla embarque, entrega e contatos. Creator: CriadorMissao monta as entidades. Controller: Partida recebe comandos e coordena os resultados; GameScreen coordena entrada e apresentação. Low Coupling / High Cohesion: domínio sem LibGDX; removida dependência direta de Missao e Partida para InimigoEvoluido; fluxo do diálogo extraído. Polymorphism: pontuação por Passageiro e comportamento dos inimigos. Pure Fabrication: HudRenderer, RankingService, SequenciaDialogo. Indirection: RankingRepository e TecladoParaComando. Protected Variations: contratos de persistência e especialização de comportamento. Não se afirma conformidade absoluta com todos os princípios.

## Alterações
- Comportamento temporal e de patrulha delegado a cada inimigo; Missao verifica contatos. Mantidos os intervalos de 0,4 e 0,65 s.
- SequenciaDialogo: enum com cinco etapas, temporização do zoom e digitação, sem dependência de OpenGL. DialogoFase continua responsável pelo desenho e adaptação de entrada.
- Removida EscolhaFase e caminhos redundantes da antiga escolha textual, já interceptados por DialogoFase.
- Atualizadas duas verificações da área protegida evoluída para raio 2 (5×5).

## Validação
Compilação de todo o código principal do cliente com javac --release 17: aprovada. Simulação comparativa de 100 sementes por fase, 300 atualizações por cenário: 60.000 registros idênticos entre JAR anterior e classes refatoradas (pontuação, estado, vidas, posição, entregas, posições e orientação dos inimigos); verificações de zona segura e contagem de passageiros aprovadas. Teste independente da sequência de diálogos: aprovado. Os programas de teste estão em cliente/tools/auditoria. Incluído teste JUnit equivalente para a sequência. Não executada a suíte JUnit/Gradle completa, nem partida visual no Windows. Servidor não alterado nem recompilado. O padrão State completo do GoF não é comprovado pelo uso de enum; a sequência funciona como máquina de estados.

## Próximos passos
Separar efeitos e envio de resultados de GameScreen e, se exigido pelo professor, implementar State com objetos de estado específicos. Evitar refatorações amplas antes de testes visuais e de integração.
