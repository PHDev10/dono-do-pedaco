package br.edu.ifpb.donodopedaco.dominio;

public class CartaReceber extends Carta {

    private final int valor;

    public CartaReceber(String texto, int valor) {
        super(texto);
        this.valor = valor;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        jogador.receber(valor);
        contexto.saldoAlterado(jogador);
    }
}
