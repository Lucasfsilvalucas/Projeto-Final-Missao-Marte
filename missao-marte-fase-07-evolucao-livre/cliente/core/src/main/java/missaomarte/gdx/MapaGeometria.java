package missaomarte.gdx;
/** Converte a grade do jogo (Y positivo para baixo) para coordenadas gráficas (Y positivo para cima). */
public final class MapaGeometria {
    private final float origemX, origemY, celula;
    private final int limite;
    private final int raioVisivel;
    private float cameraX, cameraY;
    public MapaGeometria(float origemX, float origemY, float celula, int limite) {
        this(origemX, origemY, celula, limite, Math.min(9, limite));
    }
    public MapaGeometria(float origemX, float origemY, float celula, int limite, int raioVisivel) {
        if (celula <= 0 || limite < 1 || raioVisivel < 1 || raioVisivel > limite)
            throw new IllegalArgumentException("Geometria invalida");
        this.origemX=origemX; this.origemY=origemY; this.celula=celula; this.limite=limite;
        this.raioVisivel=raioVisivel;
    }
    public void centralizarCamera(float x, float y) {
        float margem=Math.max(0, limite-raioVisivel);
        cameraX=Math.max(-margem,Math.min(margem,x));
        cameraY=Math.max(-margem,Math.min(margem,y));
    }
    public float xCanto(float x) { return origemX + (x-cameraX+raioVisivel)*celula; }
    public float yCanto(float y) { return origemY + (cameraY-y+raioVisivel)*celula; }
    public float xCentro(float x) { return xCanto(x)+celula/2f; }
    public float yCentro(float y) { return yCanto(y)+celula/2f; }
    public float celula() { return celula; }
}
