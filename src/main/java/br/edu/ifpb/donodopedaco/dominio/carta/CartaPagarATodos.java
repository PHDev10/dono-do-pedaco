package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CartaPagarATodos extends Carta {

    private final int valorPorJogador;

    public CartaPagarATodos(String texto, int valorPorJogador) {
        super(texto);
        this.valorPorJogador = valorPorJogador;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        // Uma divida por credor, na ordem dos jogadores; a fila garante que sao tratadas uma de cada vez.
        for (Jogador outro : contexto.outrosJogadores(jogador)) {
            contexto.pagarAoJogador(jogador, outro, valorPorJogador, () -> { });
        }
    }
}
