package missaomarte.gdx.visual;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import missaomarte.domain.*;
import missaomarte.gdx.MapaGeometria;
import missaomarte.gdx.recursos.*;

public final class MundoRenderer {
    public static final float X = 100, Y = 0, TAMANHO = 600;
    private final Recursos recursos;
    private final PosicoesVisuais posicoes = new PosicoesVisuais();
    private final MapaGeometria geo;
    private final float celula;
    private final int limite;
    private float tempo;
    private final QuadroDePropulsao propulsao = new QuadroDePropulsao();
    // Demonstração visual da primeira evolução; não muda o modelo lógico da nave.
    private final boolean primeiraEvolucaoVisual;

    public MundoRenderer(Recursos recursos, int limite) {
        this.recursos = recursos;
        this.limite = limite;
        // O tabuleiro inteiro permanece visivel, inclusive os inimigos distantes.
        int raioVisivel = limite;
        celula = TAMANHO / (2 * raioVisivel + 1);
        geo = new MapaGeometria(X, Y, celula, limite, raioVisivel);
        primeiraEvolucaoVisual = "evoluida".equalsIgnoreCase(
                System.getProperty("missaomarte.nave", "basica"));
    }

    public void desenhar(SpriteBatch batch, Missao missao, float delta,
                        int orientacao, float piscar, EfeitosVisuais efeitos) {
        tempo += delta;
        var objetos = missao.entidadesVisiveis();
        posicoes.sincronizar(objetos, delta);
        PosicaoVisual naveVisual = posicoes.obter(missao.getNave());
        // Camera fixa: a nave se move dentro do tabuleiro, nao o tabuleiro.
        float ladoMapa = celula * (2f * limite + 1f);
        Imagem fundo = missao.getNave().isEvoluida()
                ? Imagem.FUNDO_MAPA_EVOLUIDO : Imagem.FUNDO_MAPA;
        batch.draw(recursos.quadro(fundo), geo.xCanto(-limite),
                geo.yCanto(limite), ladoMapa, ladoMapa);

        Posicao base = missao.getBase().getPosicao();
        boolean evoluida = missao.getNave().isEvoluida();
        float anel = celula * (evoluida ? 4.7f : 2.7f);
        batch.draw(recursos.quadro(Imagem.ANEL_POUSO), geo.xCentro(base.x()) - anel / 2,
                geo.yCentro(base.y()) - (anel + (evoluida ? 0 : celula)) / 2, anel, anel);
        for (EntidadeMapa e : objetos) {
            if (e instanceof Nave || e instanceof Base) continue;
            PosicaoVisual v = posicoes.obter(e);
            Imagem imagem = e instanceof InimigoEvoluido ? Imagem.INIMIGO_EVOLUIDO
                    : SimboloParaImagem.de(e.getSimbolo());
            TextureRegion quadro = imagem == Imagem.INIMIGO
                ? recursos.animacao(imagem, .3f).getKeyFrame(tempo, true) : recursos.quadro(imagem);
            if (e instanceof InimigoEvoluido evoluido) {
                float ox=celula/2,oy=celula*1.5f;
                batch.draw(quadro,geo.xCentro(v.x())-ox,geo.yCentro(v.y())-oy,ox,oy,celula,2*celula,1,1,evoluido.getOrientacaoGraus());
            } else if(e instanceof Inimigo inimigo){
                float lado=celula*(missao.getNave().isEvoluida()?.6f:1f),o=lado/2;
                batch.draw(quadro,geo.xCentro(v.x())-o,geo.yCentro(v.y())-o,o,o,lado,lado,1,1,inimigo.getOrientacaoGraus());
            } else {
                batch.draw(quadro, geo.xCanto(v.x()), geo.yCanto(v.y()), celula, celula);
            }
        }

        if (!(piscar > 0 && ((int)(piscar * 12)) % 2 == 0)) {
            float x = geo.xCentro(naveVisual.x()), y = geo.yCentro(naveVisual.y());
            // A chama faz parte do mesmo quadro da nave (15 quadros, apagada até máxima).
            int quadro = propulsao.atualizar(naveVisual.emMovimento(), delta);
            if (missao.getNave().isEvoluida() || primeiraEvolucaoVisual) {
                // Nave evoluida com colisao real de 3 x 3 celulas.
                float largura = 3f * celula;
                float altura = 3f * celula;
                float origemY = 1.5f * celula;
                batch.draw(recursos.quadro(Imagem.NAVE_PRIMEIRA_EVOLUCAO_PROPULSAO, quadro),
                        x - largura / 2f, y - origemY,
                        largura / 2f, origemY, largura, altura, 1f, 1f, orientacao);
            } else {
                // Nave básica mantém as proporções e o alinhamento aprovados.
                float altura = (128f / 48f) * celula;
                float origemY = (1.5f + 32f / 48f) * celula;
                batch.draw(recursos.quadro(Imagem.NAVE_BASICA_PROPULSAO, quadro),
                        x - celula / 2f, y - origemY,
                        celula / 2f, origemY, celula, altura, 1f, 1f, orientacao);
            }

        }

        for (EfeitosVisuais.Efeito e : efeitos.listar()) {
            batch.draw(recursos.quadro(e.imagem, e.quadro()),
                geo.xCanto(e.x), geo.yCanto(e.y), celula, celula);
        }
    }

    public MapaGeometria geometria() { return geo; }
}
