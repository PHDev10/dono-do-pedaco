package br.edu.ifpb.donodopedaco.dominio;

/** Contexto de teste que registra o que as casas comunicam. */
public class ContextoFalso implements ContextoDaJogada {

    public final int soma;
    public Propriedade oferta;
    public int aluguelPago = -1;
    public int impostoPago = -1;

    public ContextoFalso(int soma) {
        this.soma = soma;
    }

    @Override
    public int somaDosDados() {
        return soma;
    }

    @Override
    public void ofertarCompra(Propriedade propriedade) {
        oferta = propriedade;
    }

    @Override
    public void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
        aluguelPago = valor;
    }

    @Override
    public void impostoPago(Jogador jogador, int valor) {
        impostoPago = valor;
    }
}
