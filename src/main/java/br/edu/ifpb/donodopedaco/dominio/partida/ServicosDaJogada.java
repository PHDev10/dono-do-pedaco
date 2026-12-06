package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.divida.GestaoDeDividas;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.jogador.RegrasDaPrisao;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.List;

/** O que uma jogada precisa para andar pelo tabuleiro, cobrar e prender, sem conhecer a Partida. */
record ServicosDaJogada(Tabuleiro tabuleiro, Regras regras, EventosDaPartida eventos, GestaoDeDividas dividas,
                        RegrasDaPrisao prisao, List<Jogador> jogadores) {

    /** Depois de qualquer deslocamento: avisa, paga o bonus de volta e aplica a casa de chegada. */
    void chegarEm(Jogador jogador, int origem, boolean voltaCompleta, ContextoDaJogada contexto) {
        eventos.jogadorMovido(jogador, origem, jogador.posicao());
        if (voltaCompleta) {
            jogador.receber(regras.bonusDeVolta());
            eventos.voltaCompleta(jogador, regras.bonusDeVolta());
            eventos.saldoAlterado(jogador);
        }
        tabuleiro.casaEm(jogador.posicao()).aoParar(jogador, contexto);
    }
}
