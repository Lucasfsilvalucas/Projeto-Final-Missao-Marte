package missaomarte.gdx;
public class DialogTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  SequenciaDialogo s=new SequenciaDialogo(); s.avancarFala();check(s.etapa()==SequenciaDialogo.Etapa.ZOOM);s.atualizar(.5f);check(s.etapa()==SequenciaDialogo.Etapa.ZOOM);s.atualizar(.5f);check(s.etapa()==SequenciaDialogo.Etapa.PRIMEIRA_FALA);check(s.textoVisivel("abcdef").isEmpty());s.atualizar(1.5f);check(s.textoVisivel("abcdef").equals("abc"));s.avancarFala();check(s.etapa()==SequenciaDialogo.Etapa.SEGUNDA_FALA);check(s.tempo()==0);s.atualizar(3);check(s.textoVisivel("abcdef").equals("abcdef"));s.avancarFala();check(s.etapa()==SequenciaDialogo.Etapa.ESCOLHA);s.aceitar();check(s.etapa()==SequenciaDialogo.Etapa.TERCEIRA_FALA);check(s.tempo()==0);check(s.concluir());check(s.etapa()==SequenciaDialogo.Etapa.CONCLUIDA);check(!s.concluir());
  SequenciaDialogo n=new SequenciaDialogo();n.atualizar(1);n.avancarFala();n.avancarFala();check(!n.concluir());check(n.recusar());n.aceitar();n.avancarFala();n.atualizar(10);check(n.etapa()==SequenciaDialogo.Etapa.RECUSADA);check(!n.concluir());System.out.println("OK: SIM e NAO");
 }
}
