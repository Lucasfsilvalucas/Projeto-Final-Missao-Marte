package missaomarte.gdx;

/** Fluxo de apresentação independente de OpenGL e dos dispositivos de entrada. */
final class SequenciaDialogo {
    enum Etapa { ZOOM, PRIMEIRA_FALA, SEGUNDA_FALA, ESCOLHA, TERCEIRA_FALA, RECUSADA, CONCLUIDA }
    private Etapa etapa = Etapa.ZOOM;
    private float tempo;
    enum Opcao { SIM, NAO }
    enum Acao { NENHUMA, ENCERRAR, AVANCAR }
    private Opcao opcao = Opcao.NAO;
    Opcao opcao() { return opcao; }
    void selecionar(Opcao nova) { if (etapa == Etapa.ESCOLHA) opcao = nova; }
    Acao escolher(Opcao nova) {
        if (etapa != Etapa.ESCOLHA) return Acao.NENHUMA;
        selecionar(nova);
        if (nova == Opcao.SIM) { aceitar(); return Acao.NENHUMA; }
        return recusar() ? Acao.ENCERRAR : Acao.NENHUMA;
    }
    Acao enter() {
        if (etapa == Etapa.ESCOLHA) return escolher(opcao);
        if (etapa == Etapa.TERCEIRA_FALA) return concluir() ? Acao.AVANCAR : Acao.NENHUMA;
        avancarFala();
        return Acao.NENHUMA;
    }
    Etapa etapa() { return etapa; }
    float tempo() { return tempo; }
    void atualizar(float delta) {
        tempo += Math.max(0, delta);
        if (etapa == Etapa.ZOOM && tempo >= 1f) mudar(Etapa.PRIMEIRA_FALA);
    }
    void avancarFala() {
        switch (etapa) {
            case PRIMEIRA_FALA -> mudar(Etapa.SEGUNDA_FALA);
            case SEGUNDA_FALA -> mudar(Etapa.ESCOLHA);
            default -> { }
        }
    }
    void aceitar() { if (etapa == Etapa.ESCOLHA) mudar(Etapa.TERCEIRA_FALA); }
    boolean recusar() {
        if (etapa != Etapa.ESCOLHA) return false;
        mudar(Etapa.RECUSADA);
        return true;
    }
    boolean concluir() {
        if (etapa != Etapa.TERCEIRA_FALA) return false;
        mudar(Etapa.CONCLUIDA);
        return true;
    }
    private void mudar(Etapa nova) { etapa = nova; tempo = 0; }
    String textoVisivel(String fala) {
        int n = Math.min(fala.length(), (int)(fala.length() * tempo / 3f));
        return fala.substring(0,n);
    }
}
