package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CasaDescanso extends Casa {

    public CasaDescanso(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.DESCANSO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
    }
}
