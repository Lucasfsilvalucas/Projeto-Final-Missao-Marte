package missaomarte.domain;
import java.util.List;
import java.util.Random;
public final class InimigoEvoluido extends Inimigo {
    public static final float INTERVALO_EVOLUIDO = INTERVALO_PADRAO / 2f;
    @Override public float intervaloMovimento() { return INTERVALO_EVOLUIDO; }
    private enum Estado { PATRULHA, ALERTA, PERSEGUICAO }
    private static final int RAIO_DETECCAO = 2;
    private static final float ATRASO_ALERTA = 0.4f;
    private Estado estado = Estado.PATRULHA;
    private float restante;
    public InimigoEvoluido(Posicao posicao) { super(posicao); }
    public boolean atualizarEstadoPerseguicao(Nave nave) {
        int distancia = distanciaAte(nave);
        if (estado == Estado.PATRULHA && distancia <= RAIO_DETECCAO) {
            estado = Estado.ALERTA;
            restante = ATRASO_ALERTA;
        }
        return isPerseguindo();
    }
    @Override public void executarPatrulha(Random random, int limite, Posicao base, Nave nave) {
        atualizarEstadoPerseguicao(nave);
        if (estado == Estado.PATRULHA) super.mover(random, limite, base);
    }
    @Override public void atualizarTransicao(Nave nave, int limite, Posicao base, float delta) {
        Estado anterior = estado;
        atualizarEstadoPerseguicao(nave);
        if (estado == Estado.PATRULHA || anterior == Estado.PATRULHA) return;
        restante -= Math.max(0f, delta);
        if (restante > 0.000001f) return;
        estado = Estado.PERSEGUICAO;
        super.perseguir(nave, limite, base);
        // O relógio da perseguição é independente do relógio global de patrulha.
        restante = intervaloMovimento();
    }
    @Override public void mover(Random random, int limite, Posicao base) {
        if (estado == Estado.PATRULHA) super.mover(random, limite, base);
    }
    public boolean isPerseguindo() { return estado == Estado.PERSEGUICAO; }
    @Override protected List<Posicao> celulasNaPosicao(Posicao p, int orientacao) {
        Posicao segunda = switch (orientacao) { case -90 -> p.deslocar(-1,0); case 90 -> p.deslocar(1,0); case 180 -> p.deslocar(0,-1); default -> p.deslocar(0,1); };
        return List.of(p, segunda);
    }
    @Override public List<Posicao> celulasOcupadas() { return celulasNaPosicao(getPosicao()); }
    @Override public char getSimbolo() { return 'Z'; }
    @Override public String getDescricao() { return "Inimigo evoluido"; }
}
