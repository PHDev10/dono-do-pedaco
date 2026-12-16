package br.edu.ifpb.donodopedaco.ui;

import javax.swing.SwingUtilities;

import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import br.edu.ifpb.donodopedaco.ui.apresentacao.TextosDaInterface;
import br.edu.ifpb.donodopedaco.ui.components.PainelHistorico;

/**
 * Observer (GoF): traduz eventos do domínio em mensagens para o histórico
 * visual e solicita a atualização posterior da interface.
 */
public class ObservadorVisualDaPartida implements OuvinteDaPartida {

    private final PainelHistorico painelHistorico;
    private final Runnable solicitarAtualizacao;
    private final TextosDaInterface textos = new TextosDaInterface();

    public ObservadorVisualDaPartida(
            PainelHistorico painelHistorico,
            Runnable solicitarAtualizacao) {

        if (painelHistorico == null || solicitarAtualizacao == null) {
            throw new IllegalArgumentException("As dependências do observador visual são obrigatórias.");
        }

        this.painelHistorico = painelHistorico;
        this.solicitarAtualizacao = solicitarAtualizacao;
    }

    private void registrar(String mensagem) {
        if (SwingUtilities.isEventDispatchThread()) {
            painelHistorico.registrar(mensagem);
        } else {
            SwingUtilities.invokeLater(() -> painelHistorico.registrar(mensagem));
        }

        SwingUtilities.invokeLater(solicitarAtualizacao);
    }

    @Override
    public void dadosLancados(JogadorVisao jogador, int primeiroDado, int segundoDado) {
        registrar(jogador.nome() + " tirou " + primeiroDado + " e " + segundoDado);
    }

    @Override
    public void jogadorMovido(JogadorVisao jogador, int origem, int destino) {
        registrar(jogador.nome() + " foi da casa " + origem + " para a " + destino);
    }

    @Override
    public void ofertaDeCompra(JogadorVisao jogador, CasaVisao casa) {
        registrar(jogador.nome() + " pode comprar " + casa.nome() + " por R$ " + casa.preco());
    }

    @Override
    public void propriedadeComprada(JogadorVisao jogador, CasaVisao casa) {
        registrar(jogador.nome() + " comprou " + casa.nome());
    }

    @Override
    public void compraRecusada(JogadorVisao jogador, CasaVisao casa) {
        registrar(jogador.nome() + " recusou " + casa.nome());
    }

    @Override
    public void aluguelPago(JogadorVisao pagador, JogadorVisao dono, CasaVisao casa, int valor) {
        registrar(pagador.nome() + " pagou R$ " + valor + " de aluguel a " + dono.nome());
    }

    @Override
    public void impostoPago(JogadorVisao jogador, int valor) {
        registrar(jogador.nome() + " pagou R$ " + valor + " de imposto");
    }

    @Override
    public void voltaCompleta(JogadorVisao jogador, int bonus) {
        registrar(jogador.nome() + " completou a volta e recebeu R$ " + bonus);
    }

    @Override
    public void jogadorPreso(JogadorVisao jogador, String motivo) {
        registrar(jogador.nome() + " foi preso: " + motivo);
    }

    @Override
    public void jogadorLiberto(JogadorVisao jogador, String motivo) {
        registrar(jogador.nome() + " saiu da prisão: " + motivo);
    }

    @Override
    public void cartaSacada(JogadorVisao jogador, String texto) {
        registrar(jogador.nome() + " sacou: " + texto);
    }

    @Override
    public void jogadaExtra(JogadorVisao jogador) {
        registrar(jogador.nome() + " tirou dupla e joga de novo");
    }

    @Override
    public void melhoriaConstruida(JogadorVisao jogador, CasaVisao casa, int nivel) {
        registrar(jogador.nome() + " construiu em " + casa.nome() + " (nível " + nivel + ")");
    }

    @Override
    public void melhoriaVendida(JogadorVisao jogador, CasaVisao casa, int nivel) {
        registrar(jogador.nome() + " vendeu melhoria de " + casa.nome() + " (nível " + nivel + ")");
    }

    @Override
    public void propriedadeVendidaAoBanco(JogadorVisao jogador, CasaVisao casa, int valor) {
        registrar(jogador.nome() + " vendeu " + casa.nome() + " ao Banco por R$ " + valor);
    }

    @Override
    public void dividaPendente(JogadorVisao devedor, String credor, int valor) {
        registrar(devedor.nome() + " não tem saldo e deve R$ " + valor + " " + textos.aoCredor(credor));
    }

    @Override
    public void dividaQuitada(JogadorVisao devedor, int valor) {
        registrar(devedor.nome() + " quitou R$ " + valor);
    }

    @Override
    public void jogadorFalido(JogadorVisao jogador, String credor) {
        registrar(jogador.nome() + " faliu; seus bens foram " + textos.paraOCredor(credor));
    }

    @Override
    public void fimDePartida(ResultadoDaPartida resultado) {
        StringBuilder texto = new StringBuilder(
                "FIM DE PARTIDA: " + resultado.motivo()
                        + (resultado.vencedores().size() == 1 ? "\nVencedor: " : "\nVencedores: ")
                        + String.join(", ", resultado.vencedores())
                        + "\nRodadas jogadas: " + resultado.rodadasJogadas());

        for (ResumoDoJogador resumo : resultado.resumos()) {
            texto.append("\n").append(resumo.nome())
                    .append(" (").append(resumo.personagem()).append("): saldo R$ ")
                    .append(resumo.saldoFinal())
                    .append(", patrimônio R$ ").append(resumo.patrimonio())
                    .append(", ").append(textos.quantidade(resumo.propriedades(), "propriedade", "propriedades"))
                    .append(resumo.falido()
                            ? ", faliu na rodada " + resumo.rodadaDaFalencia()
                            : "");
        }

        registrar(texto.toString());
    }

    @Override
    public void propostaFeita(PropostaVisao proposta) {
        registrar(proposta.proponente() + " propôs a " + proposta.destinatario()
                + ": oferece " + String.join(" + ", proposta.oferece())
                + ", pede " + String.join(" + ", proposta.pede()));
    }

    @Override
    public void propostaAceita(PropostaVisao proposta) {
        registrar(proposta.destinatario() + " aceitou a proposta de " + proposta.proponente());
    }

    @Override
    public void propostaRecusada(PropostaVisao proposta) {
        registrar(proposta.destinatario() + " recusou a proposta de " + proposta.proponente());
    }

    @Override
    public void propostaCancelada(PropostaVisao proposta, String motivo) {
        registrar("Proposta de " + proposta.proponente() + " cancelada: " + motivo);
    }

    @Override
    public void mudancaDeVez(JogadorVisao novoJogadorDaVez) {
        registrar("--- Vez de " + novoJogadorDaVez.nome() + " ---");
    }
}
