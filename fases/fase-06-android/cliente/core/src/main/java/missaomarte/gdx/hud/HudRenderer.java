package missaomarte.gdx.hud;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import missaomarte.application.Partida;
import missaomarte.gdx.recursos.Imagem;
import missaomarte.gdx.recursos.Recursos;

/** Indicadores de vidas e pontos, no estilo visual da escolha de fase. */
public final class HudRenderer {
    private static final Color OURO = Color.valueOf("F4C84D");
    private static final Color PRETO = Color.valueOf("101013");
    private static final int VIDAS_MAX = 3;
    private final Recursos recursos;
    private final GlyphLayout layout = new GlyphLayout();

    public HudRenderer(Recursos recursos) { this.recursos = recursos; }

    private void painel(ShapeRenderer formas, float x, float y, float w, float h) {
        formas.setColor(OURO);
        formas.rect(x, y, w, h);
        formas.setColor(PRETO);
        formas.rect(x+2, y+2, w-4, h-4);
        // Cantos reforçados, como na caixa de escolha da próxima fase.
        formas.setColor(OURO);
        for (int i=0; i<2; i++) {
            float xx = i==0 ? x+5 : x+w-17;
            float xv = i==0 ? x+5 : x+w-8;
            formas.rect(xx, y+h-8, 12, 3);
            formas.rect(xx, y+5, 12, 3);
            formas.rect(xv, y+h-17, 3, 12);
            formas.rect(xv, y+5, 3, 12);
        }
    }

    public void desenhar(ShapeRenderer formas, SpriteBatch batch, BitmapFont fonte,
                        Partida partida, String mensagem, boolean mudo) {
        int vidas = partida.getMissao().getNave().getVidas();
        String pontos = "Pontos: " + partida.getPontos();
        layout.setText(fonte, pontos, OURO, 0, com.badlogic.gdx.utils.Align.left, false);
        float larguraPontos = Math.max(126, layout.width + 34);
        float xPontos = 792 - larguraPontos;
        formas.begin(ShapeRenderer.ShapeType.Filled);
        painel(formas, 8, 550, 116, 42);
        painel(formas, xPontos, 550, larguraPontos, 42);
        formas.end();

        Color corAnterior = new Color(fonte.getColor());
        Color corBatch = new Color(batch.getColor());
        batch.begin();
        batch.setColor(Color.WHITE);
        for (int i=0; i<VIDAS_MAX; i++) {
            batch.draw(recursos.quadro(i<vidas ? Imagem.VIDA_CHEIA : Imagem.VIDA_VAZIA),
                    24+i*30, 559, 24, 24);
        }
        fonte.setColor(OURO);
        fonte.draw(batch, layout, xPontos+(larguraPontos-layout.width)/2,
                571+layout.height/2);
        fonte.setColor(corAnterior);
        batch.setColor(corBatch);
        batch.end();
    }
}
