package missaomarte.gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
final class ConfirmarLimpezaScreen extends TelaBase {
    private boolean limpou;
    ConfirmarLimpezaScreen(MissaoMarteGame game) { super(game); }
    @Override public void show() { super.show(); instalar(new InputAdapter() {
        @Override public boolean keyDown(int k) {
            if (k==Input.Keys.S || k==Input.Keys.Y) { game.ranking.limpar();limpou=true;return true; }
            if (k==Input.Keys.ESCAPE || k==Input.Keys.N || k==Input.Keys.ENTER) { game.menu();return true; }
            return false;
        }
    }); }
    @Override protected void botoesToque(){botao("Voltar",Input.Keys.ESCAPE,250,30,300,52);if(!limpou)botao("Confirmar",Input.Keys.S,250,170,300,55);}
    @Override protected void desenhar(float delta) {
        centralizar("LIMPAR RANKING?",405);
        if (limpou) centralizar("Ranking limpo!",330);
        else if (!game.toque) centralizar("S / Y = confirmar | N / Esc = cancelar",330);
        if (limpou && !game.toque) centralizar("Enter ou Esc para voltar",275);
    }
}
