package missaomarte;
import java.util.*;
import missaomarte.application.*;
import missaomarte.domain.*;
public class Regression {
 public static void main(String[] args) {
  for(int seed=0;seed<100;seed++) {
   for(boolean evoluida:new boolean[]{false,true}) {
    Random r=new Random(seed); int limite=evoluida?13:9;
    CriadorMissao c=new CriadorMissao(r); Missao m=evoluida?c.criarEvoluida(limite):c.criar(Dificuldade.DIFICIL,limite);
    Partida p=new Partida(m,Dificuldade.DIFICIL,limite,"Teste",r,10000);
    Random input=new Random(seed+1000);
    Comando[] comandos={Comando.CIMA,Comando.BAIXO,Comando.ESQUERDA,Comando.DIREITA,Comando.EMBARCAR};
    for(int i=0;i<300;i++) {
     if(i%5==0)p.executar(comandos[input.nextInt(comandos.length)]);
     p.atualizarInimigos(.1f);
     for(Inimigo inimigo:m.getInimigos())for(Posicao cell:inimigo.celulasOcupadas())if(Inimigo.naZonaProtegida(cell,m.getBase().getPosicao(),evoluida?2:1))throw new AssertionError("zona segura");
     if(!m.indicadoresConsistentes())throw new AssertionError("passageiros");
     System.out.println(seed+" "+evoluida+" "+i+" "+p.getEstado()+" "+p.getPontos()+" "+m.getNave().getVidas()+" "+m.getNave().getPosicao()+" "+m.getEntregues()+" "+m.getInimigos().stream().map(a->a.getPosicao()+":"+a.getOrientacaoGraus()).toList());
    }
   }
  }
 }
}
