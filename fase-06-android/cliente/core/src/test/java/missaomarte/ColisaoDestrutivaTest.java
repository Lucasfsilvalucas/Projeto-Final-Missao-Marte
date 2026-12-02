package missaomarte;

import missaomarte.application.*;
import missaomarte.domain.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

public class ColisaoDestrutivaTest {

    private Partida partida(List<Asteroide> asteroides,
                            List<Inimigo> inimigos,
                            Random rng) {
        Missao m = new Missao(
            new Nave("Teste", 5),
            List.of(new Professor("Resgate", new Posicao(4,4))),
            asteroides,
            inimigos
        );

        return new Partida(m, Dificuldade.FACIL, 6, "Piloto", rng);
    }

    @Test
    void asteroideDesapareceEnaoCausaDanoRepetido() {
        Partida p = partida(
            List.of(new Asteroide(new Posicao(0,-1))),
            List.of(),
            new Random(1)
        );

        ResultadoTurno primeiro = p.executar(Comando.CIMA);

        assertEquals(2, p.getMissao().getNave().getVidas());
        assertEquals(List.of(new Posicao(0,-1)), primeiro.impactos());
        assertTrue(primeiro.eventos().contains(EventoTurno.COLISAO));
        assertTrue(p.getMissao().getAsteroides().isEmpty());

        int pontos = p.getPontos();

        ResultadoTurno segundo = p.executar(Comando.EMBARCAR);

        assertEquals(2, p.getMissao().getNave().getVidas());
        assertEquals(pontos, p.getPontos());
        assertTrue(segundo.impactos().isEmpty());
    }

    @Test
    void variosObstaculosNoMesmoContatoCausamUmDanoEVariasExplosoes() {
        Posicao local = new Posicao(0,-1);

        Partida p = partida(
            List.of(new Asteroide(local)),
            List.of(new Inimigo(local)),
            new Random(1)
        );

        ResultadoTurno resultado = p.executar(Comando.CIMA);

        assertEquals(2, p.getMissao().getNave().getVidas());
        assertEquals(2, resultado.impactos().size());
        assertTrue(p.getMissao().getAsteroides().isEmpty());
        assertTrue(p.getMissao().getInimigos().isEmpty());
        assertFalse(p.getMissao().verificaColisao());
    }

    @Test
    void inimigoQueAvancaContraNaveTambemDesaparece() {
        Random rng = new Random(1) {
            @Override
            public int nextInt(int bound) {
                return 1;
            }
        };

        Partida p = partida(
            List.of(),
            List.of(new Inimigo(new Posicao(1,-3))),
            rng
        );

        // Movimenta o jogador para fora da zona protegida.
        p.executar(Comando.CIMA);
        p.executar(Comando.CIMA);
        p.executar(Comando.CIMA);

        assertEquals(
            new Posicao(0,-3),
            p.getMissao().getNave().getPosicao()
        );

        Optional<ResultadoTurno> colisao =
            p.atualizarInimigos(Partida.INTERVALO_INIMIGOS + .01f);

        assertTrue(colisao.isPresent());
        assertEquals(2, p.getMissao().getNave().getVidas());
        assertTrue(p.getMissao().getInimigos().isEmpty());
        assertEquals(List.of(new Posicao(0,-3)), colisao.get().impactos());
    }
}