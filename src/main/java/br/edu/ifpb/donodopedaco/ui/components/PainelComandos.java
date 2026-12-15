package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.GridLayout;
import java.util.function.IntSupplier;

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;

public class PainelComandos {
    private JButton btnLancarDados;
    private JButton btnComprar;
    private JButton btnRecusarCompra;
    private JButton btnEncerrarTurno;
    private JButton btnSairPrisao;
    private JButton btnUsarCarta;
    private JButton btnConstruir;
    private JButton btnVenderMelhoria;
    private JButton btnVenderBanco;

    private JList<String> listaCasas;

    private ControladorDaPartida controlador = new ControladorDaPartida();

    private IntSupplier index;

    public PainelComandos(ControladorDaPartida controlador, JList<String> listaCasas) {
        this.controlador = controlador;
        this.listaCasas = listaCasas;
    }

    public void setIndex(IntSupplier index) {
        this.index = index;
    }

    public IntSupplier getIndex() {
        return index;
    }

    private JButton botaoComSelecao(String texto, IntSupplier obterIndice,
            java.util.function.IntConsumer acao) {
        JButton botao = new JButton(texto);

        botao.addActionListener(e -> {
            try {
                int indice = obterIndice.getAsInt();

                if (indice < 0) {
                    JOptionPane.showMessageDialog(
                            null,
                            "Selecione uma casa primeiro!",
                            "Atenção",
                            JOptionPane.WARNING_MESSAGE);
                    return;
                }

                acao.accept(indice);

            } catch (Exception ex) {
                JOptionPane.showMessageDialog(
                        null,
                        ex.getMessage(),
                        "Ação não realizada",
                        JOptionPane.WARNING_MESSAGE);
            }
        });

        return botao;
    }

    public JPanel criarComandos() {
        JPanel comandos = new JPanel(new GridLayout(3, 3, 7, 7));

        btnLancarDados = botao("Lançar dados", controlador::lancarDados);
        btnComprar = botao("Comprar", controlador::comprarPropriedade);
        btnRecusarCompra = botao("Recusar compra", controlador::recusarCompra);
        btnEncerrarTurno = botao("Encerrar turno", controlador::encerrarTurno);
        btnSairPrisao = botao("Sair da prisão", controlador::pagarFianca);
        btnUsarCarta = botao("Usar carta", controlador::usarCartaDeSaida);
        btnConstruir = botaoComSelecao(
                "Construir",
                listaCasas::getSelectedIndex,
                controlador::construir);

        btnVenderMelhoria = botaoComSelecao(
                "Vender melhoria",
                listaCasas::getSelectedIndex,
                controlador::venderMelhoria);

        btnVenderBanco = botaoComSelecao(
                "Vender ao banco",
                listaCasas::getSelectedIndex,
                controlador::venderAoBanco);

        comandos.add(btnLancarDados);
        comandos.add(btnComprar);
        comandos.add(btnRecusarCompra);
        comandos.add(btnEncerrarTurno);
        comandos.add(btnSairPrisao);
        comandos.add(btnUsarCarta);
        comandos.add(btnConstruir);
        comandos.add(btnVenderMelhoria);
        comandos.add(btnVenderBanco);

        return comandos;
    }

    private JButton botao(String texto, Runnable acao) {
        JButton botao = new JButton(texto);
        botao.addActionListener(e -> acao.run());
        return botao;
    }

}
