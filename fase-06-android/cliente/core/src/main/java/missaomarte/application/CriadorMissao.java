package missaomarte.application;
import missaomarte.domain.*;
import java.util.*;
public final class CriadorMissao {
    private final Random random;
    public CriadorMissao(Random random) { this.random = Objects.requireNonNull(random); }
    public Missao criar(Dificuldade dificuldade, int limite) {
        int ocupacoes = dificuldade.quantidadePassageiros() + dificuldade.quantidadeAsteroides() + dificuldade.quantidadeInimigos();
        int celulasDisponiveis = (limite * 2 + 1) * (limite * 2 + 1) - 2;
        if (limite < 1 || ocupacoes > celulasDisponiveis)
            throw new IllegalArgumentException("Mapa pequeno demais para essa dificuldade");
        Set<Posicao> ocupadas = new HashSet<>();
        Nave nave = new Nave("A-1", 5);
        ocupadas.add(nave.getPosicao());
        ocupadas.add(nave.getCauda());
        List<Passageiro> passageiros = new ArrayList<>();
        List<Asteroide> asteroides = new ArrayList<>();
        List<Inimigo> inimigos = new ArrayList<>();
        passageiros.add(new Professor("Dr. Silva", livre(limite, ocupadas)));
        for (String nome : List.of("Eng. Rosa", "Eng. Carlos", "Eng. Ana", "Eng. Bruno", "Eng. Lima")) {
            passageiros.add(new Engenheiro(nome, livre(limite, ocupadas)));
        }
        for (String nome : List.of("Ast. Maria", "Ast. Clara", "Ast. Pedro", "Ast. Rafael")) {
            passageiros.add(new Astronauta(nome, livre(limite, ocupadas)));
        }
        for (int i = 0; i < dificuldade.quantidadeAsteroides(); i++) asteroides.add(new Asteroide(livre(limite, ocupadas)));
        // Sorteio apenas entre casas livres fora do entorno da base. A lista
        // finita evita loops infinitos quando o mapa nao comporta inimigos.
        List<Posicao> locaisInimigos = new ArrayList<>();
        Posicao posicaoBase = new Posicao(0, 0);
        for (int y = -limite; y <= limite; y++) {
            for (int x = -limite; x <= limite; x++) {
                Posicao p = new Posicao(x, y);
                if (!ocupadas.contains(p) && !Inimigo.naZonaProtegida(p, posicaoBase))
                    locaisInimigos.add(p);
            }
        }
        if (locaisInimigos.size() < dificuldade.quantidadeInimigos())
            throw new IllegalArgumentException("Mapa sem espaco para inimigos fora da zona de pouso");
        for (int i = 0; i < dificuldade.quantidadeInimigos(); i++) {
            Posicao p = locaisInimigos.remove(random.nextInt(locaisInimigos.size()));
            ocupadas.add(p);
            inimigos.add(new Inimigo(p));
        }
        return new Missao(nave, passageiros, asteroides, inimigos);
    }
    /** Fase evoluida: nave 3x3, 16 passageiros (2 professores, 7 engenheiros,
     * 7 astronautas), 10 inimigos comuns, 3 evoluidos e nenhum asteroide. */
    public Missao criarEvoluida(int limite) {
        if (limite < 4) throw new IllegalArgumentException("Mapa pequeno para a nave evoluida");
        Set<Posicao> ocupadas = new HashSet<>();
        Nave nave = new Nave("A-2", 5, true);
        ocupadas.addAll(nave.celulasOcupadas());
        List<Passageiro> passageiros = new ArrayList<>();
        for (String nome : List.of("Dr. Silva", "Dra. Costa"))
            passageiros.add(new Professor(nome, livre(limite, ocupadas)));
        for (String nome : List.of("Eng. Rosa", "Eng. Carlos", "Eng. Ana", "Eng. Bruno", "Eng. Lima", "Eng. Paula", "Eng. Marcos"))
            passageiros.add(new Engenheiro(nome, livre(limite, ocupadas)));
        for (String nome : List.of("Ast. Maria", "Ast. Clara", "Ast. Pedro", "Ast. Rafael", "Ast. Julia", "Ast. Leo", "Ast. Sofia"))
            passageiros.add(new Astronauta(nome, livre(limite, ocupadas)));
        List<Posicao> candidatos = new ArrayList<>();
        Posicao base = new Posicao(0,0);
        for (int y=-limite; y<=limite; y++) for (int x=-limite; x<=limite; x++) {
            Posicao p = new Posicao(x,y);
            // Nenhum inimigo deve invadir o entorno da base, mesmo com a nave maior.
            if (!ocupadas.contains(p) && !Inimigo.naZonaProtegida(p,base,2)) candidatos.add(p);
        }
        if (candidatos.size() < 13) throw new IllegalArgumentException("Mapa pequeno para 13 inimigos");
        List<Inimigo> inimigos = new ArrayList<>();
        for (int i=0; i<13; i++) {
            boolean evoluido = i >= 10;
            List<Posicao> validos = new ArrayList<>();
            for (Posicao p : candidatos) {
                Posicao cauda = p.deslocar(0,1);
                if (!evoluido || (Math.abs(cauda.y()) <= limite
                        && !ocupadas.contains(cauda)
                        && !Inimigo.naZonaProtegida(cauda,base,2)
                        && candidatos.contains(cauda))) validos.add(p);
            }
            if (validos.isEmpty()) throw new IllegalArgumentException("Mapa sem espaco para inimigos evoluidos");
            Posicao p = validos.get(random.nextInt(validos.size()));
            Inimigo inimigo = evoluido ? new InimigoEvoluido(p) : new Inimigo(p);
            inimigo.definirRaioProtegido(2);
            for (Posicao parte : inimigo.celulasOcupadas()) {
                ocupadas.add(parte);
                candidatos.remove(parte);
            }
            inimigos.add(inimigo);
        }
        return new Missao(nave, passageiros, List.of(), inimigos);
    }
    private Posicao livre(int limite, Set<Posicao> ocupadas) {
        Posicao p;
        do { p = new Posicao(random.nextInt(2 * limite + 1) - limite, random.nextInt(2 * limite + 1) - limite); }
        while (!ocupadas.add(p));
        return p;
    }
}
