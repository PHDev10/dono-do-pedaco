package br.edu.ifpb.donodopedaco.dominio;

/** Apenas visita: quem so passa ou cai aqui nao sofre efeito. */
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
    }
}
