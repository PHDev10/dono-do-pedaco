package br.edu.ifpb.donodopedaco.dominio;

/** Leva o jogador a uma casa, pagando o bonus se passar pelo Inicio. */
public class CartaAvancarAte extends Carta {

    private final int destino;

    public CartaAvancarAte(String texto, int destino) {
        super(texto);
        this.destino = destino;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        contexto.avancarAte(jogador, destino);
    }
}
