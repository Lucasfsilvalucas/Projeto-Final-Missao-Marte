package missaomarte;

import missaomarte.application.CriadorMissao;
import missaomarte.domain.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class ZonaSeguraPousoTest {
    @Test void geracaoNuncaColocaInimigosPertoDaBase() {
        for (Dificuldade dificuldade : Dificuldade.values()) {
            for (int semente = 0; semente < 80; semente++) {
                Missao missao = new CriadorMissao(new Random(semente)).criar(dificuldade, 9);
                for (Inimigo inimigo : missao.getInimigos())
                    assertFalse(Inimigo.naZonaProtegida(inimigo.getPosicao(), missao.getBase().getPosicao()));
            }
        }
    }

    @Test void movimentoNuncaEntraNaZonaDePouso() {
        Posicao base = new Posicao(0, 0);
        Posicao[] bordas = {new Posicao(-2, 0), new Posicao(2, 0),
                new Posicao(0, -2), new Posicao(0, 2),
                new Posicao(2, 2), new Posicao(-2, -2)};
        for (Posicao inicio : bordas) {
            for (int semente = 0; semente < 100; semente++) {
                Inimigo inimigo = new Inimigo(inicio);
                for (int passo = 0; passo < 100; passo++) {
                    inimigo.mover(new Random(semente + passo * 13L), 9, base);
                    assertFalse(Inimigo.naZonaProtegida(inimigo.getPosicao(), base));
                }
            }
        }
    }

    @Test void tentativaDeEntrarNaBaseEmpurraInimigoParaOposto() {
        Posicao base = new Posicao(0, 0);
        Inimigo inimigo = new Inimigo(new Posicao(2, 0));
        // Sorteia esquerda, que iria para (1,0), dentro da zona protegida.
        inimigo.mover(direcaoFixa(1), 9, base);
        assertEquals(new Posicao(3, 0), inimigo.getPosicao());
        // Continua andando ao inves de ficar preso na borda da zona.
        inimigo.mover(direcaoFixa(1), 9, base);
        assertEquals(new Posicao(2, 0), inimigo.getPosicao());
        inimigo.mover(direcaoFixa(1), 9, base);
        assertEquals(new Posicao(3, 0), inimigo.getPosicao());
    }

    @Test void tentativaDeEntrarNaBasePeloTopoTambemInverte() {
        Inimigo inimigo = new Inimigo(new Posicao(0, 2));
        inimigo.mover(direcaoFixa(3), 9, new Posicao(0, 0));
        assertEquals(new Posicao(0, 3), inimigo.getPosicao());
    }

    @Test void reboteNoLimiteContinuaFuncionando() {
        Inimigo inimigo = new Inimigo(new Posicao(9, 3));
        inimigo.mover(direcaoFixa(0), 9, new Posicao(0, 0));
        assertEquals(new Posicao(8, 3), inimigo.getPosicao());
    }

    private Random direcaoFixa(int direcao) {
        return new Random(1L) {
            @Override public int nextInt(int limite) {
                assertEquals(4, limite);
                return direcao;
            }
        };
    }

    @Test void missaoUsaRegraDeProtecaoNoTurno() {
        Nave nave = new Nave("Teste", 5);
        Inimigo inimigo = new Inimigo(new Posicao(2, 0));
        Missao missao = new Missao(nave, List.of(), List.of(), List.of(inimigo));
        for (int i = 0; i < 1000; i++) {
            missao.moverInimigos(new Random(i), 9);
            assertFalse(Inimigo.naZonaProtegida(inimigo.getPosicao(), missao.getBase().getPosicao()));
        }
    }
}
