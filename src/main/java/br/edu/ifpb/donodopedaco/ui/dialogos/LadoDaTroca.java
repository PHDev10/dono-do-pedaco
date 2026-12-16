package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ItemOferecido;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaCartaDeSaida;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import br.edu.ifpb.donodopedaco.ui.apresentacao.TextosDaInterface;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/** Um lado da troca: dinheiro, propriedades marcadas e cartas de Saída livre de um jogador. */
class LadoDaTroca {

    private final JPanel painel = new JPanel(new BorderLayout(4, 4));
    private final JTextField dinheiro = new JTextField("0", 8);
    private final Box propriedades = new Box(BoxLayout.Y_AXIS);
    private final Map<Integer, JCheckBox> marcas = new LinkedHashMap<>();
    private final JSpinner cartas = new JSpinner(new SpinnerNumberModel(0, 0, 0, 1));
    private final JLabel rotuloDasCartas = new JLabel();
    private final TextosDaInterface textos = new TextosDaInterface();

    LadoDaTroca() {
        JPanel topo = new JPanel(new GridLayout(0, 1, 2, 2));
        topo.add(new JLabel("Dinheiro (R$):"));
        topo.add(dinheiro);
        topo.add(new JLabel("Propriedades:"));

        JPanel base = new JPanel(new GridLayout(0, 1, 2, 2));
        base.add(rotuloDasCartas);
        base.add(cartas);

        JScrollPane rolagem = new JScrollPane(propriedades);
        rolagem.setPreferredSize(new Dimension(250, 110));
        painel.add(topo, BorderLayout.NORTH);
        painel.add(rolagem, BorderLayout.CENTER);
        painel.add(base, BorderLayout.SOUTH);
    }

    JPanel painel() {
        return painel;
    }

    /** Lista os bens do dono; o dinheiro digitado é mantido, propriedades e cartas voltam a zero. */
    void mostrarBensDe(JogadorVisao dono, List<CasaVisao> casas) {
        painel.setBorder(BorderFactory.createTitledBorder(dono.nome() + " entrega"));
        marcas.clear();
        propriedades.removeAll();
        for (CasaVisao casa : casas) {
            if (dono.nome().equals(casa.dono())) {
                String nivel = casa.nivelDeMelhoria() > 0
                        ? " (" + textos.melhoria(casa.nivelDeMelhoria()) + ")"
                        : "";
                JCheckBox marca = new JCheckBox(casa.nome() + nivel);
                marcas.put(casa.indice(), marca);
                propriedades.add(marca);
            }
        }
        if (marcas.isEmpty()) {
            propriedades.add(new JLabel("(nenhuma)"));
        }
        rotuloDasCartas.setText("Cartas de Saída livre (tem " + dono.cartasDeSaida() + "):");
        cartas.setModel(new SpinnerNumberModel(0, 0, dono.cartasDeSaida(), 1));
        cartas.setEnabled(dono.cartasDeSaida() > 0);
        propriedades.revalidate();
        propriedades.repaint();
    }

    void preencher(String valor, Set<Integer> casasMarcadas, int quantidadeDeCartas) {
        dinheiro.setText(valor);
        marcas.forEach((indice, marca) -> marca.setSelected(casasMarcadas.contains(indice)));
        cartas.setValue(quantidadeDeCartas);
    }

    int maximoDeCartas() {
        return (Integer) ((SpinnerNumberModel) cartas.getModel()).getMaximum();
    }

    /** Um item de dinheiro (se houver), um por propriedade marcada e um com a quantidade de cartas. */
    List<ItemOferecido> itens() {
        List<ItemOferecido> itens = new ArrayList<>();
        int valor = lerValor();
        if (valor > 0) {
            itens.add(new OfertaDinheiro(valor));
        }
        marcas.forEach((indice, marca) -> {
            if (marca.isSelected()) {
                itens.add(new OfertaPropriedade(indice));
            }
        });
        int quantidade = lerCartas();
        if (quantidade > 0) {
            itens.add(new OfertaCartaDeSaida(quantidade));
        }
        return itens;
    }

    private int lerValor() {
        String texto = dinheiro.getText().trim();
        if (texto.isEmpty()) {
            return 0;
        }
        int valor;
        try {
            valor = Integer.parseInt(texto);
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("Digite um valor inteiro em reais (ou 0).");
        }
        if (valor < 0) {
            throw new IllegalArgumentException("O valor não pode ser negativo.");
        }
        return valor;
    }

    private int lerCartas() {
        try {
            cartas.commitEdit(); // o que foi digitado, mesmo sem o campo perder o foco
        } catch (ParseException erro) {
            throw new IllegalArgumentException("Quantidade de cartas inválida.");
        }
        return (Integer) cartas.getValue();
    }
}
