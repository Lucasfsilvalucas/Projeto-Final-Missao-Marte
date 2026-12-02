package missaomarte.gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import missaomarte.application.*;
import missaomarte.domain.Posicao;
import missaomarte.gdx.recursos.*;
import missaomarte.gdx.visual.*;
import missaomarte.gdx.hud.HudRenderer;

import missaomarte.application.servidor.PartidaConcluida;
import missaomarte.application.servidor.Sessao;

final class GameScreen extends TelaBase {
    private final Sessao sessao;
    private PartidaConcluida resultadoOnline;
    private EstadoEnvio envio = EstadoEnvio.INATIVO;
    private String avisoEnvio = "";
    private enum EstadoEnvio { INATIVO, ENVIANDO, CONFIRMADO, FALHOU }
    final Partida partida;
    private final MundoRenderer mundo;
    private final HudRenderer hud;
    private final EfeitosVisuais efeitos=new EfeitosVisuais();
    private final MensagensFlutuantes textos=new MensagensFlutuantes();
    private final Tremor tremor=new Tremor();
    private final RepetidorDeTecla repetidor=new RepetidorDeTecla();
    private String mensagem="Explore Marte e resgate os passageiros.";
    private boolean resultadoRegistrado,entrou;
    private boolean recusouEvolucao;
    void encerrarSemEvoluir(){
        recusouEvolucao=true;
        pararRepeticao();
        DialogoFase.limpar(this);
        registrarFimDaCampanha();
    }
    DialogoFase dialogo;
    boolean aguardaEscolha(){return !recusouEvolucao && partida.podeAvancar();}
    private int teclaSegurada=-1;
    int orientacao;
    private Comando comandoSegurado;
    private float piscar, flash;
    private final Rectangle areaMapa = new Rectangle(MundoRenderer.X, MundoRenderer.Y,
            MundoRenderer.TAMANHO, MundoRenderer.TAMANHO);
    private final Rectangle recorteMapa = new Rectangle();
    private final com.badlogic.gdx.math.Matrix4 tremorMatriz = new com.badlogic.gdx.math.Matrix4();
    GameScreen(MissaoMarteGame game,Partida partida) { super(game);this.partida=partida; this.sessao=game.sessao;
        mundo=new MundoRenderer(game.recursos, partida.getLimite()); hud=new HudRenderer(game.recursos);
    }
    private void executar(Comando comando) {
        if(comando==Comando.INVALIDO || partida.getEstado()!=EstadoPartida.EM_ANDAMENTO)return;
        if(comando==Comando.SAIR){partida.executar(comando);game.menu();return;}
        int antes=partida.getPontos();
        ResultadoTurno resultado = partida.executar(comando);
        if (resultado.eventos().contains(EventoTurno.MOVIMENTO)) {
            orientacao = switch (comando) {
                case CIMA -> 0;
                case DIREITA -> -90;
                case BAIXO -> 180;
                case ESQUERDA -> 90;
                default -> orientacao;
            };
        }
        processarResultado(resultado, antes);
    }
    private void processarResultado(ResultadoTurno resultado, int pontosAntes) {
        mensagem=resultado.mensagem();
        Posicao p=partida.getMissao().getNave().getPosicao();
        for(EventoTurno e:resultado.eventos()){
            switch(e){
                case MOVIMENTO -> game.sons.tocar(Som.MOVER);
                case EMBARQUE -> {
                    game.sons.tocar(Som.EMBARCAR);
                    efeitos.adicionar(Imagem.BRILHO,p.x(),p.y(),.5f);
                    efeitos.adicionar(Imagem.CONFETE_VERDE,p.x(),p.y(),.6f);
                }
                case ENTREGA -> {game.sons.tocar(Som.ENTREGAR);efeitos.adicionar(Imagem.BRILHO,0,0,.5f);textos.adicionar("Entregue!",0,0);}
                case COLISAO -> {
                    game.sons.tocar(Som.COLISAO);
                    for (Posicao impacto : resultado.impactos()) {
                        efeitos.adicionar(Imagem.EXPLOSAO, impacto.x(), impacto.y(), .55f);
                    }
                    tremor.iniciar(.35f,7f);piscar=1f;flash=.28f;
                }
                case VITORIA -> {game.sons.pausaFinal();game.sons.tocar(Som.VITORIA);}
                case DERROTA -> {game.sons.pausaFinal();game.sons.tocar(Som.DERROTA);}
            }
        }
        int diferenca=partida.getPontos()-pontosAntes;
        if(Math.abs(diferenca)>1)textos.adicionar((diferenca>0?"+":"")+diferenca,p.x(),p.y());
        boolean concluida = resultado.estado()==EstadoPartida.VITORIA || resultado.estado()==EstadoPartida.DERROTA;
        // A vitória na primeira fase difícil abre a escolha de continuar.
        // Só registra o resultado se o jogador encerrar ou após a fase evoluída.
        if (concluida && !partida.podeAvancar()) registrarFimDaCampanha();
        if(resultado.estado()!=EstadoPartida.EM_ANDAMENTO)pararRepeticao();
    }
    void registrarFimDaCampanha() {
        if (resultadoRegistrado) return;
        resultadoRegistrado = true;
        if (sessao != null) {
            resultadoOnline = PartidaConcluida.de(partida);
            enviarResultado();
        } else if (partida.getEstado()==EstadoPartida.VITORIA) {
            entrou=game.ranking.registrarVitoria(partida);
        }
    }
    void iniciarFaseEvoluida() {
        if (!aguardaEscolha() || dialogo == null || !dialogo.autorizouAvanco()) return;
        DialogoFase.limpar(this);
        pararRepeticao();
        // Preserva pontuacao e identidade do piloto; reinicia as vidas na fase 2.
        // O mapa evoluido tem 27 x 27 celulas, todas visiveis com camera fixa.
        final int limiteEvoluido = 13;
        Partida proxima = new Partida(game.criador.criarEvoluida(limiteEvoluido),
                partida.getDificuldade(), limiteEvoluido, partida.getPiloto(),
                game.random, partida.getPontos());
        game.sons.musicaMenu();
        game.setScreen(new GameScreen(game, proxima));
    }
    private void enviarResultado() {
        envio = EstadoEnvio.ENVIANDO;
        avisoEnvio = "Enviando resultado...";
        game.servidor.enviar(sessao, resultadoOnline, resposta -> {
            if (game.getScreen() != this) return;
            if (resposta.naoAutorizada()) {
                game.expirarSessao();
            } else if (resposta.sucesso()) {
                envio = EstadoEnvio.CONFIRMADO;
                avisoEnvio = "Resultado enviado ao servidor.";
            } else {
                envio = EstadoEnvio.FALHOU;
                avisoEnvio = resposta.erro();
            }
        });
    }
    private void pararRepeticao(){comandoSegurado=null;teclaSegurada=-1;repetidor.parar();}
    @Override public void show(){super.show();instalar(new InputAdapter(){
        @Override public boolean keyDown(int tecla){
            if(tecla==Input.Keys.NUMPAD_ENTER)tecla=Input.Keys.ENTER;
            if(DialogoFase.tecla(GameScreen.this,tecla))return true;
            if(partida.getEstado()!=EstadoPartida.EM_ANDAMENTO){
                if (envio == EstadoEnvio.ENVIANDO) return true;
                if (tecla == Input.Keys.R && envio == EstadoEnvio.FALHOU) {
                    enviarResultado();
                    return true;
                }
                if (tecla == Input.Keys.ENTER) {
                    game.menu();
                    return true;
                }
                if(tecla==Input.Keys.ESCAPE){game.menu();return true;}
                return false;
            }
            Comando c=TecladoParaComando.converter(tecla);
            if(c==Comando.INVALIDO)return false;
            if(c==Comando.CIMA||c==Comando.BAIXO||c==Comando.ESQUERDA||c==Comando.DIREITA){
                if(tecla==teclaSegurada)return true;
                teclaSegurada=tecla;comandoSegurado=c;repetidor.iniciar();
            }
            executar(c);return true;
        }
        @Override public boolean touchDown(int x,int y,int pointer,int button){return DialogoFase.mouse(GameScreen.this,x,y,button);}
        @Override public boolean keyUp(int tecla){if(teclaSegurada==tecla)pararRepeticao();return false;}
    });}
    @Override public void hide(){DialogoFase.limpar(this);pararRepeticao();super.hide();}
    @Override protected boolean toqueEspecial(float x,float y){if(!aguardaEscolha())return false; return DialogoFase.toque(this,x,y);}
    @Override protected void botoesToque(){
        if(aguardaEscolha())return;
        if(partida.getEstado()!=EstadoPartida.EM_ANDAMENTO){botao("Menu",Input.Keys.ENTER,250,100,300,55);if(envio==EstadoEnvio.FALHOU)botao("Reenviar",Input.Keys.R,250,35,300,50);return;}
        // Controle direcional centralizado na parte inferior (camera centrada em x=400).
        botao("↑",Input.Keys.UP,370,76,60,60);
        botao("←",Input.Keys.LEFT,304,10,60,60);
        botao("↓",Input.Keys.DOWN,370,10,60,60);
        botao("→",Input.Keys.RIGHT,436,10,60,60);
        botao("Som",Input.Keys.M,-120,150,95,50);botao("Abortar",Input.Keys.Q,-120,85,95,50);
    }
    @Override protected void desenhar(float delta){
        if(DialogoFase.render(this,delta))return;
        if(partida.getEstado()==EstadoPartida.EM_ANDAMENTO && comandoSegurado!=null && repetidor.atualizar(delta))executar(comandoSegurado);
        int pontosAntes=partida.getPontos();
        partida.atualizarInimigos(delta).ifPresent(resultado -> processarResultado(resultado, pontosAntes));
        if (partida.getEstado() == EstadoPartida.EM_ANDAMENTO) {
            efeitos.atualizar(delta);textos.atualizar(delta);tremor.atualizar(delta);
            piscar=Math.max(0,piscar-delta);flash=Math.max(0,flash-delta);
        }
        game.viewport.calculateScissors(game.batch.getTransformMatrix(), areaMapa, recorteMapa);
        if (ScissorStack.pushScissors(recorteMapa)) {
            desenharMapa(partida.getEstado() == EstadoPartida.EM_ANDAMENTO ? delta : 0f);
            ScissorStack.popScissors();
        }
        if(flash>0){
            com.badlogic.gdx.Gdx.gl.glEnable(GL20.GL_BLEND);
            com.badlogic.gdx.Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA,GL20.GL_ONE_MINUS_SRC_ALPHA);
            game.shapes.begin(ShapeRenderer.ShapeType.Filled);
            game.shapes.setColor(1f,.1f,.1f,flash*.9f);
            game.shapes.rect(MundoRenderer.X,MundoRenderer.Y,MundoRenderer.TAMANHO,MundoRenderer.TAMANHO);
            game.shapes.end();com.badlogic.gdx.Gdx.gl.glDisable(GL20.GL_BLEND);
        }
        if (partida.getEstado() == EstadoPartida.EM_ANDAMENTO) {
            hud.desenhar(game.shapes,game.batch,game.font,partida,mensagem,game.sons.mudo());
        } else {
            desenharTelaFinal();
        }
    }
    /** Exibe apenas texto sobre o mapa congelado, no estilo das demais telas. */
    private void desenharTelaFinal() {
        String titulo = partida.getEstado() == EstadoPartida.VITORIA
                ? "MISSAO CUMPRIDA!" : "GAME OVER";
        com.badlogic.gdx.graphics.Color corAnterior =
                new com.badlogic.gdx.graphics.Color(game.font.getColor());

        escreverResultado(titulo, 390);
        escreverResultado("Pontuacao: " + partida.getPontos(), 352);
        if (!game.toque) escreverResultado("ENTER - Voltar ao menu inicial", 314);

        if (envio == EstadoEnvio.ENVIANDO) {
            escreverResultado("Enviando pontuacao ao servidor...", 230);
        } else if (envio == EstadoEnvio.CONFIRMADO) {
            escreverResultado("Pontuacao enviada ao servidor.", 230);
        } else if (envio == EstadoEnvio.FALHOU) {
            escreverResultado(game.toque ? "Falha no envio." : "Falha no envio. R - Tentar novamente", 230);
        }
        game.font.setColor(corAnterior);
    }

    /** Sombra discreta para legibilidade, sem caixa ou fundo adicional. */
    private void escreverResultado(String texto, float y) {
        game.font.setColor(com.badlogic.gdx.graphics.Color.BLACK);
        centralizar(texto, y - 2);
        game.font.setColor(MissaoMarteGame.COR_TEXTO);
        centralizar(texto, y);
    }

    private void desenharMapa(float delta) {
        float amp=tremor.amplitude();
        game.batch.setTransformMatrix(tremorMatriz.setToTranslation((float)Math.sin(com.badlogic.gdx.utils.TimeUtils.millis()*.08)*amp,(float)Math.cos(com.badlogic.gdx.utils.TimeUtils.millis()*.11)*amp,0));
        game.batch.begin();
        mundo.desenhar(game.batch, partida.getMissao(), delta, orientacao,
                piscar, efeitos);
        for(var t:textos.listar()){
            var cor = MissaoMarteGame.COR_TEXTO;
            game.font.setColor(cor.r,cor.g,cor.b,t.opacidade());
            game.font.draw(game.batch,t.conteudo,mundo.geometria().xCanto(t.x),mundo.geometria().yCanto(t.yVisual()) + mundo.geometria().celula());
        }
        game.font.setColor(MissaoMarteGame.COR_TEXTO);game.batch.end();
        game.batch.setTransformMatrix(tremorMatriz.idt());
    }
}
