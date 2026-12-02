# Missão Marte — Fase 07 (início do desenvolvimento)

Esta pasta é uma **cópia independente** do código-fonte da Fase 05 para começar a evolução livre no **desktop**. O servidor e as regras do jogo da Fase 5 foram preservados. **Alterações visuais da Fase 7:** sprites e animação de 15 quadros das naves básica e primeira evolução, com contorno azul. As futuras mecânicas de evolução ainda não foram implementadas.

## Como executar no Windows (JDK 17)

Em um PowerShell, na pasta `servidor`:

```powershell
.\gradlew.bat test
.\gradlew.bat bootRun --console=plain
```

Em outro PowerShell, na pasta `cliente`:

```powershell
.\gradlew.bat clean build
.\gradlew.bat :lwjgl3:run --console=plain
```

Sem servidor, o jogo deve permanecer jogável em modo convidado. O primeiro build precisa baixar as dependências, se não estiverem no cache. Esta cópia não foi compilada neste ambiente; valide no seu Windows.

## Propulsão da nave básica (integrada)

- `core/assets/imagens/nave_basica_propulsao.png`: faixa horizontal de 15 quadros, cada um com 48×128 pixels e transparência.
- `core/assets/imagens/nave_basica.png`: referência atualizada sem fogo (48×128).
- `gdx/visual/QuadroDePropulsao.java`: controla aceleração visual 0–14 enquanto a nave se desloca e desaceleração até 0 após parar.
- `gdx/visual/MundoRenderer.java`: desenha a nova sequência, preservando alinhamento e rotação, sem sobrepor o propulsor antigo.
- Quadros individuais: `docs/sprites/nave-basica/`.
- Os movimentos continuam por turnos; esta é uma **animação visual**, não um novo sistema de física.

## Primeira evolução — combustão integrada (visual de demonstração)

- `core/assets/imagens/nave_primeira_evolucao.png`: sprite sem combustão, com contorno azul (128×160).
- `core/assets/imagens/nave_primeira_evolucao_propulsao.png`: spritesheet horizontal com 15 quadros de 128×160 pixels.
- `gdx/recursos/Imagem.java` e `Recursos.java`: carregam os 15 quadros da primeira evolução (corrigida a duplicação no enum da versão anterior).
- `gdx/visual/MundoRenderer.java`: o mesmo controlador gradual `QuadroDePropulsao` anima a nave selecionada.
- `docs/sprites/primeira-evolucao/`: os 15 PNGs individuais.

**Prévia da primeira evolução no desktop**, sem mudar as regras nem a nave lógica:

```powershell
cd cliente
.\gradlew.bat :lwjgl3:run -Dmissaomarte.nave=evoluida --console=plain
```

Sem essa opção, a nave básica aparece normalmente. Este recurso **só troca a aparência**: dimensões de colisão, vidas e capacidade de passageiros continuam da nave base. A seleção/evolução real das naves será feita depois, com testes de domínio.

## Próximos passos

1. Definir os modelos de nave (tamanho em células, capacidade, vidas, velocidade e progressão).
2. Modificar `domain/Nave.java` e `application/CriadorMissao.java` com testes de colisão para naves maiores.
3. Adaptar mapa e renderização (`gdx/MapaGeometria.java`, `gdx/GameScreen.java`, `gdx/hud/HudRenderer.java`).
4. Integrar sprites novos ao inventário existente (`core/assets/imagens` e `gdx/recursos`).
5. Preservar modo clássico, autenticação e API REST; testar cliente e servidor.
6. Depois, criar módulo `android` e controles de toque, sem reescrever o domínio.

## Arquitetura

- `cliente/core/src/main/java/missaomarte/domain`: regras e entidades, sem libGDX.
- `cliente/core/src/main/java/missaomarte/application`: criação e fluxo de partida.
- `cliente/core/src/main/java/missaomarte/gdx`: tela, desenho, recursos e entrada.
- `cliente/lwjgl3`: desktop.
- `servidor`: backend original da Fase 05, independente.

O arquivo `cliente/settings.gradle` foi atualizado somente para o nome da Fase 7.

## Fase 7 — embarque automático por contato

Ao mover a nave, qualquer passageiro que ocupar uma célula da nave é embarcado
automaticamente, sem apertar `E`. A checagem usa `Nave.ocupa(Posicao)`; portanto,
vale para a ponta e a cauda da nave básica (1x2) e poderá aproveitar o formato
3x3 da primeira evolução quando sua lógica de ocupação for implementada.

O embarque respeita a capacidade, remove apenas passageiros efetivamente
embarcados do mapa, soma os pontos uma vez por passageiro e emite `EMBARQUE`
para acionar o som e o brilho já existentes. O desembarque na base não mudou.
A tecla `E` permanece reconhecida por compatibilidade com comandos antigos,
mas não é necessária para recolher passageiros.

Teste adicionado: `EmbarqueAutomaticoTest` (contato pela frente, cauda,
múltiplos passageiros, capacidade e ausência de embarque sem contato).


## Fase evoluida (transicao no desktop)

Ao concluir a primeira fase na dificuldade **DIFICIL**, apos entregar todos os 10 passageiros na base, o mapa congela e pergunta se o piloto quer continuar. **Enter/S**: prosseguir para a fase evoluida; **N/Esc**: encerrar a campanha e voltar ao menu com Enter. Facil e Medio nao desbloqueiam a transicao.

Na fase evoluida, a nave A-2 ocupa **3 x 3 celulas reais**, incluindo as asas para embarque e colisao. O mapa possui 10 passageiros, **15 inimigos basicos, 3 inimigos evoluidos e nenhum asteroide**. A pontuacao da fase anterior e mantida, e as vidas da nave comecam em 3 na fase nova. O resultado final e registrado no ranking quando a campanha termina.

Os inimigos evoluidos usam o sprite vermelho de asas mecanicas aprovado anteriormente; nesta entrega, o comportamento de movimento continua aleatorio, como o dos inimigos basicos.

A compilacao completa do cliente ainda deve ser validada em ambiente com Gradle/libGDX instalado.

### Correção da câmera na fase evoluída

O mapa evoluído possui 27 × 27 células, mas a área da partida mostra apenas
11 × 11 células por vez. A câmera acompanha a nave e limita seu deslocamento
nas bordas. O mapa não é reduzido para caber inteiro na janela de 600 × 600.
A fase inicial continua com a visualização anterior.
