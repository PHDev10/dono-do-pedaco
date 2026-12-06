package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

/** Apenas visita: quem so passa ou cai aqui nao sofre efeito. */
class CasaPrisao extends Casa {

    public CasaPrisao(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.PRISAO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
    }
}
