package br.edu.ifpb.donodopedaco.ui;

import java.awt.Component;
import java.awt.GraphicsEnvironment;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JFrame;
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
import br.edu.ifpb.donodopedaco.ui.apresentacao.TextosDaInterface;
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

    private static final Logger LOG = Logger.getLogger(JanelaPrincipal.class.getName());

    private final ControladorDaPartida controlador;
    private final OuvinteDaPartida observadorVisual;

    private final PainelInformacoes painelInformacoes;
    private final PainelHistorico painelHistorico;
    private final PainelComandos painelComandos;
    private final PainelTabuleiro painelTabuleiro;

    private final DialogosDaPartida dialogos;
    private final CoordenadorDeDialogos coordenadorDeDialogos;

    private final TextosDaInterface textos = new TextosDaInterface();
    private boolean atualizandoTela;

    public JanelaPrincipal(ControladorDaPartida controlador) {
        this(controlador, DialogosSwing::new);
    }

    /** Permite trocar os diálogos (por exemplo, em testes que não abrem janelas). */
    JanelaPrincipal(ControladorDaPartida controlador, Function<Component, DialogosDaPartida> criarDialogos) {
        super(new TextosDaInterface().tituloDaJanela(FaseDoTurno.AGUARDANDO_DADOS));

        if (controlador == null) {
            throw new IllegalArgumentException("O controlador da partida não pode ser nulo.");
        }

        this.controlador = controlador;

        painelInformacoes = new PainelInformacoes();
        painelHistorico = new PainelHistorico();

        dialogos = criarDialogos.apply(this);
        coordenadorDeDialogos = new CoordenadorDeDialogos(controlador, dialogos, this::executarAcao);

        painelComandos = new PainelComandos(
                new AcoesDaPartida(controlador, dialogos),
                painelInformacoes::getCasaSelecionada,
                this::executarAcao,
                coordenadorDeDialogos::perguntarNovamente);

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
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE); // quem fecha é fecharSePuder()
        DimensionamentoDaJanela.Tamanho tamanho = new DimensionamentoDaJanela()
                .calcular(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds());
        setMinimumSize(tamanho.minimo());
        setSize(tamanho.inicial());
        setLocationRelativeTo(null);
        setContentPane(painelTabuleiro);
    }

    private void configurarEventosDaInterface() {
        painelInformacoes.adicionarOuvinteDeSelecao(this::aoSelecionarCasa);
        painelTabuleiro.aoClicarNaCasa(painelInformacoes::selecionarCasa);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent evento) {
                fecharSePuder();
            }

            @Override
            public void windowClosed(WindowEvent evento) {
                controlador.removerOuvinte(observadorVisual);
            }
        });
    }

    private void fecharSePuder() {
        if (new EncerramentoDaJanela(dialogos).podeFechar(controlador.faseAtual())) {
            dispose();
        }
    }

    private void aoSelecionarCasa(ListSelectionEvent evento) {
        if (evento.getValueIsAdjusting() || painelInformacoes.estaAtualizandoListas()) {
            return;
        }
        painelTabuleiro.destacarCasa(painelInformacoes.getCasaSelecionada());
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

            LOG.log(Level.WARNING, "Ação não realizada", erro);
            registrar("Ação não realizada: " + mensagem);
            dialogos.avisarAcaoNaoRealizada(mensagem);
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

            boolean encerrada = fase == FaseDoTurno.FIM_DE_PARTIDA;
            painelTabuleiro.atualizar(casas, jogadores, encerrada ? null : jogadorDaVez);
            painelTabuleiro.destacarCasa(painelInformacoes.getCasaSelecionada());
            setTitle(textos.tituloDaJanela(fase));
            atualizarEstadoDosComandos(fase);
        } catch (RuntimeException erro) {
            LOG.log(Level.WARNING, "Não foi possível atualizar a interface", erro);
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
            atualizarEstadoDosComandos(controlador.faseAtual());
        } catch (RuntimeException erro) {
            LOG.log(Level.WARNING, "Não foi possível atualizar os comandos", erro);
            registrar("Não foi possível atualizar os comandos: " + erro.getMessage());
        }
    }

    private void atualizarEstadoDosComandos(FaseDoTurno fase) {
        int indiceCasa = painelInformacoes.getCasaSelecionada();
        boolean existeSelecao = indiceCasa >= 0;

        boolean podeConstruir = existeSelecao && controlador.podeConstruir(indiceCasa);
        boolean podeVenderMelhoria = existeSelecao && controlador.podeVenderMelhoria(indiceCasa);
        boolean podeVenderAoBanco = existeSelecao && controlador.podeVenderAoBanco(indiceCasa);

        painelComandos.atualizarEstado(new EstadoDosComandos(
                fase,
                controlador.podePagarFianca(),
                controlador.podeUsarCartaDeSaida(),
                podeConstruir,
                podeVenderMelhoria,
                podeVenderAoBanco,
                controlador.podeQuitarDivida(),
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
