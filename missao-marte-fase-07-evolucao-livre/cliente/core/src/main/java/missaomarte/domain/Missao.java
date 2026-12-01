package missaomarte.domain;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public final class Missao {
    private final Base base = new Base();
    private final Nave nave;
    private final List<Passageiro> passageiros = new ArrayList<>();
    private final List<Asteroide> asteroides = new ArrayList<>();
    private final List<Inimigo> inimigos = new ArrayList<>();
    private final int totalPassageiros;
    private int entregues = 0;
    public Missao(Nave nave, List<Passageiro> passageiros, List<Asteroide> asteroides, List<Inimigo> inimigos) {
        this.nave = nave; this.passageiros.addAll(passageiros); this.asteroides.addAll(asteroides);
        this.inimigos.addAll(inimigos); this.totalPassageiros = passageiros.size();
    }
    public Nave getNave() { return nave; }
    public Base getBase() { return base; }
    public List<Passageiro> getPassageiros() { return List.copyOf(passageiros); }
    public List<Asteroide> getAsteroides() { return List.copyOf(asteroides); }
    public List<Inimigo> getInimigos() { return List.copyOf(inimigos); }
    public int getEntregues() { return entregues; }
    public int getTotalPassageiros() { return totalPassageiros; }
    public boolean indicadoresConsistentes() {
        return nave.getPassageiros().size() + entregues + passageiros.size() == totalPassageiros;
    }
    public Passageiro passageiroNaPosicao() {
        return passageiros.stream().filter(p -> p.getPosicao().equals(nave.getPosicao())).findFirst().orElse(null);
    }
    public boolean embarcar(Passageiro passageiro) {
        if (passageiro == null || !passageiros.contains(passageiro) || !nave.embarcar(passageiro)) return false;
        passageiros.remove(passageiro);
        return true;
    }
    /**
     * Embarca automaticamente passageiros que tocam qualquer celula da nave.
     * Passageiros sem vaga permanecem no mapa para serem resgatados depois.
     */
    public List<Passageiro> embarcarPassageirosEmContato() {
        List<Passageiro> embarcados = new ArrayList<>();
        for (Passageiro passageiro : new ArrayList<>(passageiros)) {
            if (!nave.ocupa(passageiro.getPosicao())) continue;
            if (!embarcar(passageiro)) break; // capacidade atingida
            embarcados.add(passageiro);
        }
        return List.copyOf(embarcados);
    }
    public int desembarcarNaBase() {
        if (!nave.getPosicao().equals(base.getPosicao())) return 0;
        int numero = nave.desembarcar(); entregues += numero;
        return numero;
    }
    public boolean venceu() { return entregues == totalPassageiros; }
    public boolean atualizarTransicoesInimigos(int limite, float delta) {
        boolean colisao = false;
        for (Inimigo inimigo : inimigos) {
            boolean tocavaAntes = inimigo.celulasOcupadas().stream().anyMatch(nave::ocupa);
            inimigo.atualizarTransicao(nave, limite, base.getPosicao(), delta);
            colisao |= !tocavaAntes && inimigo.celulasOcupadas().stream().anyMatch(nave::ocupa);
        }
        return colisao;
    }
    public boolean moverInimigos(Random random, int limite) {
        return moverInimigos(random, limite, i -> true);
    }
    public boolean moverInimigos(Random random, int limite, java.util.function.Predicate<Inimigo> selecionado) {
        boolean colisao = false;
        for (Inimigo inimigo : inimigos) {
            if (!selecionado.test(inimigo)) continue;
            boolean tocavaAntes = inimigo.celulasOcupadas().stream().anyMatch(nave::ocupa);
            inimigo.executarPatrulha(random, limite, base.getPosicao(), nave);
            if (!tocavaAntes && inimigo.celulasOcupadas().stream().anyMatch(nave::ocupa)) {
                colisao = true;
            }
        }
        return colisao;
    }
    /**
     * Remove imediatamente todos os perigos ocupados pela nave.
     * Cada posicao retornada corresponde a uma explosao visual.
     * Uma unica verificacao de impacto provoca somente uma penalidade.
     */
    public List<Posicao> destruirPerigosEmContato() {
        List<Posicao> impactos = new ArrayList<>();
        asteroides.removeIf(a -> {
            if (!nave.ocupa(a.getPosicao())) return false;
            impactos.add(a.getPosicao());
            return true;
        });
        inimigos.removeIf(i -> {
            if (i.celulasOcupadas().stream().noneMatch(nave::ocupa)) return false;
            impactos.add(i.getPosicao());
            return true;
        });
        return List.copyOf(impactos);
    }

    public boolean verificaColisao() {
        return asteroides.stream().anyMatch(a -> nave.ocupa(a.getPosicao()))
            || inimigos.stream().anyMatch(i -> i.celulasOcupadas().stream().anyMatch(nave::ocupa));
    }
    public List<EntidadeMapa> entidadesVisiveis() {
        List<EntidadeMapa> todas = new ArrayList<>();
        todas.add(base); todas.addAll(passageiros); todas.addAll(asteroides);
        todas.addAll(inimigos); todas.add(nave);
        return List.copyOf(todas);
    }
}
