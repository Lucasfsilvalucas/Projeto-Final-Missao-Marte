package missaomarte.gdx;
import com.badlogic.gdx.*;import com.badlogic.gdx.graphics.*;import com.badlogic.gdx.graphics.g2d.*;import com.badlogic.gdx.graphics.glutils.ShapeRenderer;import com.badlogic.gdx.math.*;import com.badlogic.gdx.scenes.scene2d.utils.ScissorStack;import com.badlogic.gdx.utils.Align;import missaomarte.gdx.visual.*;import missaomarte.domain.*;
final class DialogoFase {
 static final String[] FALAS={"Bom trabalho, capitão. Você e sua tripulação me resgataram dos confins do espaço.","Mas ainda há muitos viajantes do espaço que precisam ser resgatados. Você conseguiria ajudá-los?","Muito bem, capitão, deixe comigo. Eu sei o caminho."};
 static final Color BORDA=Color.valueOf("171D35"), OURO=Color.valueOf("F4C84D"), PRETO=Color.valueOf("101013");
 private final SequenciaDialogo fluxo = new SequenciaDialogo(); final MundoRenderer mundo; final EfeitosVisuais efeitos=new EfeitosVisuais(); final Texture professor; final Matrix4 matriz=new Matrix4(); final Rectangle recorte=new Rectangle();
 DialogoFase(GameScreen t){mundo=new MundoRenderer(t.game.recursos,t.partida.getLimite());professor=new Texture(Gdx.files.classpath("dialogo/professor.png"));professor.setFilter(Texture.TextureFilter.Nearest,Texture.TextureFilter.Nearest);}
 static DialogoFase obter(GameScreen t){if(t.dialogo==null)t.dialogo=new DialogoFase(t);return t.dialogo;}
 static void limpar(GameScreen t){if(t.dialogo!=null){t.dialogo.professor.dispose();t.dialogo=null;}}
 static boolean render(GameScreen t,float dt){if(!t.aguardaEscolha())return false;DialogoFase d=obter(t);d.desenhar(t,dt);return true;}
 void desenhar(GameScreen t,float dt){MissaoMarteGame g=t.game; fluxo.atualizar(dt);
 float p=fluxo.etapa()==SequenciaDialogo.Etapa.ZOOM?Math.min(1,fluxo.tempo()):1; p=p*p*(3-2*p);float z=1+.5f*p;Posicao pos=t.partida.getMissao().getNave().getPosicao();MapaGeometria geo=mundo.geometria();float x=geo.xCentro(pos.x()),y=geo.yCentro(pos.y());float cx=x+(400-x)*p,cy=y+(270-y)*p;
 g.viewport.calculateScissors(g.batch.getTransformMatrix(),new Rectangle(100,0,600,600),recorte);if(ScissorStack.pushScissors(recorte)){g.batch.setTransformMatrix(matriz.idt().translate(cx,cy,0).scale(z,z,1).translate(-x,-y,0));g.batch.begin();mundo.desenhar(g.batch,t.partida.getMissao(),0,t.orientacao,0,efeitos);g.batch.end();g.batch.setTransformMatrix(matriz.idt());ScissorStack.popScissors();}
 if(fluxo.etapa()==SequenciaDialogo.Etapa.ZOOM)return; if(fluxo.etapa()==SequenciaDialogo.Etapa.ESCOLHA){escolha(t);return;}
 ShapeRenderer s=g.shapes;s.begin(ShapeRenderer.ShapeType.Filled);s.setColor(BORDA);s.rect(45,345,710,186);s.triangle(380,345,420,345,400,292);s.setColor(Color.WHITE);s.rect(49,349,702,178);s.triangle(386,350,414,350,400,302);s.setColor(BORDA);s.rect(57,357,162,162);s.end();
 g.batch.begin();g.batch.setColor(Color.WHITE);g.batch.draw(professor,60,360,156,156);g.batch.end();
 Color old=new Color(g.font.getColor());g.font.setColor(BORDA);String fala=FALAS[fluxo.etapa()==SequenciaDialogo.Etapa.TERCEIRA_FALA?2:fluxo.etapa()==SequenciaDialogo.Etapa.PRIMEIRA_FALA?0:1];g.batch.begin();g.font.draw(g.batch,"Professor",235,505);g.font.draw(g.batch,fluxo.textoVisivel(fala),235,473,490,Align.left,true);g.font.draw(g.batch,g.toque?"TOQUE >":"ENTER >",665,373);g.batch.end();g.font.setColor(old);
 }
 void escolha(GameScreen t){MissaoMarteGame g=t.game;ShapeRenderer s=g.shapes;s.begin(ShapeRenderer.ShapeType.Filled);s.setColor(OURO);s.rect(135,190,530,220);s.setColor(PRETO);s.rect(139,194,522,212);s.setColor(OURO);s.rect(145,396,32,4);s.rect(145,372,4,28);s.rect(623,396,32,4);s.rect(651,372,4,28);s.rect(215,235,160,52);s.rect(425,235,160,52);s.setColor(PRETO);s.rect(218,238,154,46);s.rect(428,238,154,46);s.setColor(OURO);s.rect(fluxo.opcao()==SequenciaDialogo.Opcao.SIM?218:428,238,154,3);s.end();Color old=new Color(g.font.getColor());g.font.setColor(OURO);t.centralizar("NOVA MISSÃO",375);g.font.setColor(Color.WHITE);t.centralizar("Deseja resgatar os outros passageiros?",335);t.escrever("SIM",280,266);t.escrever("NÃO",487,266);t.centralizar(g.toque?"Toque em SIM ou NÃO":"Setas + ENTER  |  S - Sim  |  N - Não",215);g.font.setColor(old);}
 static boolean tecla(GameScreen t,int k){
  if(!t.aguardaEscolha())return false;
  DialogoFase d=obter(t);
  if(k==Input.Keys.ENTER||k==Input.Keys.NUMPAD_ENTER){d.aplicar(t,d.fluxo.enter());return true;}
  if(d.fluxo.etapa()==SequenciaDialogo.Etapa.ESCOLHA){
   if(k==Input.Keys.LEFT)d.fluxo.selecionar(SequenciaDialogo.Opcao.SIM);
   else if(k==Input.Keys.RIGHT)d.fluxo.selecionar(SequenciaDialogo.Opcao.NAO);
   else if(k==Input.Keys.S)d.aplicar(t,d.fluxo.escolher(SequenciaDialogo.Opcao.SIM));
   else if(k==Input.Keys.N||k==Input.Keys.ESCAPE)d.aplicar(t,d.fluxo.escolher(SequenciaDialogo.Opcao.NAO));
  }
  return true;
 }
 void aplicar(GameScreen t,SequenciaDialogo.Acao acao){
  switch(acao){
   case ENCERRAR -> t.encerrarSemEvoluir();
   case AVANCAR -> t.iniciarFaseEvoluida();
   default -> { }
  }
 }
 boolean autorizouAvanco(){return fluxo.etapa()==SequenciaDialogo.Etapa.CONCLUIDA;}
 static boolean toque(GameScreen t,float x,float y){
  if(!t.aguardaEscolha())return false;
  DialogoFase d=obter(t);
  if(d.fluxo.etapa()==SequenciaDialogo.Etapa.ESCOLHA){
   if(y>=235&&y<=287){if(x>=215&&x<=375)d.aplicar(t,d.fluxo.escolher(SequenciaDialogo.Opcao.SIM));else if(x>=425&&x<=585)d.aplicar(t,d.fluxo.escolher(SequenciaDialogo.Opcao.NAO));}
  }else if(d.fluxo.etapa()!=SequenciaDialogo.Etapa.ZOOM&&x>=45&&x<=755&&y>=345&&y<=531)d.aplicar(t,d.fluxo.enter());
  return true;
 }
 static boolean mouse(GameScreen t,int x,int y,int b){
  if(!t.aguardaEscolha())return false;
  DialogoFase d=obter(t);
  if(d.fluxo.etapa()==SequenciaDialogo.Etapa.ESCOLHA&&b==Input.Buttons.LEFT){
   Vector2 p=t.game.viewport.unproject(new Vector2(x,y));
   if(p.y>=235&&p.y<=287){
    if(p.x>=215&&p.x<=375)d.aplicar(t,d.fluxo.escolher(SequenciaDialogo.Opcao.SIM));
    else if(p.x>=425&&p.x<=585)d.aplicar(t,d.fluxo.escolher(SequenciaDialogo.Opcao.NAO));
   }
  }
  else if(t.game.toque && b==Input.Buttons.LEFT && d.fluxo.etapa()!=SequenciaDialogo.Etapa.ZOOM){
   Vector2 p=t.game.viewport.unproject(new Vector2(x,y));if(p.x>=45&&p.x<=755&&p.y>=345&&p.y<=531)d.aplicar(t,d.fluxo.enter());
  }
  return true;
 }
}
