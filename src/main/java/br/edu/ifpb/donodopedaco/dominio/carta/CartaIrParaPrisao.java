package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CartaIrParaPrisao extends Carta {

    public CartaIrParaPrisao(String texto) {
        super(texto);
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        contexto.enviarParaPrisao(jogador, "Carta de Sorte ou Reves");
    }
}
