package br.edu.ifpb.donodopedaco.ui.dialogos;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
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

/** Escolha de 2 a 6 jogadores e do modo de fim. Erros são mostrados sem fechar o diálogo. */
public class DialogoDeInicio {

    private final String[] nomesPadrao = {"Ana", "Bruno", "Carla", "Diego", "Elisa", "Fábio"};
    private final String[] personagensPadrao = {"Chapéu", "Carro", "Cachorro", "Navio", "Sapato", "Ferro"};
    private final List<JTextField> nomes = new ArrayList<>();
    private final List<JTextField> personagens = new ArrayList<>();
    private final JSpinner quantidade = new JSpinner(new SpinnerNumberModel(3, 2, 6, 1));
    private final JRadioButton semLimite = new JRadioButton("Sem limite", true);
    private final JRadioButton comLimite = new JRadioButton("Com limite de rodadas:");
    private final JTextField rodadas = new JTextField("15", 4);
    private final FormularioDeInicio formulario = new FormularioDeInicio();
    private ConfiguracaoDaPartida escolhida;

    /** Vazio se o usuário fechar ou cancelar. */
    public Optional<ConfiguracaoDaPartida> mostrar() {
        JDialog dialogo = new JDialog((Frame) null, "Dono do Pedaço - nova partida", true);
        dialogo.setContentPane(criarConteudo(dialogo));
        dialogo.pack();
        dialogo.setLocationRelativeTo(null);
        dialogo.setVisible(true);
        dialogo.dispose();
        return Optional.ofNullable(escolhida);
    }

    private JPanel criarConteudo(JDialog dialogo) {
        JPanel jogadores = new JPanel(new GridLayout(0, 2, 6, 4));
        jogadores.add(new JLabel("Nome"));
        jogadores.add(new JLabel("Personagem"));
        for (int i = 0; i < nomesPadrao.length; i++) {
            nomes.add(new JTextField(nomesPadrao[i], 12));
            personagens.add(new JTextField(personagensPadrao[i], 12));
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

        JButton iniciar = new JButton("Iniciar");
        JButton cancelar = new JButton("Cancelar");
        iniciar.addActionListener(e -> confirmar(dialogo));
        cancelar.addActionListener(e -> dialogo.setVisible(false));
        dialogo.getRootPane().setDefaultButton(iniciar);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        botoes.add(cancelar);
        botoes.add(iniciar);

        JPanel base = new JPanel(new GridLayout(2, 1));
        base.add(modo);
        base.add(botoes);

        JPanel conteudo = new JPanel(new BorderLayout(8, 8));
        conteudo.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        conteudo.add(topo, BorderLayout.NORTH);
        conteudo.add(jogadores, BorderLayout.CENTER);
        conteudo.add(base, BorderLayout.SOUTH);
        return conteudo;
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
