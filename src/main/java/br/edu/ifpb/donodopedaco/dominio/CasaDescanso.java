package br.edu.ifpb.donodopedaco.dominio;

public class CasaDescanso extends Casa {

    public CasaDescanso(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.DESCANSO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
    }
}
