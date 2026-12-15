package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;

public class PainelInformacoes {
    private JList<String> listaCasas;
    private JList<String> listaJogadores;

    public PainelInformacoes(JList<String> listaCasas, JList<String> listaJogadores) {
        this.listaCasas = listaCasas;
        this.listaJogadores = listaJogadores;
    }

    private JLabel lblTurno = new JLabel("Aguardando partida...", SwingConstants.CENTER);

    public JPanel criarPainelInformacoes() {
        JPanel painelCasas = new JPanel(new BorderLayout());
        painelCasas.setBorder(BorderFactory.createTitledBorder("Casas / propriedades"));
        painelCasas.add(new JScrollPane(listaCasas), BorderLayout.CENTER);

        JPanel painelJogadores = new JPanel(new BorderLayout());
        painelJogadores.setBorder(BorderFactory.createTitledBorder("Jogadores"));
        painelJogadores.add(new JScrollPane(listaJogadores), BorderLayout.CENTER);

        JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
        listas.add(painelCasas);
        listas.add(painelJogadores);

        return listas;
    }

    public JLabel criarPainelTurno() {
        lblTurno.setFont(new Font("Arial", Font.BOLD, 18));

        return lblTurno;
    }
}
