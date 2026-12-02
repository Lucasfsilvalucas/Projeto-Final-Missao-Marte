package missaomarte;

import java.util.List;
import java.util.Random;
import missaomarte.application.*;
import missaomarte.domain.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class EmbarqueAutomaticoTest {
    private Partida partida(int capacidade, Passageiro... passageiros) {
        var missao = new Missao(new Nave("Teste", capacidade), List.of(passageiros), List.of(), List.of());
        return new Partida(missao, Dificuldade.DIFICIL, 9, "Piloto", new Random(0));
    }

    @Test void embarcaAoTocarCabecaSemApertarE() {
        var p = partida(5, new Professor("P", new Posicao(1, 0)));
        var resultado = p.executar(Comando.DIREITA);
        assertTrue(resultado.eventos().contains(EventoTurno.EMBARQUE));
        assertEquals(1, p.getMissao().getNave().getPassageiros().size());
        assertTrue(p.getMissao().getPassageiros().isEmpty());
        assertEquals(45 - 1 + 40, p.getPontos());
    }

    @Test void embarcaAoTocarCaudaDaNave() {
        var p = partida(5, new Professor("Cauda", new Posicao(0, 0)));
        var resultado = p.executar(Comando.DIREITA);
        assertTrue(resultado.eventos().contains(EventoTurno.EMBARQUE));
        assertEquals(1, p.getMissao().getNave().getPassageiros().size());
        assertTrue(p.getMissao().getPassageiros().isEmpty());
    }

    @Test void embarcaDoisPassageirosEmCelulasDistintasNoMesmoMovimento() {
        var p = partida(5, new Professor("Cabeca", new Posicao(1, 0)),
            new Professor("Cauda", new Posicao(0, 0)));
        var resultado = p.executar(Comando.DIREITA);
        assertEquals(2, resultado.eventos().stream().filter(e -> e == EventoTurno.EMBARQUE).count());
        assertEquals(2, p.getMissao().getNave().getPassageiros().size());
        assertTrue(p.getMissao().getPassageiros().isEmpty());
        assertTrue(p.getMissao().indicadoresConsistentes());
    }

    @Test void respeitaCapacidadeSemSumirOuPontuarNovamente() {
        var p = partida(1, new Professor("Primeiro", new Posicao(1, 0)),
            new Professor("Segundo", new Posicao(0, 0)));
        p.executar(Comando.DIREITA);
        assertEquals(1, p.getMissao().getNave().getPassageiros().size());
        assertEquals(1, p.getMissao().getPassageiros().size());
        assertEquals(84, p.getPontos());
        p.executar(Comando.DIREITA);
        assertEquals(1, p.getMissao().getNave().getPassageiros().size());
        assertEquals(1, p.getMissao().getPassageiros().size());
        assertEquals(83, p.getPontos());
        assertTrue(p.getMissao().indicadoresConsistentes());
    }

    @Test void semMovimentoNaoHaEmbarqueAdicional() {
        var p = partida(5, new Professor("Distante", new Posicao(2, 0)));
        p.executar(Comando.DIREITA);
        assertEquals(1, p.getMissao().getPassageiros().size());
        assertFalse(p.executar(Comando.EMBARCAR).eventos().contains(EventoTurno.EMBARQUE));
    }
}
