package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CartaVoltar extends Carta {

    private final int casas;

    public CartaVoltar(String texto, int casas) {
        super(texto);
        this.casas = casas;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        contexto.recuar(jogador, casas);
    }
}
