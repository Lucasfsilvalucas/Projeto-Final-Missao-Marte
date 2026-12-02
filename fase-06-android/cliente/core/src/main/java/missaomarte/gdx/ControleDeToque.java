package missaomarte.gdx;
import com.badlogic.gdx.InputProcessor;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import java.util.*;
/** Traduz os retangulos de toque nos mesmos eventos usados pelo teclado. */
final class ControleDeToque {
 private record Botao(String texto,int tecla,float x,float y,float w,float h){boolean contem(float a,float b){return a>=x&&a<=x+w&&b>=y&&b<=y+h;}}
 private final List<Botao> botoes=new ArrayList<>();
 private final Map<Integer,Integer> ativos=new HashMap<>();
 void adicionar(String t,int k,float x,float y,float w,float h){botoes.add(new Botao(t,k,x,y,w,h));}
 void limparBotoes(){botoes.clear();}
 boolean pressionar(float x,float y,int p,InputProcessor i){for(Botao b:new ArrayList<>(botoes))if(b.contem(x,y)){ativos.put(p,b.tecla);i.keyDown(b.tecla);return true;}return false;}
 boolean soltar(int p,InputProcessor i){Integer k=ativos.remove(p);if(k==null)return false;if(!ativos.containsValue(k))i.keyUp(k);return true;}
 void cancelar(InputProcessor i){if(i!=null)for(int k:new HashSet<>(ativos.values()))i.keyUp(k);ativos.clear();}
 private boolean seta(Botao b){return b.texto.equals("↑")||b.texto.equals("↓")||b.texto.equals("←")||b.texto.equals("→");}
 private void desenharSeta(ShapeRenderer s,Botao b){
    float dx=0,dy=0;
    switch(b.texto){case "↑" -> dy=1;case "↓" -> dy=-1;case "←" -> dx=-1;case "→" -> dx=1;default -> {return;}}
    float x=b.x+b.w/2,y=b.y+b.h/2,px=-dy,py=dx;
    float ponta=Math.min(b.w,b.h)*.28f, meio=ponta*.12f, asa=ponta*.65f;
    s.rectLine(x-dx*ponta,y-dy*ponta,x+dx*meio,y+dy*meio,4);
    s.triangle(x+dx*ponta,y+dy*ponta,x+dx*meio+px*asa,y+dy*meio+py*asa,x+dx*meio-px*asa,y+dy*meio-py*asa);
 }
 void desenhar(MissaoMarteGame g){
    boolean partida = g.getScreen() instanceof GameScreen;
    float alpha = partida ? .35f : 1f;
    Color ouro=Color.valueOf("F4C84D"); ouro.a=alpha;
    Gdx.gl.glEnable(GL20.GL_BLEND);
    Gdx.gl.glBlendFunc(GL20.GL_SRC_ALPHA, GL20.GL_ONE_MINUS_SRC_ALPHA);
    g.shapes.begin(ShapeRenderer.ShapeType.Filled);
    for(Botao b:botoes){
        g.shapes.setColor(ouro);
        g.shapes.rect(b.x,b.y,b.w,2);
        g.shapes.rect(b.x,b.y+b.h-2,b.w,2);
        g.shapes.rect(b.x,b.y+2,2,b.h-4);
        g.shapes.rect(b.x+b.w-2,b.y+2,2,b.h-4);
        Color fundo=ativos.containsValue(b.tecla)?Color.DARK_GRAY:Color.BLACK;
        g.shapes.setColor(fundo.r,fundo.g,fundo.b,alpha);
        g.shapes.rect(b.x+2,b.y+2,b.w-4,b.h-4);
        if(seta(b)){g.shapes.setColor(ouro);desenharSeta(g.shapes,b);}
    }
    g.shapes.end();
    Gdx.gl.glDisable(GL20.GL_BLEND);
    Color anterior=new Color(g.font.getColor());
    g.font.setColor(ouro);
    g.batch.begin();
    for(Botao b:botoes){if(seta(b))continue;GlyphLayout l=new GlyphLayout(g.font,b.texto);g.font.draw(g.batch,l,b.x+(b.w-l.width)/2,b.y+(b.h+l.height)/2);}
    g.batch.end();g.font.setColor(anterior);
 }
}
