package missaomarte.gdx;
import com.badlogic.gdx.*;import com.badlogic.gdx.backends.lwjgl3.*;import missaomarte.application.*;import missaomarte.domain.*;import missaomarte.infrastructure.*;import java.nio.file.*;import java.util.*;
public class FlowCheck extends ApplicationAdapter {
 MissaoMarteGame g; static void check(boolean b){if(!b)throw new AssertionError();}
 GameScreen start() throws Exception {var p=new Partida(g.criador.criar(Dificuldade.DIFICIL,5),Dificuldade.DIFICIL,5,"Teste",g.random);var f=Partida.class.getDeclaredField("estado");f.setAccessible(true);f.set(p,EstadoPartida.VITORIA);var t=new GameScreen(g,p);g.setScreen(t);t.render(1.1f);return t;}
 void press(int k){var i=Gdx.input.getInputProcessor();i.keyDown(k);i.keyUp(k);}
 void enter(){press(Input.Keys.ENTER);}
 void choice(){enter();enter();}
 public void create(){try{var r=new Random(42);g=new MissaoMarteGame(new CriadorMissao(r),new RankingService(new ArquivoRankingRepository(java.nio.file.Files.createTempFile("ranking-teste", ".json"))),r,true,null);g.create();g.resize(800,600);
 var t=start();choice();enter();check(g.getScreen()==t&&!t.aguardaEscolha());t.render(.1f);enter();check(!(g.getScreen() instanceof GameScreen));
 t=start();choice();press(Input.Keys.LEFT);press(Input.Keys.RIGHT);enter();check(g.getScreen()==t&&!t.aguardaEscolha());
 t=start();choice();press(Input.Keys.N);check(g.getScreen()==t&&!t.aguardaEscolha());
 t=start();choice();var v=g.viewport.project(new com.badlogic.gdx.math.Vector2(505,260));Gdx.input.getInputProcessor().touchDown((int)v.x,Gdx.graphics.getHeight()-(int)v.y,0,Input.Buttons.LEFT);check(g.getScreen()==t&&!t.aguardaEscolha());
 t=start();press(Input.Keys.NUMPAD_ENTER);press(Input.Keys.NUMPAD_ENTER);press(Input.Keys.LEFT);press(Input.Keys.NUMPAD_ENTER);check(g.getScreen()==t);press(Input.Keys.NUMPAD_ENTER);check(g.getScreen()!=t&&((GameScreen)g.getScreen()).partida.isEvoluida());
 t=start();choice();press(Input.Keys.S);check(g.getScreen()==t);enter();check(g.getScreen()!=t&&((GameScreen)g.getScreen()).partida.isEvoluida());
 t=start();choice();v=g.viewport.project(new com.badlogic.gdx.math.Vector2(295,260));Gdx.input.getInputProcessor().touchDown((int)v.x,Gdx.graphics.getHeight()-(int)v.y,0,Input.Buttons.LEFT);check(g.getScreen()==t);enter();check(g.getScreen()!=t&&((GameScreen)g.getScreen()).partida.isEvoluida());
 System.out.println("PASS: default NAO, setas, N, mouse, Enter numerico, S, aceite e avanco");Gdx.app.exit();}catch(Throwable e){e.printStackTrace();System.exit(1);}}
 public static void main(String[] a){var c=new Lwjgl3ApplicationConfiguration();c.setWindowedMode(800,600);c.disableAudio(true);new Lwjgl3Application(new FlowCheck(),c);}
}
