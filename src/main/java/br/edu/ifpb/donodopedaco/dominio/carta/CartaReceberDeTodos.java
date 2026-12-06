package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CartaReceberDeTodos extends Carta {

    private final int valorPorJogador;

    public CartaReceberDeTodos(String texto, int valorPorJogador) {
        super(texto);
        this.valorPorJogador = valorPorJogador;
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        for (Jogador outro : contexto.outrosJogadores(jogador)) {
            // Quem nao tem o valor inteiro paga o que tem: dinheiro nunca e criado nem fica negativo.
            outro.pagarA(jogador, Math.min(valorPorJogador, outro.saldo()));
            contexto.saldoAlterado(outro);
        }
        contexto.saldoAlterado(jogador);
    }
}
