package br.edu.ifpb.donodopedaco.dominio;

public class CasaImposto extends Casa {

    private final int valor;

    public CasaImposto(int indice, String nome, int valor) {
        super(indice, nome);
        this.valor = valor;
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.IMPOSTO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        jogador.pagar(valor);
        contexto.impostoPago(jogador, valor);
    }

    public int valor() {
        return valor;
    }
}
