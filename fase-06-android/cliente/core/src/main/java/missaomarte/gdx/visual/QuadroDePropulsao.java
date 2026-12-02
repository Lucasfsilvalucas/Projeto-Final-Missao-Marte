package missaomarte.gdx.visual;

/** Aceleração visual progressiva: 0 = apagado; 14 = potência máxima.
 * Não altera movimento, pontuação ou regras do jogo. */
public final class QuadroDePropulsao {
    public static final int QUADROS = 15;
    private float intensidade;

    public int atualizar(boolean emMovimento, float delta) {
        float passo = Math.max(0f, Math.min(delta, 0.1f));
        if (emMovimento) intensidade = Math.min(1f, intensidade + passo / 0.16f);
        else intensidade = Math.max(0f, intensidade - passo / 0.20f);
        return quadroAtual();
    }

    public int quadroAtual() {
        return Math.min(QUADROS - 1, (int) (intensidade * (QUADROS - 1) + 0.0001f));
    }
}
