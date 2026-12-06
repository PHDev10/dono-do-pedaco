package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CartaPagar extends Carta {

    private final int valor;

    public CartaPagar(String texto, int valor) {
        super(texto);
        this.valor = valor;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        jogador.pagar(valor);
        contexto.saldoAlterado(jogador);
    }
}
