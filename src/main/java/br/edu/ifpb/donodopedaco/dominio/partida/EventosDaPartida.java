package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.negociacao.Proposta;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.Optional;

/** Eventos emitidos pelo dominio. O controle os traduz para o Observer exposto a interface. */
public interface EventosDaPartida {

    default void dadosLancados(Jogador jogador, ResultadoDosDados resultado) {
    }

    default void jogadorMovido(Jogador jogador, int origem, int destino) {
    }

    default void saldoAlterado(Jogador jogador) {
    }

    default void ofertaDeCompra(Jogador jogador, Propriedade propriedade) {
    }

    default void propriedadeComprada(Jogador jogador, Propriedade propriedade) {
    }

    default void compraRecusada(Jogador jogador, Propriedade propriedade) {
    }

    default void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
    }

    default void impostoPago(Jogador jogador, int valor) {
    }

    default void voltaCompleta(Jogador jogador, int bonus) {
    }

    default void mudancaDeVez(Jogador novoJogadorDaVez) {
    }

    default void jogadorPreso(Jogador jogador, String motivo) {
    }

    default void jogadorLiberto(Jogador jogador, String motivo) {
    }

    default void cartaSacada(Jogador jogador, String texto) {
    }

    default void jogadaExtra(Jogador jogador) {
    }

    default void melhoriaConstruida(Jogador jogador, Propriedade propriedade, int nivel) {
    }

    default void melhoriaVendida(Jogador jogador, Propriedade propriedade, int nivel) {
    }

    default void propriedadeVendidaAoBanco(Jogador jogador, Propriedade propriedade, int valor) {
    }

    default void dividaPendente(Jogador devedor, Optional<Jogador> credor, int valor) {
    }

    default void dividaQuitada(Jogador devedor, int valor) {
    }

    default void jogadorFalido(Jogador jogador, Optional<Jogador> credor) {
    }

    default void propostaFeita(Proposta proposta) {
    }

    default void propostaAceita(Proposta proposta) {
    }

    default void propostaRecusada(Proposta proposta) {
    }

    default void propostaCancelada(Proposta proposta, String motivo) {
    }

    default void fimDePartida(DesfechoDaPartida desfecho) {
    }
}
