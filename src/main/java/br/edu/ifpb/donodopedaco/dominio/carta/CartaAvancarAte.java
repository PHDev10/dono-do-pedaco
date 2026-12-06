package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

/** Leva o jogador a uma casa, pagando o bonus se passar pelo Inicio. */
class CartaAvancarAte extends Carta {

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
