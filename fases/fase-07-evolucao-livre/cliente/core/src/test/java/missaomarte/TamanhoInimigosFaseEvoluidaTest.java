package missaomarte;

import missaomarte.application.CriadorMissao;
import missaomarte.domain.*;
import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class TamanhoInimigosFaseEvoluidaTest {
    @Test void inimigoBasicoUmaCelulaEInimigoEvoluidoDuas() {
        Inimigo basico = new Inimigo(new Posicao(4, 4));
        InimigoEvoluido evoluido = new InimigoEvoluido(new Posicao(4, 4));
        assertEquals(List.of(new Posicao(4, 4)), basico.celulasOcupadas());
        assertEquals(List.of(new Posicao(4, 4), new Posicao(4, 5)), evoluido.celulasOcupadas());
    }

    @Test void geracaoNaoSobrepoeAsDuasCelulas() {
        for (int semente = 0; semente < 100; semente++) {
            Missao missao = new CriadorMissao(new Random(semente)).criarEvoluida(13);
            assertEquals(13, missao.getInimigos().size());
            assertEquals(3L, missao.entidadesVisiveis().stream().filter(InimigoEvoluido.class::isInstance).count());
            Set<Posicao> ocupadas = new HashSet<>(missao.getNave().celulasOcupadas());
            for (Passageiro passageiro : missao.getPassageiros()) assertTrue(ocupadas.add(passageiro.getPosicao()));
            for (Inimigo inimigo : missao.getInimigos()) {
                for (Posicao parte : inimigo.celulasOcupadas()) {
                    assertTrue(ocupadas.add(parte), "Entidades sobrepostas na geracao");
                    assertFalse(Inimigo.naZonaProtegida(parte, missao.getBase().getPosicao(), 2));
                }
            }
        }
    }

    @Test void colisaoComCaudaDestruirInimigo() {
        Nave nave = new Nave("A-2", 5, true);
        InimigoEvoluido inimigo = new InimigoEvoluido(new Posicao(0, -2));
        Missao missao = new Missao(nave, List.of(), List.of(), List.of(inimigo));
        assertTrue(missao.verificaColisao());
        assertEquals(1, missao.destruirPerigosEmContato().size());
        assertTrue(missao.getInimigos().isEmpty());
    }
}
