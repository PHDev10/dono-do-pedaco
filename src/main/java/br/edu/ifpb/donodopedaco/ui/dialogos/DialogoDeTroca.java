package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ItemOferecido;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import java.awt.Component;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Formulário de proposta: destinatário, dinheiro e no máximo uma propriedade (por nome) de cada lado. */
public class DialogoDeTroca {

    private final String nenhuma = "(nenhuma)";
    private final String proponente;
    private final List<CasaVisao> casas;
    private final JPanel campos = new JPanel(new GridLayout(0, 2, 6, 6));
    private final JComboBox<String> destinatario;
    private final JTextField dinheiroOferecido = new JTextField("0");
    private final JTextField dinheiroPedido = new JTextField("0");
    private final JComboBox<String> propriedadeOferecida = new JComboBox<>();
    private final JComboBox<String> propriedadePedida = new JComboBox<>();

    public DialogoDeTroca(String proponente, List<String> destinatarios, List<CasaVisao> casas) {
        this.proponente = proponente;
        this.casas = casas;
        this.destinatario = new JComboBox<>(destinatarios.toArray(new String[0]));
        preencher(propriedadeOferecida, proponente);
        preencher(propriedadePedida, destinatarioEscolhido());
        destinatario.addActionListener(e -> preencher(propriedadePedida, destinatarioEscolhido()));
        linha("Destinatário:", destinatario);
        linha(proponente + " oferece (R$):", dinheiroOferecido);
        linha(proponente + " oferece a propriedade:", propriedadeOferecida);
        linha(proponente + " pede (R$):", dinheiroPedido);
        linha(proponente + " pede a propriedade:", propriedadePedida);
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
        return new PedidoDeTroca(destinatarioEscolhido(),
                itens(dinheiroOferecido, propriedadeOferecida, proponente),
                itens(dinheiroPedido, propriedadePedida, destinatarioEscolhido()));
    }

    void preencherCampos(String oferecido, String casaOferecida, String pedido, String casaPedida) {
        dinheiroOferecido.setText(oferecido);
        propriedadeOferecida.setSelectedItem(casaOferecida);
        dinheiroPedido.setText(pedido);
        propriedadePedida.setSelectedItem(casaPedida);
    }

    private String destinatarioEscolhido() {
        return (String) destinatario.getSelectedItem();
    }

    private List<ItemOferecido> itens(JTextField dinheiro, JComboBox<String> propriedade, String dono) {
        List<ItemOferecido> itens = new ArrayList<>();
        int valor = lerValor(dinheiro.getText());
        if (valor > 0) {
            itens.add(new OfertaDinheiro(valor));
        }
        String nome = (String) propriedade.getSelectedItem();
        casas.stream()
                .filter(casa -> dono.equals(casa.dono()) && casa.nome().equals(nome))
                .findFirst()
                .ifPresent(casa -> itens.add(new OfertaPropriedade(casa.indice())));
        return itens;
    }

    private int lerValor(String texto) {
        if (texto.isBlank()) {
            return 0;
        }
        int valor;
        try {
            valor = Integer.parseInt(texto.trim());
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Digite um valor inteiro em reais (ou 0).");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("O valor não pode ser negativo.");
        }
        return valor;
    }

    private void preencher(JComboBox<String> combo, String dono) {
        combo.removeAllItems();
        combo.addItem(nenhuma);
        for (CasaVisao casa : casas) {
            if (dono != null && dono.equals(casa.dono())) {
                combo.addItem(casa.nome());
            }
        }
    }

    private void linha(String rotulo, Component campo) {
        campos.add(new JLabel(rotulo));
        campos.add(campo);
    }
}
