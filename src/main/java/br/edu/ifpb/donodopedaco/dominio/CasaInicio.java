package br.edu.ifpb.donodopedaco.dominio;

public class CasaInicio extends Casa {

    public CasaInicio(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.INICIO;
    }

    /** Sem efeito proprio: o bonus de volta e pago pela Partida ao passar ou cair aqui. */
    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
    }
}
