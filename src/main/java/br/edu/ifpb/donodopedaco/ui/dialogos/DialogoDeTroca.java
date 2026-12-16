package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/** Formulário de proposta: destinatário e, para cada lado, dinheiro, propriedades e cartas. */
public class DialogoDeTroca {

    private final OpcoesDeTroca opcoes;
    private final JPanel campos = new JPanel(new BorderLayout(8, 8));
    private final JComboBox<String> destinatario;
    private final LadoDaTroca oferta = new LadoDaTroca();
    private final LadoDaTroca pedido = new LadoDaTroca();

    public DialogoDeTroca(OpcoesDeTroca opcoes) {
        this.opcoes = opcoes;
        this.destinatario = new JComboBox<>(
                opcoes.destinatarios().stream().map(JogadorVisao::nome).toArray(String[]::new));
        oferta.mostrarBensDe(opcoes.proponente(), opcoes.casas());
        mostrarBensDoDestinatario();
        destinatario.addActionListener(e -> mostrarBensDoDestinatario());

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topo.add(new JLabel("Destinatário:"));
        topo.add(destinatario);
        JPanel lados = new JPanel(new GridLayout(1, 2, 8, 8));
        lados.add(oferta.painel());
        lados.add(pedido.painel());
        campos.add(topo, BorderLayout.NORTH);
        campos.add(lados, BorderLayout.CENTER);
    }

    /** Repete o formulário enquanto houver valor inválido; vazio se o usuário cancelar. */
    public Optional<PedidoDeTroca> mostrar(Component pai) {
        while (JOptionPane.showConfirmDialog(pai, campos, "Propor troca", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION) {
            try {
                return Optional.of(montarPedido());
            } catch (IllegalArgumentException erro) {
                JOptionPane.showMessageDialog(pai, erro.getMessage(), "Proposta inválida",
                        JOptionPane.WARNING_MESSAGE);
            }
        }
        return Optional.empty();
    }

    /** Lê os campos; o domínio valida o restante (saldo, melhorias, dono). */
    PedidoDeTroca montarPedido() {
        return new PedidoDeTroca(escolhido().nome(), oferta.itens(), pedido.itens());
    }

    JPanel campos() {
        return campos;
    }

    LadoDaTroca oferta() {
        return oferta;
    }

    LadoDaTroca pedido() {
        return pedido;
    }

    void escolherDestinatario(String nome) {
        destinatario.setSelectedItem(nome);
    }

    private JogadorVisao escolhido() {
        return opcoes.destinatarios().get(destinatario.getSelectedIndex());
    }

    private void mostrarBensDoDestinatario() {
        pedido.mostrarBensDe(escolhido(), opcoes.casas());
    }
}
