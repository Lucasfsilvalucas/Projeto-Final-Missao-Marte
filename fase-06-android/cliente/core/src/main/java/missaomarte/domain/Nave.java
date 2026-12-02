package missaomarte.domain;
import java.util.ArrayList;
import java.util.List;
public final class Nave implements EntidadeMapa {
    private final String id;
    private final int capacidade;
    private final boolean evoluida;
    private Posicao posicao = new Posicao(0, 0);
    private int direcaoX, direcaoY = -1;
    private int vidas = 3;
    private final List<Passageiro> aBordo = new ArrayList<>();
    public Nave(String id, int capacidade) { this(id, capacidade, false); }
    public Nave(String id, int capacidade, boolean evoluida) {
        if (capacidade < 1) throw new IllegalArgumentException("Capacidade invalida");
        this.id = id; this.capacidade = capacidade; this.evoluida = evoluida;
    }
    public boolean isEvoluida() { return evoluida; }
    public int getLarguraCelulas() { return evoluida ? 3 : 1; }
    public int getComprimentoCelulas() { return evoluida ? 3 : 2; }
    public List<Posicao> celulasOcupadas() {
        List<Posicao> celulas = new ArrayList<>();
        if (evoluida) {
            for (int y=-1; y<=1; y++) for (int x=-1; x<=1; x++)
                celulas.add(posicao.deslocar(x,y));
        } else {
            celulas.add(posicao); celulas.add(getCauda());
        }
        return List.copyOf(celulas);
    }
    public String getId() { return id; }
    @Override public Posicao getPosicao() { return posicao; }
    public Posicao getCauda() { return posicao.deslocar(-direcaoX, -direcaoY); }
    public boolean ocupa(Posicao lugar) { return celulasOcupadas().contains(lugar); }
    public int getVidas() { return vidas; }
    public int getCapacidade() { return capacidade; }
    public List<Passageiro> getPassageiros() { return List.copyOf(aBordo); }
    public boolean mover(int dx, int dy, int limite) {
        Posicao destino = posicao.deslocar(dx, dy);
        int margem = evoluida ? 1 : 0;
        if (Math.abs(destino.x()) + margem > limite || Math.abs(destino.y()) + margem > limite) return false;
        if (dx == 0 && dy == 0) return true;
        if (!evoluida) {
            Posicao cauda = destino.deslocar(-dx, -dy);
            if (Math.abs(cauda.x()) > limite || Math.abs(cauda.y()) > limite) return false;
        }
        posicao = destino;
        direcaoX = dx;
        direcaoY = dy;
        return true;
    }
    public boolean embarcar(Passageiro passageiro) {
        if (aBordo.size() >= capacidade) return false;
        aBordo.add(passageiro);
        return true;
    }
    public int desembarcar() { int quantidade = aBordo.size(); aBordo.clear(); return quantidade; }
    public void perderVida() { if (vidas > 0) vidas--; }
    @Override public char getSimbolo() { return '@'; }
    @Override public String getDescricao() { return "Nave"; }
}
