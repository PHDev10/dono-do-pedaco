package br.edu.ifpb.donodopedaco.dominio;

public class CartaPagarATodos extends Carta {

    private final int valorPorJogador;

    public CartaPagarATodos(String texto, int valorPorJogador) {
        super(texto);
        this.valorPorJogador = valorPorJogador;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        for (Jogador outro : contexto.outrosJogadores(jogador)) {
            jogador.pagarA(outro, valorPorJogador);
            contexto.saldoAlterado(outro);
        }
        contexto.saldoAlterado(jogador);
    }
}
