package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/**
 * Componente responsável exclusivamente pela apresentação do histórico.
 */
public class PainelHistorico extends JPanel {

    private final JTextArea areaHistorico;

    public PainelHistorico() {
        super(new BorderLayout());

        areaHistorico = new JTextArea(5, 40);
        areaHistorico.setEditable(false);
        areaHistorico.setLineWrap(true);
        areaHistorico.setWrapStyleWord(true);

        JScrollPane rolagem = new JScrollPane(areaHistorico);
        rolagem.setBorder(BorderFactory.createTitledBorder("Histórico da partida"));
        add(rolagem, BorderLayout.CENTER);
    }

    public void registrar(String mensagem) {
        areaHistorico.append(mensagem + System.lineSeparator());
        areaHistorico.setCaretPosition(areaHistorico.getDocument().getLength());
    }

    public void limpar() {
        areaHistorico.setText("");
    }
}
