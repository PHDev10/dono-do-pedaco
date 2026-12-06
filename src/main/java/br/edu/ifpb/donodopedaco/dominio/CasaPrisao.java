package br.edu.ifpb.donodopedaco.dominio;

public class CasaPrisao extends Casa {

    public CasaPrisao(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.PRISAO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        // TODO prompt 3
    }
}
