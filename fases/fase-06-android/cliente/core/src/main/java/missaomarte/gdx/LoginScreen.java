package missaomarte.gdx;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import missaomarte.application.servidor.FormularioDeConta;

final class LoginScreen extends TelaBase {
    private final FormularioDeConta formulario = new FormularioDeConta();
    private String aviso = "";
    private boolean aguardando;
    private boolean contaCriada;

    LoginScreen(MissaoMarteGame game) { super(game); }

    @Override public void show() {
        super.show();
        instalar(new InputAdapter() {
            @Override public boolean keyDown(int tecla) {
                if (tecla == Input.Keys.ESCAPE) {
                    formulario.limparSenha();
                    game.menu();
                    return true;
                }
                if (aguardando) return true;
                switch (tecla) {
                    case Input.Keys.TAB, Input.Keys.UP, Input.Keys.DOWN -> formulario.trocarCampo();
                    case Input.Keys.ALT_LEFT, Input.Keys.ALT_RIGHT -> {
                        formulario.trocarModo();
                        aviso = "";
                    }
                    case Input.Keys.BACKSPACE -> formulario.apagar();
                    case Input.Keys.ENTER -> enviar();
                    default -> { return false; }
                }
                return true;
            }

            @Override public boolean keyTyped(char letra) {
                if (!aguardando) formulario.digitar(letra);
                return true;
            }
        });
    }

    private void enviar() {
        String erro = formulario.erro();
        if (erro != null) {
            aviso = erro;
            return;
        }
        String nome = formulario.nome();
        String senha = formulario.senha();
        aguardando = true;
        if (formulario.cadastro()) {
            aviso = "Criando conta...";
            game.servidor.cadastrar(nome, senha, resposta -> {
                if (game.getScreen() != this) return;
                if (resposta.sucesso()) {
                    formulario.trocarModo();
                    contaCriada = true;
                    entrar(nome, senha);
                } else {
                    aviso = resposta.erro();
                    aguardando = false;
                }
            });
        } else {
            entrar(nome, senha);
        }
    }

    private void entrar(String nome, String senha) {
        aviso = "Entrando...";
        game.servidor.entrar(nome, senha, resposta -> {
            if (game.getScreen() != this) return;
            aguardando = false;
            if (resposta.sucesso()) {
                formulario.limparSenha();
                game.sessao = resposta.valor();
                game.menu(contaCriada ? "Conta criada. Login efetuado." : "Login efetuado.");
            } else {
                aviso = resposta.erro();
            }
        });
    }

    @Override protected boolean toqueEspecial(float x,float y){if(aguardando||x<180||x>620)return false;boolean senha=y>=295&&y<=340;if(!senha && !(y>=345&&y<=390))return false; if(formulario.campoSenha()!=senha)formulario.trocarCampo(); textoNativo(senha?"Senha":"Nome",senha?"":formulario.nome(),senha,t->{if(formulario.campoSenha()!=senha)formulario.trocarCampo();while(!(senha?formulario.senha():formulario.nome()).isEmpty())formulario.apagar();for(char c:t.toCharArray())formulario.digitar(c);});return true;}
    @Override protected void botoesToque(){botao(formulario.cadastro()?"Criar conta":"Entrar",Input.Keys.ENTER,220,190,360,48);botao("Trocar modo",Input.Keys.ALT_LEFT,220,130,360,48);botao("Voltar",Input.Keys.ESCAPE,220,70,360,48);}
    @Override protected void desenhar(float delta) {
        centralizar(formulario.cadastro() ? "CRIAR CONTA" : "ENTRAR", 450);
        centralizar((formulario.campoSenha() ? "" : "> ") + "Nome: " + formulario.nome(), 370);
        centralizar((formulario.campoSenha() ? "> " : "") + "Senha: " + formulario.senhaMascarada(), 330);
        centralizar(aviso, 265);
        if(game.toque)return;
        centralizar("Tab/Setas: campo | Alt: trocar modo", 180);
        centralizar("Enter: confirmar | Esc: menu", 145);
    }
}
