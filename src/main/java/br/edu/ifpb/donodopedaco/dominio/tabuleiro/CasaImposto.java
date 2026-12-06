package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CasaImposto extends Casa {

    private final int valor;

    public CasaImposto(int indice, String nome, int valor) {
        super(indice, nome);
        this.valor = valor;
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.IMPOSTO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        contexto.pagarAoBanco(jogador, valor, () -> contexto.impostoPago(jogador, valor));
    }

    public int valor() {
        return valor;
    }
}
