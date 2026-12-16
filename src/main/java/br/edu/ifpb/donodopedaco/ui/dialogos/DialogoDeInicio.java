package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 * Escolha de 2 a 6 jogadores e do modo de fim. Erros são mostrados sem fechar o
 * diálogo.
 */
public class DialogoDeInicio {

    private final String[] nomesPadrao = { "Pedro", "Matheus", "Barros", "Diego", "Elisa", "Fábio" };
    private final String[] personagensPadrao = { "Chapéu", "Carro", "Cachorro", "Navio", "Sapato", "Ferro" };
    private final List<JTextField> nomes = new ArrayList<>();
    private final List<JTextField> personagens = new ArrayList<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(3,
            ControladorDaPartida.MINIMO_DE_JOGADORES, ControladorDaPartida.MAXIMO_DE_JOGADORES, 1));
    private final JRadioButton semLimite = new JRadioButton("Sem limite", true);
    private final JRadioButton comLimite = new JRadioButton("Com limite de rodadas:");
    private final JTextField rodadas = new JTextField("15", 4);
    private final int larguraMinima = 720;
    private final int alturaMinima = 520;
    private final FormularioDeInicio formulario = new FormularioDeInicio();
    private ConfiguracaoDaPartida escolhida;

    /** Vazio se o usuário encerrar ou fechar o diálogo. */
    public Optional<ConfiguracaoDaPartida> mostrar() {
        JDialog dialogo = new JDialog((Frame) null, "Dono do Pedaço - nova partida", true);
        dialogo.setContentPane(criarConteudo(dialogo));
        dimensionar(dialogo);
        dialogo.setLocationRelativeTo(null);
        dialogo.setVisible(true);
        dialogo.dispose();
        return Optional.ofNullable(escolhida);
    }

    /**
     * Tamanho natural do conteúdo, nunca menor que o mínimo (que cabe em 1366x768).
     */
    void dimensionar(JDialog dialogo) {
        dialogo.pack();
        dialogo.setMinimumSize(new Dimension(larguraMinima, alturaMinima));
        dialogo.setSize(Math.max(dialogo.getWidth(), larguraMinima), Math.max(dialogo.getHeight(), alturaMinima));
    }

    JPanel criarConteudo(JDialog dialogo) {
        JPanel jogadores = new JPanel(new GridLayout(0, 2, 8, 8));
        jogadores.add(new JLabel("Nome"));
        jogadores.add(new JLabel("Personagem"));
        for (int i = 0; i < nomesPadrao.length; i++) {
            nomes.add(new JTextField(nomesPadrao[i], 18));
            personagens.add(new JTextField(personagensPadrao[i], 18));
            jogadores.add(nomes.get(i));
            jogadores.add(personagens.get(i));
        }
        quantidade.addChangeListener(e -> habilitarLinhas());
        habilitarLinhas();

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Quantidade de jogadores:"));
        topo.add(quantidade);

        ButtonGroup grupo = new ButtonGroup();
        grupo.add(semLimite);
        grupo.add(comLimite);
        JPanel modo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        modo.add(semLimite);
        modo.add(comLimite);
        modo.add(rodadas);
        semLimite.addActionListener(e -> atualizarCampoDeRodadas());
        comLimite.addActionListener(e -> {
            atualizarCampoDeRodadas();
            rodadas.requestFocusInWindow();
        });
        atualizarCampoDeRodadas();

        JButton iniciar = new JButton("Iniciar");
        JButton encerrar = new JButton("Encerrar");
        iniciar.addActionListener(e -> confirmar(dialogo));
        encerrar.addActionListener(e -> dialogo.setVisible(false));
        dialogo.getRootPane().setDefaultButton(iniciar);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(encerrar);
        botoes.add(iniciar);

        JPanel base = new JPanel(new GridLayout(2, 1));
        base.add(modo);
        base.add(botoes);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(jogadores, BorderLayout.CENTER);
        conteudo.add(base, BorderLayout.SOUTH);
        aumentarFonte(conteudo);
        return conteudo;
    }

    /** O número de rodadas só pode ser editado quando há limite. */
    private void atualizarCampoDeRodadas() {
        rodadas.setEnabled(comLimite.isSelected());
    }

    private void aumentarFonte(Component componente) {
        Font fonte = componente.getFont();
        if (fonte != null) {
            componente.setFont(fonte.deriveFont(fonte.getSize2D() + 2));
        }
        if (componente instanceof Container container) {
            for (Component filho : container.getComponents()) {
                aumentarFonte(filho);
            }
        }
    }

    private void habilitarLinhas() {
        int total = (Integer) quantidade.getValue();
        for (int i = 0; i < nomes.size(); i++) {
            nomes.get(i).setEnabled(i < total);
            personagens.get(i).setEnabled(i < total);
        }
    }

    private void confirmar(JDialog dialogo) {
        int total = (Integer) quantidade.getValue();
        try {
            escolhida = formulario.montar(
                    nomes.subList(0, total).stream().map(JTextField::getText).toList(),
                    personagens.subList(0, total).stream().map(JTextField::getText).toList(),
                    comLimite.isSelected(), rodadas.getText());
            dialogo.setVisible(false);
        } catch (IllegalArgumentException erro) {
            JOptionPane.showMessageDialog(dialogo, erro.getMessage(), "Verifique os dados",
                    JOptionPane.WARNING_MESSAGE);
        }
    }
}
