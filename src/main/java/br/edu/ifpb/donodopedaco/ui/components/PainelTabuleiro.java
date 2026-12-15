package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import br.edu.ifpb.donodopedaco.ui.components.PainelTabuleiro;

public class PainelTabuleiro extends JFrame {
        private JLabel[] casas;

        private PainelInformacoes painelInformacoes;
        private PainelHistorico painelHistorico;
        private PainelComandos painelComandos;

        public PainelTabuleiro(PainelComandos painelComandos, PainelHistorico painelHistorico, PainelInformacoes painelInformacoes, JLabel[] casas) {
                this.painelComandos = painelComandos;
                this.painelHistorico = painelHistorico;
                this.painelInformacoes = painelInformacoes;
                this.casas = casas;
        }

        public void criarCasas(JLabel[] casas) {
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

        public void montarTabuleiro() {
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

                JPanel central = new JPanel(new BorderLayout(8, 8));

                central.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
                central.setBackground(new Color(238, 238, 238));

                central.add(painelInformacoes.criarPainelTurno(), BorderLayout.NORTH);

                JPanel meio = new JPanel(new BorderLayout(8, 8));

                meio.add(painelComandos.criarComandos(), BorderLayout.NORTH);
                meio.add(painelInformacoes.criarPainelInformacoes(), BorderLayout.CENTER);

                central.add(meio, BorderLayout.CENTER);

                central.add(painelHistorico.criarPainelHistorico(), BorderLayout.SOUTH);

                return central;
        }

        /*
         * private JPanel criarPainelTabuleiro() {
         * 
         * JPanel central = new JPanel(new BorderLayout(8, 8));
         * central.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
         * central.setBackground(new Color(238, 238, 238));
         * 
         * lblTurno.setFont(new Font("Arial", Font.BOLD, 18));
         * central.add(lblTurno, BorderLayout.NORTH);
         * 
         * JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
         * JPanel painelCasas = new JPanel(new BorderLayout());
         * painelCasas.setBorder(BorderFactory.createTitledBorder("Casas / propriedades"
         * ));
         * painelCasas.add(new JScrollPane(listaCasas), BorderLayout.CENTER);
         * JPanel painelJogadores = new JPanel(new BorderLayout());
         * painelJogadores.setBorder(BorderFactory.createTitledBorder("Jogadores"));
         * painelJogadores.add(new JScrollPane(listaJogadores), BorderLayout.CENTER);
         * listas.add(painelCasas);
         * listas.add(painelJogadores);
         * 
         * JPanel meio = new JPanel(new BorderLayout(8, 8));
         * meio.add(comandos, BorderLayout.NORTH);
         * meio.add(listas, BorderLayout.CENTER);
         * central.add(meio, BorderLayout.CENTER);
         * 
         * areaLog.setEditable(false);
         * areaLog.setLineWrap(true);
         * areaLog.setWrapStyleWord(true);
         * areaLog.setRows(5);
         * JScrollPane scrollLog = new JScrollPane(areaLog);
         * scrollLog.setBorder(BorderFactory.createTitledBorder("Histórico da partida"))
         * ;
         * central.add(scrollLog, BorderLayout.SOUTH);
         * return central;
         * }
         */
}