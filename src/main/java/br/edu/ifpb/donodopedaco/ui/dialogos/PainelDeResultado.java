package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/** Vencedor(es), motivo, rodadas e uma tabela com o resumo de cada jogador. */
public class PainelDeResultado extends JPanel {

    private final JTable tabela;

    public PainelDeResultado(ResultadoDaPartida resultado) {
        super(new BorderLayout(8, 8));
        JPanel topo = new JPanel(new GridLayout(3, 1));
        String rotulo = resultado.vencedores().size() == 1 ? "Vencedor: " : "Vencedores: ";
        topo.add(new JLabel(rotulo + String.join(", ", resultado.vencedores())));
        topo.add(new JLabel("Motivo: " + resultado.motivo()));
        topo.add(new JLabel("Rodadas jogadas: " + resultado.rodadasJogadas()));

        DefaultTableModel modelo = new DefaultTableModel(
                new Object[] {"Nome", "Personagem", "Saldo", "Patrimônio", "Propriedades", "Faliu"}, 0) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        };
        for (ResumoDoJogador r : resultado.resumos()) {
            modelo.addRow(new Object[] {r.nome(), r.personagem(), "R$ " + r.saldoFinal(), "R$ " + r.patrimonio(),
                    r.propriedades(), r.falido() ? "rodada " + r.rodadaDaFalencia() : "não"});
        }
        tabela = new JTable(modelo);
        JScrollPane rolagem = new JScrollPane(tabela);
        rolagem.setPreferredSize(new Dimension(620, 150));
        add(topo, BorderLayout.NORTH);
        add(rolagem, BorderLayout.CENTER);
    }

    JTable tabela() {
        return tabela;
    }
}
