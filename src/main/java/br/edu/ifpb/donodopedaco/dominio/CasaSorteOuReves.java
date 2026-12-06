package br.edu.ifpb.donodopedaco.dominio;

public class CasaSorteOuReves extends Casa {

    public CasaSorteOuReves(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.SORTE_OU_REVES;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        // TODO prompt 3
    }
}
