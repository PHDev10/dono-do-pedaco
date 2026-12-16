package br.edu.ifpb.donodopedaco.ui.components;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.ui.apresentacao.ApresentacaoDoTabuleiro;
import br.edu.ifpb.donodopedaco.ui.apresentacao.DescricaoDaCasa;
import br.edu.ifpb.donodopedaco.ui.apresentacao.GradeDoTabuleiro;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Componente visual do tabuleiro. Não é uma janela: pode ser incorporado
 * em qualquer contêiner Swing. Só posiciona e desenha; o que mostrar vem da apresentação.
 */
public class PainelTabuleiro extends JPanel {

    private final GradeDoTabuleiro grade = new GradeDoTabuleiro();
    private final ApresentacaoDoTabuleiro apresentacao = new ApresentacaoDoTabuleiro();
    private final List<CasaPainel> casas = new ArrayList<>();
    private final JPanel centro;
    private IntConsumer aoClicarNaCasa = indice -> { };

    public PainelTabuleiro(
            PainelComandos painelComandos,
            PainelHistorico painelHistorico,
            PainelInformacoes painelInformacoes) {

        super(null); // as posições vêm da GradeDoTabuleiro (ver doLayout)

        if (painelComandos == null || painelHistorico == null || painelInformacoes == null) {
            throw new IllegalArgumentException("Os painéis internos do tabuleiro são obrigatórios.");
        }

        setBackground(new Color(225, 225, 215));
        for (int i = 0; i < grade.quantidadeDeCasas(); i++) {
            CasaPainel casa = new CasaPainel(i, indice -> aoClicarNaCasa.accept(indice));
            casas.add(casa);
            add(casa);
        }
        centro = criarPainelCentral(painelComandos, painelHistorico, painelInformacoes);
        add(centro);
    }

    /** Quem deve saber que o usuário clicou numa casa (recebe o índice). */
    public void aoClicarNaCasa(IntConsumer ouvinte) {
        aoClicarNaCasa = ouvinte;
    }

    /** {@code jogadorDaVez} nulo significa que ninguém é destacado. */
    public void atualizar(List<CasaVisao> visoes, List<JogadorVisao> jogadores, JogadorVisao jogadorDaVez) {
        for (DescricaoDaCasa descricao : apresentacao.descrever(visoes, jogadores, jogadorDaVez)) {
            casas.get(descricao.indice()).mostrar(descricao);
        }
    }

    /** Destaca a casa selecionada na lista; -1 não destaca nenhuma. */
    public void destacarCasa(int indiceSelecionado) {
        for (int i = 0; i < casas.size(); i++) {
            casas.get(i).destacar(i == indiceSelecionado);
        }
    }

    @Override
    public void doLayout() {
        for (int i = 0; i < casas.size(); i++) {
            casas.get(i).setBounds(grade.casa(i, getSize()));
        }
        centro.setBounds(grade.centro(getSize()));
    }

    @Override
    public Dimension getPreferredSize() {
        return grade.tamanho(new Dimension(110, 74));
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    List<CasaPainel> casas() {
        return List.copyOf(casas);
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
}
