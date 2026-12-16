package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CasaInicio extends Casa {

    public CasaInicio(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.INICIO;
    }

    /** Sem efeito proprio: o bonus de volta e pago por ServicosDaJogada ao passar ou cair aqui. */
    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
    }
}
