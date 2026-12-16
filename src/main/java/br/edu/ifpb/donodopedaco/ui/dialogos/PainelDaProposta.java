package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import java.util.stream.Collectors;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** A proposta com um item por linha e rolagem, para não estourar a tela com muitas propriedades. */
class PainelDaProposta extends JPanel {

    private static final int LARGURA = 520;
    private static final int ALTURA_MAXIMA = 260;

    private final JTextArea itens = new JTextArea();

    PainelDaProposta(PropostaVisao proposta) {
        super(new BorderLayout(8, 8));
        itens.setText(proposta.proponente() + " oferece:\n" + emLinhas(proposta.oferece())
                + "\n\nPede em troca:\n" + emLinhas(proposta.pede()));
        itens.setEditable(false);
        itens.setFocusable(false);
        itens.setOpaque(false);
        itens.setLineWrap(true);
        itens.setWrapStyleWord(true);
        itens.setCaretPosition(0);
        itens.setSize(LARGURA - 30, Short.MAX_VALUE); // a altura natural depende da largura da quebra

        JScrollPane rolagem = new JScrollPane(itens);
        rolagem.setPreferredSize(new Dimension(LARGURA,
                Math.min(ALTURA_MAXIMA, itens.getPreferredSize().height + 4)));
        add(rolagem, BorderLayout.CENTER);
        add(new JLabel(proposta.destinatario() + ", você aceita?"), BorderLayout.SOUTH);
    }

    String texto() {
        return itens.getText();
    }

    private String emLinhas(List<String> descricoes) {
        return descricoes.stream().map(descricao -> "• " + descricao).collect(Collectors.joining("\n"));
    }
}
