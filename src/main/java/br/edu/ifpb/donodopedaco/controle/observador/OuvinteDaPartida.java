package br.edu.ifpb.donodopedaco.controle.observador;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import java.util.List;

/** Observer: a interface implementa apenas os eventos que lhe interessam. */
public interface OuvinteDaPartida {

    default void dadosLancados(JogadorVisao jogador, int primeiroDado, int segundoDado) {
    }

    default void jogadorMovido(JogadorVisao jogador, int origem, int destino) {
    }

    default void saldoAlterado(JogadorVisao jogador) {
    }

    default void ofertaDeCompra(JogadorVisao jogador, CasaVisao casa) {
    }

    default void propriedadeComprada(JogadorVisao jogador, CasaVisao casa) {
    }

    default void compraRecusada(JogadorVisao jogador, CasaVisao casa) {
    }

    default void aluguelPago(JogadorVisao pagador, JogadorVisao dono, CasaVisao casa, int valor) {
    }

    default void impostoPago(JogadorVisao jogador, int valor) {
    }

    default void voltaCompleta(JogadorVisao jogador, int bonus) {
    }

    default void mudancaDeVez(JogadorVisao novoJogadorDaVez) {
    }

    default void jogadorPreso(JogadorVisao jogador, String motivo) {
    }

    default void jogadorLiberto(JogadorVisao jogador, String motivo) {
    }

    default void cartaSacada(JogadorVisao jogador, String texto) {
    }

    default void jogadaExtra(JogadorVisao jogador) {
    }

    default void melhoriaConstruida(JogadorVisao jogador, CasaVisao casa, int nivel) {
    }

    default void melhoriaVendida(JogadorVisao jogador, CasaVisao casa, int nivel) {
    }

    default void propriedadeVendidaAoBanco(JogadorVisao jogador, CasaVisao casa, int valor) {
    }

    /** credor e o nome do jogador ou "Banco". */
    default void dividaPendente(JogadorVisao devedor, String credor, int valor) {
    }

    default void dividaQuitada(JogadorVisao devedor, int valor) {
    }

    /** credor e quem ficou com os bens do falido: nome do jogador ou "Banco". */
    default void jogadorFalido(JogadorVisao jogador, String credor) {
    }

    default void propostaFeita(PropostaVisao proposta) {
    }

    default void propostaAceita(PropostaVisao proposta) {
    }

    default void propostaRecusada(PropostaVisao proposta) {
    }

    default void propostaCancelada(PropostaVisao proposta, String motivo) {
    }

    /** Versao resumida, mantida por compatibilidade; disparada junto com a versao com resultado. */
    default void fimDePartida(List<JogadorVisao> vencedores) {
    }

    default void fimDePartida(ResultadoDaPartida resultado) {
    }
}
