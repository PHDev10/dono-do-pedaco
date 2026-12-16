package br.edu.ifpb.donodopedaco.ui.components;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionListener;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.ui.apresentacao.TextosDaInterface;

/**
 * Apresenta os dados da partida. Mantém os modelos e listas sob seu próprio
 * controle, evitando que a janela principal manipule componentes internos.
 */
public class PainelInformacoes extends JPanel {

    private final DefaultListModel<String> modeloCasas = new DefaultListModel<>();
    private final DefaultListModel<String> modeloJogadores = new DefaultListModel<>();
    private final JList<String> listaCasas = new JList<>(modeloCasas);
    private final JList<String> listaJogadores = new JList<>(modeloJogadores);

    private final JLabel rotuloTurno = new JLabel("Aguardando partida...", SwingConstants.CENTER);
    private final JLabel rotuloDivida = new JLabel("Sem dívidas pendentes", SwingConstants.CENTER);

    private final TextosDaInterface textos = new TextosDaInterface();

    private Optional<DividaVisao> dividaAtual = Optional.empty();
    private FaseDoTurno faseAtual = FaseDoTurno.AGUARDANDO_DADOS;
    private boolean atualizandoListas;

    public PainelInformacoes() {
        super(new BorderLayout(8, 8));
        configurarComponentes();
    }

    private void configurarComponentes() {
        rotuloTurno.setFont(new Font("Arial", Font.BOLD, 18));
        rotuloDivida.setFont(new Font("Arial", Font.PLAIN, 12));

        JPanel topo = new JPanel(new GridLayout(2, 1, 4, 4));
        topo.add(rotuloTurno);
        topo.add(rotuloDivida);

        listaCasas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaJogadores.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCasas.addListSelectionListener(evento -> mostrarSituacaoDaDivida());

        JPanel painelCasas = new JPanel(new BorderLayout());
        painelCasas.setBorder(BorderFactory.createTitledBorder("Casas / propriedades"));
        painelCasas.add(new JScrollPane(listaCasas), BorderLayout.CENTER);

        JPanel painelJogadores = new JPanel(new BorderLayout());
        painelJogadores.setBorder(BorderFactory.createTitledBorder("Jogadores"));
        painelJogadores.add(new JScrollPane(listaJogadores), BorderLayout.CENTER);

        JPanel listas = new JPanel(new GridLayout(1, 2, 8, 8));
        listas.add(painelCasas);
        listas.add(painelJogadores);

        add(topo, BorderLayout.NORTH);
        add(listas, BorderLayout.CENTER);
    }

    public void atualizar(
            List<CasaVisao> casas,
            List<JogadorVisao> jogadores,
            JogadorVisao jogadorDaVez,
            int rodada,
            FaseDoTurno fase,
            Optional<DividaVisao> divida) {

        int indiceSelecionado = getCasaSelecionada();

        atualizandoListas = true;
        try {
            modeloCasas.clear();
            for (CasaVisao casa : casas) {
                modeloCasas.addElement(formatarCasa(casa));
            }

            modeloJogadores.clear();
            for (JogadorVisao jogador : jogadores) {
                modeloJogadores.addElement(formatarJogador(jogador));
            }

            if (indiceSelecionado >= 0 && indiceSelecionado < modeloCasas.size()) {
                listaCasas.setSelectedIndex(indiceSelecionado);
            } else {
                listaCasas.clearSelection();
            }
        } finally {
            atualizandoListas = false;
        }

        rotuloTurno.setText(textos.cabecalho(rodada, jogadorDaVez.nome(), fase));
        dividaAtual = divida;
        faseAtual = fase;
        mostrarSituacaoDaDivida();
    }

    private void mostrarSituacaoDaDivida() {
        rotuloDivida.setText(textos.situacaoDaDivida(dividaAtual, faseAtual, getCasaSelecionada() >= 0));
    }

    private String formatarCasa(CasaVisao casa) {
        String dono = casa.dono() == null ? "" : " (dono: " + casa.dono() + ")";
        String preco = casa.preco() > 0 ? " R$ " + casa.preco() : "";
        String melhoria = casa.nivelDeMelhoria() > 0
                ? " [" + textos.melhoria(casa.nivelDeMelhoria()) + "]"
                : "";

        return casa.indice() + " - " + casa.nome() + " [" + textos.tipo(casa.tipo()) + "]"
                + preco + dono + melhoria;
    }

    private String formatarJogador(JogadorVisao jogador) {
        return jogador.nome() + " (" + jogador.personagem() + ") R$ " + jogador.saldo()
                + " - casa " + jogador.posicao()
                + (jogador.preso() ? " [PRESO]" : "")
                + (jogador.cartasDeSaida() > 0
                        ? " [carta de saída x" + jogador.cartasDeSaida() + "]"
                        : "")
                + (jogador.falido() ? " [FALIDO]" : "");
    }

    public int getCasaSelecionada() {
        return listaCasas.getSelectedIndex();
    }

    /** Seleciona a casa na lista (usado pelo clique no tabuleiro); índice fora da lista é ignorado. */
    public void selecionarCasa(int indice) {
        if (indice >= 0 && indice < modeloCasas.size()) {
            listaCasas.setSelectedIndex(indice);
            listaCasas.ensureIndexIsVisible(indice);
        }
    }

    public void adicionarOuvinteDeSelecao(ListSelectionListener ouvinte) {
        listaCasas.addListSelectionListener(ouvinte);
    }

    public boolean estaAtualizandoListas() {
        return atualizandoListas;
    }
}
