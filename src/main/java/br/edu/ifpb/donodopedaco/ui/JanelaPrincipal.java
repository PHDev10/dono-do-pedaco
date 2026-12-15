package br.edu.ifpb.donodopedaco.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.lang.reflect.Method;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.ui.components.PainelComandos;
import br.edu.ifpb.donodopedaco.ui.components.PainelHistorico;
import br.edu.ifpb.donodopedaco.ui.components.PainelInformacoes;
import br.edu.ifpb.donodopedaco.ui.components.PainelTabuleiro;

public class JanelaPrincipal extends JFrame {

    private final ControladorDaPartida controlador;
    private final JLabel[] casas = new JLabel[40];
    private final JLabel lblTurno = new JLabel("Aguardando partida...", SwingConstants.CENTER);
    private final DefaultListModel<String> modeloCasas = new DefaultListModel<>();
    private final DefaultListModel<String> modeloJogadores = new DefaultListModel<>();
    private final JList<String> listaCasas = new JList<>(modeloCasas);
    private final JList<String> listaJogadores = new JList<>(modeloJogadores);
    private final JTextArea areaLog = new JTextArea();
    private boolean atualizando;

    private JButton btnLancarDados;
    private JButton btnComprar;
    private JButton btnRecusarCompra;
    private JButton btnEncerrarTurno;
    private JButton btnSairPrisao;
    private JButton btnUsarCarta;
    private JButton btnConstruir;
    private JButton btnVenderMelhoria;
    private JButton btnVenderBanco;

    private PainelInformacoes painelInformacoes;
    private PainelHistorico painelHistorico;
    private PainelComandos painelComandos;
    private PainelTabuleiro painelTabuleiro;

    public JanelaPrincipal(ControladorDaPartida controlador) {
        painelComandos = new PainelComandos(controlador, listaCasas);
        painelHistorico = new PainelHistorico(areaLog);
        painelInformacoes = new PainelInformacoes(listaCasas, listaJogadores);

        painelTabuleiro = new PainelTabuleiro(painelComandos, painelHistorico, painelInformacoes, casas);

        if (controlador == null) {
            throw new IllegalArgumentException("O controlador da partida não pode ser nulo.");
        }
        this.controlador = controlador;
        configurarJanela();
        criarPainelTabuleiro();
        atualizarTela();
    }

