package missaomarte.gdx;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class SequenciaDialogoTest {
    @Test void zoomDigitacaoEAvanco() {
        SequenciaDialogo s = new SequenciaDialogo();
        s.avancarFala();
        s.atualizar(.5f);
        assertEquals(SequenciaDialogo.Etapa.ZOOM, s.etapa());
        s.atualizar(.5f);
        assertEquals(SequenciaDialogo.Etapa.PRIMEIRA_FALA, s.etapa());
        assertEquals("", s.textoVisivel("abcdef"));
        s.atualizar(1.5f);
        assertEquals("abc", s.textoVisivel("abcdef"));
        s.avancarFala();
        assertEquals(SequenciaDialogo.Etapa.SEGUNDA_FALA, s.etapa());
        assertEquals("", s.textoVisivel("abcdef"));
        s.atualizar(3f);
        assertEquals("abcdef", s.textoVisivel("abcdef"));
        s.avancarFala();
        assertEquals(SequenciaDialogo.Etapa.ESCOLHA, s.etapa());
        s.aceitar();
        assertEquals(SequenciaDialogo.Etapa.TERCEIRA_FALA, s.etapa());
        assertEquals("", s.textoVisivel("abcdef"));
    }
    @Test void recusaImpedeAvancoMesmoComEnterPosterior() {
        SequenciaDialogo s = new SequenciaDialogo();
        s.atualizar(1f); s.avancarFala(); s.avancarFala();
        assertFalse(s.concluir());
        assertTrue(s.recusar());
        s.aceitar(); s.avancarFala(); s.atualizar(10f);
        assertEquals(SequenciaDialogo.Etapa.RECUSADA, s.etapa());
        assertFalse(s.concluir());
    }
    @Test void aceiteExplicitoPermiteConcluirUmaVez() {
        SequenciaDialogo s = new SequenciaDialogo();
        s.atualizar(1f); s.avancarFala(); s.avancarFala();
        assertFalse(s.concluir());
        s.aceitar();
        assertTrue(s.concluir());
        assertFalse(s.concluir());
    }
}
