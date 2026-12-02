package missaomarte.application;
import missaomarte.domain.*;
import java.util.Objects;
import java.util.Optional;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
public final class Partida {
    public static final float INTERVALO_INIMIGOS = Inimigo.INTERVALO_PADRAO;
    private final Missao missao;
    private final Dificuldade dificuldade;
    private final int limite;
    private final Random random;
    private final String piloto;
    private final boolean evoluida;
    private final long inicio = System.nanoTime();
    private long fim = -1;
    private int pontos, movimentos;
    private boolean patrulhaAtiva;
    private float tempoPatrulha, tempoPatrulhaEvoluida;
    private EstadoPartida estado = EstadoPartida.EM_ANDAMENTO;
    public Partida(Missao missao, Dificuldade dificuldade, int limite, String piloto, Random random) {
        this(missao, dificuldade, limite, piloto, random, dificuldade.pontosIniciais());
    }
    public Partida(Missao missao, Dificuldade dificuldade, int limite, String piloto, Random random,
                   int pontosIniciais) {
        this.missao = Objects.requireNonNull(missao); this.dificuldade = dificuldade;
        this.limite = limite; this.piloto = piloto; this.random = Objects.requireNonNull(random);
        this.evoluida = missao.getNave().isEvoluida();
        if (evoluida && dificuldade != Dificuldade.DIFICIL)
            throw new IllegalArgumentException("A fase evoluida so pode ser acessada no dificil");
        this.pontos = pontosIniciais;
    }
    public boolean isEvoluida() { return evoluida; }
    public boolean podeAvancar() { return !evoluida && dificuldade == Dificuldade.DIFICIL && estado == EstadoPartida.VITORIA; }
    public Missao getMissao() { return missao; }
    public String getPiloto() { return piloto; }
    public Dificuldade getDificuldade() { return dificuldade; }
    public int getLimite() { return limite; }
    public int getPontos() { return pontos; }
    public int getMovimentos() { return movimentos; }
    public EstadoPartida getEstado() { return estado; }
    public long getTempoSegundos() { return ((fim < 0 ? System.nanoTime() : fim) - inicio) / 1_000_000_000L; }
    public ResultadoTurno executar(Comando comando) {
        if (estado != EstadoPartida.EM_ANDAMENTO) return new ResultadoTurno("Partida encerrada.", estado);
        if (comando == Comando.INVALIDO) return new ResultadoTurno("Comando inválido.", estado);
        if (comando == Comando.SAIR) {
            estado = EstadoPartida.ABORTADA; fim = System.nanoTime();
            return new ResultadoTurno("Missão abortada pelo piloto.", estado);
        }
        String mensagem = "";
        List<EventoTurno> eventos = new ArrayList<>();
        Nave nave = missao.getNave();
        if (comando == Comando.EMBARCAR) {
            Passageiro passageiro = missao.passageiroNaPosicao();
            if (passageiro == null) mensagem = "Nenhum passageiro nesta posição.";
            else if (missao.embarcar(passageiro)) {
                pontos += passageiro.getPontuacao();
                mensagem = passageiro.getNome() + " embarcado! +" + passageiro.getPontuacao() + " pontos.";
                eventos.add(EventoTurno.EMBARQUE);
            } else mensagem = "Nave cheia.";
        } else {
            int dx = 0, dy = 0;
            switch (comando) {
                case CIMA -> dy = -1; case BAIXO -> dy = 1;
                case ESQUERDA -> dx = -1; case DIREITA -> dx = 1;
                default -> throw new IllegalStateException("Comando inesperado");
            }
            boolean moveu = nave.mover(dx, dy, limite);
            movimentos++; pontos--;
            if (moveu) {
                eventos.add(EventoTurno.MOVIMENTO);
                patrulhaAtiva |= !nave.getPosicao().equals(missao.getBase().getPosicao());
                for (Passageiro passageiro : missao.embarcarPassageirosEmContato()) {
                    pontos += passageiro.getPontuacao();
                    eventos.add(EventoTurno.EMBARQUE);
                    mensagem += " " + passageiro.getNome() + " embarcado! +" + passageiro.getPontuacao() + " pontos.";
                }
            }
        }
        List<Posicao> impactos = missao.destruirPerigosEmContato();
        if (!impactos.isEmpty()) mensagem += registrarColisao(eventos);
        int entregues = missao.desembarcarNaBase();
        if (entregues > 0) { mensagem += " " + entregues + " passageiro(s) entregues na base."; eventos.add(EventoTurno.ENTREGA); }
        return concluirAcao(mensagem, eventos, impactos);
    }

    public Optional<ResultadoTurno> atualizarInimigos(float delta) {
        if (!patrulhaAtiva || estado != EstadoPartida.EM_ANDAMENTO) return Optional.empty();
        if(!missao.atualizarTransicoesInimigos(limite,delta)){
        tempoPatrulha += delta;
        tempoPatrulhaEvoluida += delta;
        boolean basicos = tempoPatrulha >= INTERVALO_INIMIGOS;
        boolean evoluidos = tempoPatrulhaEvoluida >= InimigoEvoluido.INTERVALO_EVOLUIDO;
        if (!basicos && !evoluidos) return Optional.empty();
        if (basicos) tempoPatrulha %= INTERVALO_INIMIGOS;
        if (evoluidos) tempoPatrulhaEvoluida %= InimigoEvoluido.INTERVALO_EVOLUIDO;
        boolean novoContato = missao.moverInimigos(random, limite,
            i -> i.intervaloMovimento() < INTERVALO_INIMIGOS ? evoluidos : basicos);
        if (!novoContato) return Optional.empty();
        }
        List<Posicao> impactos = missao.destruirPerigosEmContato();
        if (impactos.isEmpty()) return Optional.empty();
        List<EventoTurno> eventos = new ArrayList<>();
        String mensagem = registrarColisao(eventos);
        return Optional.of(concluirAcao(mensagem, eventos, impactos));
    }

    private String registrarColisao(List<EventoTurno> eventos) {
        missao.getNave().perderVida();
        pontos -= 5;
        eventos.add(EventoTurno.COLISAO);
        return " Colisão! -1 vida e -5 pontos.";
    }

    private ResultadoTurno concluirAcao(String mensagem, List<EventoTurno> eventos, List<Posicao> impactos) {
        if (missao.getNave().getVidas() <= 0 || pontos <= 0) {
            estado = EstadoPartida.DERROTA;
            mensagem += " GAME OVER.";
            eventos.add(EventoTurno.DERROTA);
        } else if (missao.venceu()) {
            estado = EstadoPartida.VITORIA;
            mensagem += " Missão cumprida!";
            eventos.add(EventoTurno.VITORIA);
        }
        if (estado != EstadoPartida.EM_ANDAMENTO && fim < 0) fim = System.nanoTime();
        return new ResultadoTurno(mensagem.strip(), estado, eventos, impactos);
    }
}
