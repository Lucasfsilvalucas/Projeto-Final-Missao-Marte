package missaomarte.domain;
import java.util.Random;
import java.util.List;
public class Inimigo implements EntidadeMapa {
    private Posicao posicao;
    private int raioProtegido = 1;
    private int orientacaoGraus;
    private Posicao posicaoAnterior;
    public static final float INTERVALO_PADRAO = 0.65f;
    public float intervaloMovimento() { return INTERVALO_PADRAO; }
    public int getOrientacaoGraus(){return orientacaoGraus;}
    public Inimigo(Posicao posicao) { this.posicao = posicao; }
    @Override public Posicao getPosicao() { return posicao; }
    /** Celulas realmente ocupadas pelo inimigo; o basico ocupa uma. */
    public List<Posicao> celulasOcupadas() { return List.of(posicao); }
    public boolean ocupa(Posicao alvo) { return celulasOcupadas().contains(alvo); }
    protected List<Posicao> celulasNaPosicao(Posicao cabeca) { return celulasNaPosicao(cabeca,orientacaoGraus); }
    protected List<Posicao> celulasNaPosicao(Posicao cabeca,int orientacao){return List.of(cabeca); }
    private boolean movimentoPermitido(Posicao destino, int limite, Posicao base,int orientacao) {
        for (Posicao p : celulasNaPosicao(destino,orientacao)) {
            if (!dentroDoMapa(p, limite) || naZonaProtegida(p, base, raioProtegido)) return false;
        }
        return true;
    }

    /** Zona de pouso e uma celula livre de cada lado (quadrado 3 x 3). */
    public static boolean naZonaProtegida(Posicao posicao, Posicao base) {
        return naZonaProtegida(posicao, base, 1);
    }
    public static boolean naZonaProtegida(Posicao posicao, Posicao base, int raio) {
        return Math.abs(posicao.x() - base.x()) <= raio
            && Math.abs(posicao.y() - base.y()) <= raio;
    }
    public void definirRaioProtegido(int raio) {
        if (raio < 1) throw new IllegalArgumentException("Raio invalido");
        raioProtegido = raio;
    }

    /** Comportamento de turno: subclasses podem especializar sem alterar a missão. */
    public void executarPatrulha(Random random, int limite, Posicao base, Nave nave) {
        mover(random, limite, base);
    }

    /** Atualização contínua; o inimigo básico não tem transições temporizadas. */
    public void atualizarTransicao(Nave nave, int limite, Posicao base, float delta) { }

    public void mover(Random random, int limite) {
        mover(random, limite, new Posicao(0, 0));
    }

    /**
     * A base e seu entorno continuam livres. Se o sorteio apontar para a
     * zona protegida, o inimigo tenta o passo oposto em vez de parar.
     * Nos limites do mapa, mantemos o comportamento de rebater a direcao.
     */
    public void mover(Random random, int limite, Posicao base) {
        int d = random.nextInt(4);
        int dx = switch (d) { case 0 -> 1; case 1 -> -1; default -> 0; };
        int dy = switch (d) { case 2 -> 1; case 3 -> -1; default -> 0; };
        Posicao destino = posicao.deslocar(dx, dy);
        int direcao=direcaoGraus(dx,dy);

        // Repulsao na borda da area de pouso: nao gasta turno parado.
        // A regra vale igualmente quando o inimigo esta na diagonal.
        if (!movimentoPermitido(destino, limite, base,direcao)) {
            destino = posicao.deslocar(-dx, -dy);
            direcao=direcaoGraus(-dx,-dy);
        }

        // Um passo contrario ainda pode estar fora do tabuleiro em mapas
        // excepcionais; nesse caso e melhor nao sair do mapa nem invadir a base.
        if (movimentoPermitido(destino, limite, base,direcao)) {
            posicaoAnterior=posicao;posicao = destino;orientacaoGraus=direcao;
        }
    }

    public void perseguir(Nave nave,int limite,Posicao base){
        Posicao melhor=null;int angulo=orientacaoGraus,a=Integer.MAX_VALUE,b=a,c=a,d=a;
        for(int[] passo:new int[][]{{1,0},{-1,0},{0,1},{0,-1}}){
            Posicao p=posicao.deslocar(passo[0],passo[1]);int g=direcaoGraus(passo[0],passo[1]);
            if(!movimentoPermitido(p,limite,base,g))continue;
            int x=distanciaAte(nave,celulasNaPosicao(p,g));int y=Math.abs(p.x()-nave.getPosicao().x())+Math.abs(p.y()-nave.getPosicao().y());int z=p.equals(posicaoAnterior)?1:0;int w=g==orientacaoGraus?0:1;
            if(x<a || x==a&&(y<b || y==b&&(z<c || z==c&&w<d))){a=x;b=y;c=z;d=w;melhor=p;angulo=g;}
        }
        if(melhor!=null){posicaoAnterior=posicao;posicao=melhor;orientacaoGraus=angulo;}
    }
    public int distanciaAte(Nave nave){return distanciaAte(nave,celulasOcupadas());}
    private static int distanciaAte(Nave nave,List<Posicao> celulas){int min=Integer.MAX_VALUE;for(Posicao p:celulas)for(Posicao n:nave.celulasOcupadas())min=Math.min(min,Math.max(Math.abs(p.x()-n.x()),Math.abs(p.y()-n.y())));return min;}
    private static int direcaoGraus(int dx,int dy){return dx>0?-90:dx<0?90:dy>0?180:0;}
    private static boolean dentroDoMapa(Posicao p, int limite) {
        return Math.abs(p.x()) <= limite && Math.abs(p.y()) <= limite;
    }
    @Override public char getSimbolo() { return 'X'; }
    @Override public String getDescricao() { return "Inimigo"; }
}
