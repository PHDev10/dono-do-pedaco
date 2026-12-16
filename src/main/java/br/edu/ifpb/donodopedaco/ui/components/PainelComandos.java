package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.Component;
import java.awt.GridLayout;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

import javax.swing.JButton;
import javax.swing.JPanel;

import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.ui.apresentacao.TextosDaInterface;

/**
 * Reúne os comandos disponíveis na interface.
 *
 * As ações são delegadas ao ControladorDaPartida. O executor recebido pela
 * janela centraliza tratamento de erros e atualização da tela.
 */
public class PainelComandos extends JPanel {

    /**
     * Porta de comandos consumida pela interface. A implementação concreta
     * adapta as operações do controlador da partida.
     */
    public interface Acoes {
        void lancarDados();
        void comprarPropriedade();
        void recusarCompra();
        void encerrarTurno();
        void pagarFianca();
        void usarCartaDeSaida();
        void construir(int indiceCasa);
        void venderMelhoria(int indiceCasa);
        void venderAoBanco(int indiceCasa);
        void quitarDivida();
        void declararFalencia();
        void proporTroca();
        void cancelarProposta();
    }

    private final JButton btnLancarDados;
    private final JButton btnComprar;
    private final JButton btnRecusarCompra;
    private final JButton btnEncerrarTurno;
    private final JButton btnPagarFianca;
    private final JButton btnUsarCarta;
    private final JButton btnConstruir;
    private final JButton btnVenderMelhoria;
    private final JButton btnVenderBanco;
    private final JButton btnQuitarDivida;
    private final JButton btnDeclararFalencia;
    private final JButton btnProporTroca;
    private final JButton btnResponderProposta;
    private final JButton btnCancelarProposta;

    private final IntSupplier obterCasaSelecionada;
    private final Consumer<Runnable> executorDeAcoes;

    public PainelComandos(
            Acoes acoes,
            IntSupplier obterCasaSelecionada,
            Consumer<Runnable> executorDeAcoes,
            Runnable responderProposta) {

        super(new GridLayout(0, 3, 7, 7));

        if (acoes == null || obterCasaSelecionada == null || executorDeAcoes == null
                || responderProposta == null) {
            throw new IllegalArgumentException("As dependências do painel de comandos são obrigatórias.");
        }

        this.obterCasaSelecionada = obterCasaSelecionada;
        this.executorDeAcoes = executorDeAcoes;

        btnLancarDados = criarBotao("Lançar dados", acoes::lancarDados);
        btnComprar = criarBotao("Comprar", acoes::comprarPropriedade);
        btnRecusarCompra = criarBotao("Recusar compra", acoes::recusarCompra);
        btnEncerrarTurno = criarBotao("Encerrar turno", acoes::encerrarTurno);
        btnPagarFianca = criarBotao("Pagar fiança", acoes::pagarFianca);
        btnUsarCarta = criarBotao("Usar carta", acoes::usarCartaDeSaida);
        btnConstruir = criarBotaoComCasa("Construir", acoes::construir);
        btnVenderMelhoria = criarBotaoComCasa("Vender melhoria", acoes::venderMelhoria);
        btnVenderBanco = criarBotaoComCasa("Vender ao banco", acoes::venderAoBanco);
        btnQuitarDivida = criarBotao("Quitar dívida", acoes::quitarDivida);
        btnDeclararFalencia = criarBotao("Declarar falência", acoes::declararFalencia);
        btnProporTroca = criarBotao("Propor troca", acoes::proporTroca);
        btnResponderProposta = criarBotao("Responder proposta", responderProposta);
        btnCancelarProposta = criarBotao("Cancelar proposta", acoes::cancelarProposta);

        add(btnLancarDados);
        add(btnComprar);
        add(btnRecusarCompra);
        add(btnEncerrarTurno);
        add(btnPagarFianca);
        add(btnUsarCarta);
        add(btnConstruir);
        add(btnVenderMelhoria);
        add(btnVenderBanco);
        add(btnQuitarDivida);
        add(btnDeclararFalencia);
        add(btnProporTroca);
        add(btnResponderProposta);
        add(btnCancelarProposta);

        explicarBotoes();
        desabilitarAcoes();
    }

    /** O Swing mostra a dica também no botão desabilitado. */
    private void explicarBotoes() {
        TextosDaInterface textos = new TextosDaInterface();
        btnConstruir.setToolTipText(textos.dicaDeConstruir());
        btnVenderMelhoria.setToolTipText(textos.dicaDeVenderMelhoria());
        btnVenderBanco.setToolTipText(textos.dicaDeVenderAoBanco());
        btnQuitarDivida.setToolTipText(textos.dicaDeQuitarDivida());
        btnPagarFianca.setToolTipText(textos.dicaDePagarFianca());
        btnUsarCarta.setToolTipText(textos.dicaDeUsarCarta());
    }

    private JButton criarBotao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> executorDeAcoes.accept(acao));
        return botao;
    }

    private JButton criarBotaoComCasa(String texto, IntConsumer acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(evento -> {
            int indice = obterCasaSelecionada.getAsInt();
            if (indice < 0) {
                executorDeAcoes.accept(() -> {
                    throw new IllegalStateException("Selecione uma casa primeiro.");
                });
                return;
            }
            executorDeAcoes.accept(() -> acao.accept(indice));
        });
        return botao;
    }

    public void atualizarEstado(EstadoDosComandos estado) {
        FaseDoTurno fase = estado.fase();

        btnLancarDados.setEnabled(fase == FaseDoTurno.AGUARDANDO_DADOS);
        btnComprar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        btnRecusarCompra.setEnabled(fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        btnEncerrarTurno.setEnabled(fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        btnDeclararFalencia.setEnabled(fase == FaseDoTurno.AGUARDANDO_QUITACAO);
        btnResponderProposta.setEnabled(fase == FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);
        btnCancelarProposta.setEnabled(fase == FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);

        btnPagarFianca.setEnabled(estado.podePagarFianca());
        btnUsarCarta.setEnabled(estado.podeUsarCarta());
        btnConstruir.setEnabled(estado.podeConstruir());
        btnVenderMelhoria.setEnabled(estado.podeVenderMelhoria());
        btnVenderBanco.setEnabled(estado.podeVenderAoBanco());
        btnQuitarDivida.setEnabled(estado.podeQuitar());
        btnProporTroca.setEnabled(estado.podeNegociar());
    }

    private void desabilitarAcoes() {
        for (Component componente : getComponents()) {
            componente.setEnabled(false);
        }
    }
}