    private void configurarJanela() {
        setTitle("Dono do Pedaço");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 850));
        setSize(1200, 950);
        setLocationRelativeTo(null);
    }

    private void criarPainelTabuleiro() {
        painelTabuleiro.criarCasas(casas);
        painelTabuleiro.montarTabuleiro();
    }

    private void atualizarEstadoBotoes() {

        FaseDoTurno fase = controlador.faseAtual();

        boolean aguardandoDados = fase == FaseDoTurno.AGUARDANDO_DADOS;

        boolean aguardandoCompra = fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA;

        boolean aguardandoFim = fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;

        btnLancarDados.setEnabled(aguardandoDados);

        btnComprar.setEnabled(aguardandoCompra);
        btnRecusarCompra.setEnabled(aguardandoCompra);

        btnEncerrarTurno.setEnabled(aguardandoFim);

        // Verifica se existe uma casa selecionada.
        int selecionada = listaCasas.getSelectedIndex();

        boolean existeSelecao = selecionada >= 0;

        // Só consulta o controlador quando existe uma seleção válida.
        btnConstruir.setEnabled(
                existeSelecao && controlador.podeConstruir(selecionada));

        btnVenderMelhoria.setEnabled(
                existeSelecao && controlador.podeVenderMelhoria(selecionada));

        btnVenderBanco.setEnabled(
                existeSelecao && controlador.podeVenderAoBanco(selecionada));

        // Por enquanto, deixe essas ações desativadas
        // até implementar suas condições específicas.
        btnSairPrisao.setEnabled(false);
        btnUsarCarta.setEnabled(false);
    }

    private void executarAcao(String[] nomesMetodos) {
        try {

            painelComandos.setIndex(listaCasas::getSelectedIndex);

            boolean executou = false;
            for (String nome : nomesMetodos) {
                Method metodo = localizarMetodo(nome);
                if (metodo != null) {
                    metodo.setAccessible(true);
                    metodo.invoke(controlador);
                    executou = true;
                    break;
                }
            }
            if (!executou) {
                throw new NoSuchMethodException("Nenhum método correspondente foi encontrado no controlador: "
                        + String.join(", ", nomesMetodos));
            }
            registrar("Ação executada: " + nomesMetodos[0]);
            atualizarTela();
        } catch (Exception ex) {
            Throwable causa = ex.getCause() == null ? ex : ex.getCause();
            registrar("Não foi possível executar a ação: " + causa.getMessage());
            JOptionPane.showMessageDialog(this, causa.getMessage(), "Ação não realizada", JOptionPane.WARNING_MESSAGE);
        }
    }

    private Method localizarMetodo(String nome) {
        for (Method metodo : controlador.getClass().getMethods()) {
            if (metodo.getName().equals(nome) && metodo.getParameterCount() == 0)
                return metodo;
        }
        for (Method metodo : controlador.getClass().getDeclaredMethods()) {
            if (metodo.getName().equals(nome) && metodo.getParameterCount() == 0)
                return metodo;
        }
        return null;
    }

    public void atualizarTela() {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(this::atualizarTela);
            return;
        }

        if (atualizando)
            return;

        atualizando = true;

        try {
            atualizarCasasDoTabuleiro();
            atualizarListas();
            atualizarEstadoBotoes();

        } finally {
            atualizando = false;
        }
    }

    private void atualizarCasasDoTabuleiro() {

        StringBuilder[] jogadoresNasCasas = new StringBuilder[40];

        // Inicializa as casas com seus identificadores.
        for (int i = 0; i < casas.length; i++) {
            jogadoresNasCasas[i] = new StringBuilder();
        }

        Object jogadores = invocarSemArgumentos(
                "jogadores", "getJogadores", "participantes");

        if (jogadores instanceof Iterable<?>) {

            int indiceJogador = 0;

            for (Object jogador : (Iterable<?>) jogadores) {

                Object posicao = invocarNoObjeto(
                        jogador, "posicao", "getPosicao", "casaAtual");

                Object nome = invocarNoObjeto(
                        jogador, "nome", "getNome");

                if (posicao instanceof Number) {

                    int indice = ((Number) posicao).intValue();

                    if (indice >= 0 && indice < casas.length) {

                        String nomeJogador = nome == null
                                ? "Jogador"
                                : nome.toString();

                        Color cor = coresJogadores[indiceJogador % coresJogadores.length];

                        String corHex = String.format(
                                "#%02X%02X%02X",
                                cor.getRed(),
                                cor.getGreen(),
                                cor.getBlue());

                        if (jogadoresNasCasas[indice].length() > 0) {
                            jogadoresNasCasas[indice].append("<br>");
                        }

                        jogadoresNasCasas[indice].append(
                                "<span style='color:" + corHex + "'>"
                                        + escaparHtml(nomeJogador)
                                        + "</span>");
                    }
                }

                indiceJogador++;
            }
        }

        // Atualiza o visual de cada casa.
        for (int i = 0; i < casas.length; i++) {

            String texto = "<html>"
                    + "<div style='text-align:center'>"
                    + "<b>" + (i + 1) + "</b>"
                    + "<br>"
                    + jogadoresNasCasas[i]
                    + "</div>"
                    + "</html>";

            casas[i].setText(texto);
            casas[i].setBackground(new Color(245, 245, 235));
        }

        Object vez = invocarSemArgumentos(
                "jogadorDaVez", "getJogadorDaVez", "jogadorAtual");

        Object nome = vez == null
                ? null
                : invocarNoObjeto(vez, "nome", "getNome");

        lblTurno.setText(
                nome == null ? "Dono do Pedaço" : "Vez de: " + nome);
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }

    private void atualizarListas() {

        Object casasPartida = invocarSemArgumentos("casas", "getCasas");

        modeloCasas.clear();

        if (casasPartida instanceof Iterable<?>) {
            for (Object casa : (Iterable<?>) casasPartida) {
                modeloCasas.addElement(
                        formatarInformacoes(casa));
            }
        }

        Object jogadores = invocarSemArgumentos(
                "jogadores", "getJogadores", "participantes");

        modeloJogadores.clear();

        if (jogadores instanceof Iterable<?>) {
            for (Object jogador : (Iterable<?>) jogadores) {
                modeloJogadores.addElement(
                        formatarInformacoes(jogador));
            }
        }
    }

    private String formatarInformacoes(Object objeto) {

        if (objeto == null) {
            return "";
        }

        return objeto.toString()
                .replaceAll("([\\wÀ-ÿ]+)=", "$1: ")
                .replace("{", "")
                .replace("}", "");
    }

    private Object invocarSemArgumentos(String... nomes) {
        for (String nome : nomes) {
            Method metodo = localizarMetodo(nome);
            if (metodo != null) {
                try {
                    metodo.setAccessible(true);
                    return metodo.invoke(controlador);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private Object invocarNoObjeto(Object alvo, String... nomes) {
        if (alvo == null)
            return null;
        for (String nome : nomes) {
            for (Method metodo : alvo.getClass().getMethods()) {
                if (metodo.getName().equals(nome) && metodo.getParameterCount() == 0) {
                    try {
                        return metodo.invoke(alvo);
                    } catch (Exception ignored) {
                    }
                }
            }
        }
        return null;
    }

    public void registrar(String mensagem) {
        if (!SwingUtilities.isEventDispatchThread()) {
            SwingUtilities.invokeLater(() -> registrar(mensagem));
            return;
        }
        areaLog.append(mensagem + System.lineSeparator());
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    private final Color[] coresJogadores = {
            new Color(220, 60, 60), // Vermelho
            new Color(50, 100, 220), // Azul
            new Color(40, 160, 80), // Verde
            new Color(180, 100, 210), // Roxo
            new Color(230, 150, 30), // Laranja
            new Color(30, 160, 170) // Ciano
    };
}