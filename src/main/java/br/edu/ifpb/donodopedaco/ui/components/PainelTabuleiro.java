package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;

/**
 * Componente visual do tabuleiro. Não é uma janela: pode ser incorporado
 * em qualquer contêiner Swing.
 */
public class PainelTabuleiro extends JPanel {

    private static final int QUANTIDADE_CASAS = 40;

    private final JLabel[] casas = new JLabel[QUANTIDADE_CASAS];
    private final Color[] coresJogadores = {
            new Color(220, 60, 60),
            new Color(50, 100, 220),
            new Color(40, 160, 80),
            new Color(180, 100, 210),
            new Color(230, 150, 30),
            new Color(30, 160, 170)
    };

    public PainelTabuleiro(
            PainelComandos painelComandos,
            PainelHistorico painelHistorico,
            PainelInformacoes painelInformacoes) {

        super(new GridBagLayout());

        if (painelComandos == null || painelHistorico == null || painelInformacoes == null) {
            throw new IllegalArgumentException("Os painéis internos do tabuleiro são obrigatórios.");
        }

        criarCasas();
        montarTabuleiro(painelComandos, painelHistorico, painelInformacoes);
    }

    private void criarCasas() {
        for (int i = 0; i < casas.length; i++) {
            JLabel casa = new JLabel(
                    "<html><div style='text-align:center'><b>" + (i + 1) + "</b></div></html>",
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

    private void montarTabuleiro(
            PainelComandos painelComandos,
            PainelHistorico painelHistorico,
            PainelInformacoes painelInformacoes) {

        setBackground(new Color(225, 225, 215));

        GridBagConstraints restricoes = new GridBagConstraints();
        restricoes.fill = GridBagConstraints.BOTH;
        restricoes.weightx = 1;
        restricoes.weighty = 1;

        // Parte superior: casas 1 a 11.
        for (int i = 0; i <= 10; i++) {
            adicionarCasa(restricoes, i, i, 0);
        }

        // Lateral direita: casas 12 a 20.
        for (int i = 11; i <= 19; i++) {
            adicionarCasa(restricoes, i, 10, i - 10);
        }

        // Parte inferior: casas 21 a 31.
        for (int i = 20; i <= 30; i++) {
            adicionarCasa(restricoes, i, 30 - i, 10);
        }

        // Lateral esquerda: casas 32 a 40.
        for (int i = 31; i <= 39; i++) {
            adicionarCasa(restricoes, i, 0, 40 - i);
        }

        GridBagConstraints centro = (GridBagConstraints) restricoes.clone();
        centro.gridx = 1;
        centro.gridy = 1;
        centro.gridwidth = 9;
        centro.gridheight = 9;
        centro.weightx = 8;
        centro.weighty = 8;

        add(criarPainelCentral(painelComandos, painelHistorico, painelInformacoes), centro);
    }

    private void adicionarCasa(GridBagConstraints base, int indice, int x, int y) {
        GridBagConstraints restricoes = (GridBagConstraints) base.clone();
        restricoes.gridx = x;
        restricoes.gridy = y;
        restricoes.gridwidth = 1;
        restricoes.gridheight = 1;
        restricoes.weightx = 1;
        restricoes.weighty = 1;
        add(casas[indice], restricoes);
    }

    private JPanel criarPainelCentral(
            PainelComandos painelComandos,
            PainelHistorico painelHistorico,
            PainelInformacoes painelInformacoes) {

        JPanel central = new JPanel(new BorderLayout(8, 8));
        central.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        central.setBackground(new Color(238, 238, 238));

        JPanel meio = new JPanel(new BorderLayout(8, 8));
        meio.add(painelComandos, BorderLayout.NORTH);
        meio.add(painelInformacoes, BorderLayout.CENTER);

        central.add(meio, BorderLayout.CENTER);
        central.add(painelHistorico, BorderLayout.SOUTH);

        return central;
    }

    /**
     * Atualiza os nomes dos jogadores em suas respectivas casas.
     * JogadorVisao.posicao() utiliza o índice da casa no tabuleiro.
     */
    public void atualizarPosicoes(List<JogadorVisao> jogadores) {
        StringBuilder[] ocupantes = new StringBuilder[QUANTIDADE_CASAS];

        for (int i = 0; i < ocupantes.length; i++) {
            ocupantes[i] = new StringBuilder();
        }

        for (int i = 0; i < jogadores.size(); i++) {
            JogadorVisao jogador = jogadores.get(i);
            int indiceCasa = jogador.posicao();

            if (indiceCasa < 0 || indiceCasa >= QUANTIDADE_CASAS) {
                continue;
            }

            if (ocupantes[indiceCasa].length() > 0) {
                ocupantes[indiceCasa].append("<br>");
            }

            Color cor = coresJogadores[i % coresJogadores.length];
            String corHex = String.format(
                    "#%02X%02X%02X", cor.getRed(), cor.getGreen(), cor.getBlue());

            ocupantes[indiceCasa].append("<span style='color:")
                    .append(corHex)
                    .append("'>")
                    .append(escaparHtml(jogador.nome()))
                    .append("</span>");
        }

        for (int i = 0; i < casas.length; i++) {
            casas[i].setText(
                    "<html><div style='text-align:center'><b>" + (i + 1) + "</b><br>"
                            + ocupantes[i] + "</div></html>");
        }
    }

    private String escaparHtml(String texto) {
        return texto.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\"", "&quot;");
    }
}
