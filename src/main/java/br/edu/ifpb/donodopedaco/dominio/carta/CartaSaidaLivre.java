package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

public class CartaSaidaLivre extends Carta {

    public CartaSaidaLivre(String texto) {
        super(texto);
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        jogador.guardarCartaDeSaida(this);
    }

    @Override
    public boolean ficaComJogador() {
        return true;
    }
}
