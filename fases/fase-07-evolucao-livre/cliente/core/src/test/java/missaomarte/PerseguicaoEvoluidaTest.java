package missaomarte;

import missaomarte.domain.*;
import missaomarte.application.*;
import java.util.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PerseguicaoEvoluidaTest {
    @Test void alertaPersisteQuandoJogadorSeAfastaUmQuadrante() {
        Nave nave = new Nave("A", 5, true);
        nave.mover(4, 0, 13);
        InimigoEvoluido inimigo = new InimigoEvoluido(new Posicao(8, 0));
        inimigo.definirRaioProtegido(2);
        Missao missao = new Missao(nave, List.of(new Astronauta("X", new Posicao(-9,-9))), List.of(), List.of(inimigo));
        Partida partida = new Partida(missao, Dificuldade.DIFICIL, 13, "teste", new Random(1), 100);
        partida.executar(Comando.DIREITA);
        partida.atualizarInimigos(.01f);
        partida.executar(Comando.ESQUERDA);
        for (int i=0; i<39; i++) partida.atualizarInimigos(.01f);
        assertEquals(new Posicao(8,0), inimigo.getPosicao());
        partida.atualizarInimigos(.01f);
        assertTrue(inimigo.isPerseguindo());
        assertEquals(7, inimigo.getPosicao().x());
        for (int i=0; i<32; i++) partida.atualizarInimigos(.01f);
        assertEquals(7, inimigo.getPosicao().x());
        partida.atualizarInimigos(.01f);
        assertEquals(6, inimigo.getPosicao().x());
        for (int i=0; i<40; i++) partida.atualizarInimigos(.01f);
        assertEquals(2, nave.getVidas());
        assertTrue(missao.getInimigos().isEmpty());
    }
    @Test void continuaPerseguindoMesmoForaDoRaioDeDeteccao() {
        Nave nave = new Nave("A",5,true);
        nave.mover(5,0,13);
        InimigoEvoluido inimigo = new InimigoEvoluido(new Posicao(8,0));
        Posicao base = new Posicao(0,0);
        inimigo.atualizarTransicao(nave,13,base,.01f);
        nave.mover(-4,0,13);
        inimigo.atualizarTransicao(nave,13,base,.5f);
        assertTrue(inimigo.isPerseguindo());
        assertEquals(new Posicao(7,0), inimigo.getPosicao());
        nave.mover(-4,0,13);
        inimigo.atualizarTransicao(nave,13,base,.325f);
        assertTrue(inimigo.isPerseguindo());
        assertEquals(new Posicao(6,0), inimigo.getPosicao());
    }
}
