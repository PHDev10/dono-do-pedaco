package br.edu.ifpb.donodopedaco.dominio.jogador;

import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.divida.GestaoDeDividas;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;

/** Envia e liberta jogadores da Prisao e avisa os ouvintes. Tira essa responsabilidade da Partida. */
public class RegrasDaPrisao implements SaidaDaPrisao {

    private final Tabuleiro tabuleiro;
    private final EventosDaPartida eventos;
    private final GestaoDeDividas dividas;

    public RegrasDaPrisao(Tabuleiro tabuleiro, EventosDaPartida eventos, GestaoDeDividas dividas) {
        this.tabuleiro = tabuleiro;
        this.eventos = eventos;
        this.dividas = dividas;
    }

    /** Vai direto para a Prisao: sem andar casa a casa e sem bonus de volta. */
    public void enviar(Jogador jogador, String motivo) {
        int origem = jogador.posicao();
        int prisao = tabuleiro.indiceDaPrisao();
        jogador.irPara(prisao);
        jogador.prender();
        eventos.jogadorMovido(jogador, origem, prisao);
        eventos.jogadorPreso(jogador, motivo);
    }

    @Override
    public void liberar(Jogador jogador, String motivo) {
        jogador.liberar();
        eventos.jogadorLiberto(jogador, motivo);
    }

    @Override
    public void saldoAlterado(Jogador jogador) {
        eventos.saldoAlterado(jogador);
    }

    @Override
    public void cobrarFiancaObrigatoria(Jogador jogador, int valor) {
        dividas.pagarAoBanco(jogador, valor, () -> { });
    }

    @Override
    public void devolverCarta(Carta carta) {
        tabuleiro.baralho().devolver(carta);
    }
}
