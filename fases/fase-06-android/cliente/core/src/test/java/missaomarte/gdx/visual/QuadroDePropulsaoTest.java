package missaomarte.gdx.visual;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class QuadroDePropulsaoTest {
    @Test void acendeProgressivamenteEApagaQuandoPara() {
        QuadroDePropulsao p = new QuadroDePropulsao();
        assertEquals(0, p.quadroAtual());
        int anterior = 0;
        for (int n=0; n<20; n++) {
            int atual = p.atualizar(true, .01f);
            assertTrue(atual >= anterior && atual <= 14);
            anterior = atual;
        }
        assertEquals(14, p.quadroAtual());
        for (int n=0;n<25;n++) p.atualizar(false, .01f);
        assertEquals(0, p.quadroAtual());
    }
    @Test void deltaNegativoNaoAlteraAnimacao() {
        QuadroDePropulsao p = new QuadroDePropulsao();
        assertEquals(0,p.atualizar(true,-1f));
        assertEquals(0,p.atualizar(false,-1f));
    }
}
