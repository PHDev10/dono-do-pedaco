package br.edu.ifpb.donodopedaco.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.lang.reflect.Method;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;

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

    public JanelaPrincipal(ControladorDaPartida controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("O controlador da partida não pode ser nulo.");
        }
        this.controlador = controlador;
        configurarJanela();
        criarCasas();
        montarTabuleiro();
        atualizarTela();
    }

    private void configurarJanela() {
        setTitle("Dono do Pedaço");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 850));
        setSize(1200, 950);
        setLocationRelativeTo(null);
    }

    private void criarCasas() {
        for (int i = 0; i < casas.length; i++) {
            JLabel casa = new JLabel(
                    "<html><div style='text-align:center'>"
                            + "<b>" + (i + 1) + "</b>"
                            + "</div></html>",
                    SwingConstants.CENTER);

            casa.setOpaque(true);
            casa.setBackground(new Color(245, 245, 235));
            casa.setBorder(BorderFactory.createLineBorder(Color.BLACK));
            casa.setFont(new Font("Arial", Font.PLAIN, 11));
            casa.setPreferredSize(new Dimension(76, 66));
            casa.setToolTipText("Posição " + (i + 1));

            casas[i] = casa;
        }
    }

    private void montarTabuleiro() {
        JPanel tabuleiro = new JPanel(new GridBagLayout());
        tabuleiro.setBackground(new Color(225, 225, 215));
        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weightx = 1;
        c.weighty = 1;

        // Parte superior: casas 1 a 11.
        for (int i = 0; i <= 10; i++)
            adicionarCasa(tabuleiro, c, i, i, 0);
        // Lateral direita: casas 12 a 20.
        for (int i = 11; i <= 19; i++)
            adicionarCasa(tabuleiro, c, i, 10, i - 10);
        // Parte inferior, da direita para a esquerda: casas 21 a 31.
        for (int i = 20; i <= 30; i++)
            adicionarCasa(tabuleiro, c, i, 30 - i, 10);
        // Lateral esquerda, de baixo para cima: casas 32 a 40.
        for (int i = 31; i <= 39; i++)
            adicionarCasa(tabuleiro, c, i, 0, 40 - i);

        c.gridx = 1;
        c.gridy = 1;
        c.gridwidth = 9;
        c.gridheight = 9;
        c.weightx = 8;
        c.weighty = 8;
        tabuleiro.add(criarPainelCentral(), c);

        setContentPane(tabuleiro);
    }

    private void adicionarCasa(JPanel tabuleiro, GridBagConstraints base, int indice, int x, int y) {
        GridBagConstraints c = (GridBagConstraints) base.clone();
        c.gridx = x;
        c.gridy = y;
        c.gridwidth = 1;
        c.gridheight = 1;
        c.weightx = 1;
        c.weighty = 1;
        tabuleiro.add(casas[indice], c);
    }

    private JPanel criarPainelCentral() {

        JPanel comandos = new JPanel(new GridLayout(3, 3, 7, 7));

        btnLancarDados = botao("Lançar dados", new String[] { "lancarDados" });
        btnComprar = botao("Comprar", new String[] { "comprarPropriedade" });
        btnRecusarCompra = botao("Recusar compra", new String[] { "recusarCompra" });
        btnEncerrarTurno = botao("Encerrar turno", new String[] { "encerrarTurno" });
        btnSairPrisao = botao("Sair da prisão", new String[] { "sairDaPrisao" });
        btnUsarCarta = botao("Usar carta", new String[] { "usarCarta" });
        btnConstruir = botao("Construir", new String[] { "construirMelhoria" });
        btnVenderMelhoria = botao("Vender melhoria", new String[] { "venderMelhoria" });
        btnVenderBanco = botao("Vender ao banco", new String[] { "venderAoBanco" });

        comandos.add(btnLancarDados);
        comandos.add(btnComprar);
        comandos.add(btnRecusarCompra);
        comandos.add(btnEncerrarTurno);
        comandos.add(btnSairPrisao);
        comandos.add(btnUsarCarta);
        comandos.add(btnConstruir);
        comandos.add(btnVenderMelhoria);
        comandos.add(btnVenderBanco);

        JPanel central = new JPanel(new BorderLayout(8, 8));
        central.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        central.setBackground(new Color(238, 238, 238));

        lblTurno.setFont(new Font("Arial", Font.BOLD, 18));
        central.add(lblTurno, BorderLayout.NORTH);

        JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
        JPanel painelCasas = new JPanel(new BorderLayout());
        painelCasas.setBorder(BorderFactory.createTitledBorder("Casas / propriedades"));
        painelCasas.add(new JScrollPane(listaCasas), BorderLayout.CENTER);
        JPanel painelJogadores = new JPanel(new BorderLayout());
        painelJogadores.setBorder(BorderFactory.createTitledBorder("Jogadores"));
        painelJogadores.add(new JScrollPane(listaJogadores), BorderLayout.CENTER);
        listas.add(painelCasas);
        listas.add(painelJogadores);

        JPanel meio = new JPanel(new BorderLayout(8, 8));
        meio.add(comandos, BorderLayout.NORTH);
        meio.add(listas, BorderLayout.CENTER);
        central.add(meio, BorderLayout.CENTER);

        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);
        areaLog.setRows(5);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Histórico da partida"));
        central.add(scrollLog, BorderLayout.SOUTH);
        return central;
    }

    private JButton botao(String texto, String[] nomesMetodos) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> executarAcao(nomesMetodos));
        return botao;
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