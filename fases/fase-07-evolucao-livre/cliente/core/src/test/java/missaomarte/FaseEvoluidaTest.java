package missaomarte;

import missaomarte.application.*;
import missaomarte.domain.*;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Random;
import static org.junit.jupiter.api.Assertions.*;

class FaseEvoluidaTest {
    @Test void novaFaseTemInimigosESemAsteroides() {
        for (int semente=0; semente<30; semente++) {
            Missao missao = new CriadorMissao(new Random(semente)).criarEvoluida(9);
            assertTrue(missao.getAsteroides().isEmpty());
            assertEquals(13, missao.getInimigos().size());
            assertEquals(10, missao.getInimigos().stream().filter(i -> !(i instanceof InimigoEvoluido)).count());
            assertEquals(3, missao.getInimigos().stream().filter(i -> i instanceof InimigoEvoluido).count());
            assertEquals(16, missao.getPassageiros().size());
            assertEquals(2, missao.getPassageiros().stream().filter(p -> p instanceof Professor).count());
            assertEquals(7, missao.getPassageiros().stream().filter(p -> p instanceof Engenheiro).count());
            assertEquals(7, missao.getPassageiros().stream().filter(p -> p instanceof Astronauta).count());
            assertEquals(16, missao.getTotalPassageiros());
            assertEquals(9, missao.getNave().celulasOcupadas().size());
            for (Inimigo i:missao.getInimigos())
                assertFalse(Inimigo.naZonaProtegida(i.getPosicao(), missao.getBase().getPosicao(), 2));
        }
    }
    @Test void naveEvoluidaOcupaTresPorTresEChecaBordas() {
        Nave nave = new Nave("A-2", 5, true);
        assertEquals(3, nave.getLarguraCelulas());
        assertEquals(3, nave.getComprimentoCelulas());
        assertTrue(nave.ocupa(new Posicao(-1,-1)));
        assertTrue(nave.ocupa(new Posicao(1,1)));
        assertFalse(nave.ocupa(new Posicao(2,0)));
        for (int i=0; i<8; i++) assertTrue(nave.mover(1,0,9));
        assertFalse(nave.mover(1,0,9));
    }
    @Test void dificilDesbloqueiaApenasNaVitoria() {
        Missao jaCumprida = new Missao(new Nave("A-1",5),List.of(),List.of(),List.of());
        Partida dificil = new Partida(jaCumprida,Dificuldade.DIFICIL,9,"Piloto",new Random(1));
        assertFalse(dificil.podeAvancar());
        dificil.executar(Comando.CIMA);
        assertTrue(dificil.podeAvancar());
        Partida facil = new Partida(new Missao(new Nave("A-1",5),List.of(),List.of(),List.of()),
                Dificuldade.FACIL,9,"Piloto",new Random(1));
        facil.executar(Comando.CIMA);
        assertFalse(facil.podeAvancar());
    }
    @Test void faseEvoluidaRecusaDificuldadeErradaEPreservaPontuacao() {
        Missao missao = new CriadorMissao(new Random(4)).criarEvoluida(9);
        assertThrows(IllegalArgumentException.class,
                () -> new Partida(missao,Dificuldade.MEDIO,9,"Piloto",new Random(4),200));
        Partida evoluida = new Partida(missao,Dificuldade.DIFICIL,9,"Piloto",new Random(4),200);
        assertTrue(evoluida.isEvoluida());
        assertEquals(200,evoluida.getPontos());
    }
    @Test void embarquePelaAsaEvoluida() {
        Nave nave=new Nave("A-2",5,true);
        Passageiro p=new Professor("Asa",new Posicao(1,1));
        Missao m=new Missao(nave,List.of(p),List.of(),List.of());
        assertEquals(1,m.embarcarPassageirosEmContato().size());
        assertTrue(m.getPassageiros().isEmpty());
    }
}
