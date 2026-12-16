package br.edu.ifpb.donodopedaco.ui;

import java.awt.Component;
import java.awt.Dimension;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.event.ListSelectionEvent;

import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.ui.components.EstadoDosComandos;
import br.edu.ifpb.donodopedaco.ui.components.PainelComandos;
import br.edu.ifpb.donodopedaco.ui.components.PainelHistorico;
import br.edu.ifpb.donodopedaco.ui.components.PainelInformacoes;
import br.edu.ifpb.donodopedaco.ui.components.PainelTabuleiro;
import br.edu.ifpb.donodopedaco.ui.dialogos.CoordenadorDeDialogos;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosSwing;

/**
 * Janela principal. Coordena os componentes da apresentação e encaminha
 * comandos ao controlador, sem implementar detalhes de cada painel.
 */
public class JanelaPrincipal extends JFrame {

    private final ControladorDaPartida controlador;
    private final OuvinteDaPartida observadorVisual;

    private final PainelInformacoes painelInformacoes;
    private final PainelHistorico painelHistorico;
    private final PainelComandos painelComandos;
    private final PainelTabuleiro painelTabuleiro;

    private final CoordenadorDeDialogos coordenadorDeDialogos;

    private boolean atualizandoTela;

    public JanelaPrincipal(ControladorDaPartida controlador) {
        this(controlador, DialogosSwing::new);
    }

    /** Permite trocar os diálogos (por exemplo, em testes que não abrem janelas). */
    JanelaPrincipal(ControladorDaPartida controlador, Function<Component, DialogosDaPartida> criarDialogos) {
        super("Dono do Pedaço");

        if (controlador == null) {
            throw new IllegalArgumentException("O controlador da partida não pode ser nulo.");
        }

        this.controlador = controlador;

        painelInformacoes = new PainelInformacoes();
        painelHistorico = new PainelHistorico();

        DialogosDaPartida dialogos = criarDialogos.apply(this);
        coordenadorDeDialogos = new CoordenadorDeDialogos(controlador, dialogos, this::executarAcao);

        painelComandos = new PainelComandos(
                new AcoesDaPartida(controlador, dialogos),
                painelInformacoes::getCasaSelecionada,
                this::executarAcao);

        painelTabuleiro = new PainelTabuleiro(
                painelComandos,
                painelHistorico,
                painelInformacoes);

        observadorVisual = new ObservadorVisualDaPartida(painelHistorico, this::atualizarTela);

        configurarJanela();
        configurarEventosDaInterface();

        controlador.adicionarOuvinte(observadorVisual);
        atualizarTela();
    }

    private void configurarJanela() {
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 850));
        setSize(1200, 950);
        setLocationRelativeTo(null);
        setContentPane(painelTabuleiro);
    }

    private void configurarEventosDaInterface() {
        painelInformacoes.adicionarOuvinteDeSelecao(this::aoSelecionarCasa);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent evento) {
                controlador.removerOuvinte(observadorVisual);
            }
        });
    }

    private void aoSelecionarCasa(ListSelectionEvent evento) {
        if (evento.getValueIsAdjusting() || painelInformacoes.estaAtualizandoListas()) {
            return;
        }
        atualizarEstadoDosComandos();
    }

    /**
     * Centraliza tratamento de falhas e atualização após qualquer comando.
     */
    private void executarAcao(Runnable acao) {
        try {
            acao.run();
        } catch (RuntimeException erro) {
            String mensagem = erro.getMessage() == null
                    ? "Ocorreu um erro ao executar a ação."
                    : erro.getMessage();

            registrar("Ação não realizada: " + mensagem);
            JOptionPane.showMessageDialog(
                    this,
                    mensagem,
                    "Ação não realizada",
                    JOptionPane.WARNING_MESSAGE);
        } finally {
            atualizarTela();
        }
    }

    /**
     * Atualiza os componentes com as visões fornecidas pelo controlador.
     */
    public void atualizarTela() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::atualizarTela);
            return;
        }

        if (atualizandoTela) {
            return;
        }

        atualizandoTela = true;
        try {
            List<CasaVisao> casas = controlador.casas();
            List<JogadorVisao> jogadores = controlador.jogadores();
            JogadorVisao jogadorDaVez = controlador.jogadorDaVez();
            FaseDoTurno fase = controlador.faseAtual();
            Optional<DividaVisao> divida = controlador.dividaPendente();

            painelInformacoes.atualizar(
                    casas,
                    jogadores,
                    jogadorDaVez,
                    controlador.rodadaAtual(),
                    fase,
                    divida);

            painelTabuleiro.atualizarPosicoes(jogadores);
            atualizarEstadoDosComandos(jogadorDaVez, fase);
        } catch (RuntimeException erro) {
            registrar("Não foi possível atualizar a interface: " + erro.getMessage());
        } finally {
            atualizandoTela = false;
        }
        // Diálogos só depois que o comando (e os eventos dele) terminaram.
        SwingUtilities.invokeLater(coordenadorDeDialogos::verificar);
    }

    private void atualizarEstadoDosComandos() {
        if (atualizandoTela) {
            return;
        }

        try {
            atualizarEstadoDosComandos(
                    controlador.jogadorDaVez(),
                    controlador.faseAtual());
        } catch (RuntimeException erro) {
            registrar("Não foi possível atualizar os comandos: " + erro.getMessage());
        }
    }

    private void atualizarEstadoDosComandos(JogadorVisao jogadorDaVez, FaseDoTurno fase) {
        int indiceCasa = painelInformacoes.getCasaSelecionada();
        boolean existeSelecao = indiceCasa >= 0;

        boolean podeConstruir = existeSelecao && controlador.podeConstruir(indiceCasa);
        boolean podeVenderMelhoria = existeSelecao && controlador.podeVenderMelhoria(indiceCasa);
        boolean podeVenderAoBanco = existeSelecao && controlador.podeVenderAoBanco(indiceCasa);

        boolean podePagarFianca = fase == FaseDoTurno.AGUARDANDO_DADOS && jogadorDaVez.preso();
        boolean podeUsarCarta = podePagarFianca && jogadorDaVez.cartasDeSaida() > 0;

        boolean podeQuitar = fase == FaseDoTurno.AGUARDANDO_QUITACAO
                && controlador.dividaPendente().map(d -> jogadorDaVez.saldo() >= d.valor()).orElse(false);

        painelComandos.atualizarEstado(new EstadoDosComandos(
                fase,
                podePagarFianca,
                podeUsarCarta,
                podeConstruir,
                podeVenderMelhoria,
                podeVenderAoBanco,
                podeQuitar,
                controlador.podeNegociar()));
    }

    private void registrar(String mensagem) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> registrar(mensagem));
            return;
        }
        painelHistorico.registrar(mensagem);
    }
}
