package br.edu.ifpb.donodopedaco.ui.components;

import br.edu.ifpb.donodopedaco.ui.apresentacao.DescricaoDaCasa;
import br.edu.ifpb.donodopedaco.ui.apresentacao.GradeDeFichas;
import br.edu.ifpb.donodopedaco.ui.apresentacao.QuebraDeTexto;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.IntConsumer;
import javax.swing.JComponent;

/** Uma casa do tabuleiro. Só desenha a {@link DescricaoDaCasa} recebida e avisa quando é clicada. */
class CasaPainel extends JComponent {

    private static final int ALTURA_DA_FAIXA = 6;

    private final int indice;
    private final GradeDeFichas gradeDeFichas = new GradeDeFichas();
    private final QuebraDeTexto quebra = new QuebraDeTexto();
    private final PintorDeFichas pintorDeFichas = new PintorDeFichas();
    private DescricaoDaCasa descricao;
    private boolean selecionada;

    CasaPainel(int indice, IntConsumer aoClicar) {
        this.indice = indice;
        setName("casa-" + indice);
        setToolTipText("Casa " + indice);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent evento) {
                aoClicar.accept(indice);
            }
        });
    }

    void mostrar(DescricaoDaCasa novaDescricao) {
        descricao = novaDescricao;
        setToolTipText(novaDescricao.dica());
        repaint();
    }

    void destacar(boolean destaque) {
        selecionada = destaque;
        repaint();
    }

    DescricaoDaCasa descricao() {
        return descricao;
    }

    boolean destacada() {
        return selecionada;
    }

    @Override
    protected void paintComponent(Graphics grafico) {
        Graphics2D g = (Graphics2D) grafico.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setColor(descricao == null ? Color.WHITE : descricao.fundo());
            g.fillRect(0, 0, getWidth(), getHeight());
            if (descricao != null) {
                pintarFaixa(g);
                pintarTextos(g);
                pintarFichas(g);
            }
            pintarBorda(g);
        } finally {
            g.dispose();
        }
    }

    private void pintarFaixa(Graphics2D g) {
        if (descricao.faixaDoGrupo() != null) {
            g.setColor(descricao.faixaDoGrupo());
            g.fillRect(0, 0, getWidth(), ALTURA_DA_FAIXA);
        }
    }

    private void pintarTextos(Graphics2D g) {
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        int base = ALTURA_DA_FAIXA + g.getFontMetrics().getAscent();
        g.drawString(String.valueOf(indice), 4, base);
        String nivel = descricao.marcaDeNivel();
        g.drawString(nivel, getWidth() - 4 - g.getFontMetrics().stringWidth(nivel), base);

        g.setFont(new Font("Arial", Font.PLAIN, 11));
        FontMetrics medidas = g.getFontMetrics();
        List<String> linhas = quebra.quebrar(descricao.nome(), getWidth() - 6, 2, medidas::stringWidth);
        for (String linha : linhas) {
            base += medidas.getHeight() - 1;
            g.drawString(linha, (getWidth() - medidas.stringWidth(linha)) / 2, base);
        }
        if (descricao.dono() != null) {
            pintarDono(g, base + medidas.getDescent());
        }
    }

    private void pintarDono(Graphics2D g, int topo) {
        g.setColor(descricao.corDoDono());
        g.fillRect(2, topo, getWidth() - 4, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 10));
        FontMetrics medidas = g.getFontMetrics();
        String dono = quebra.quebrar(descricao.dono(), getWidth() - 8, 1, medidas::stringWidth).get(0);
        g.drawString(dono, (getWidth() - medidas.stringWidth(dono)) / 2, topo + 10);
    }

    private void pintarFichas(Graphics2D g) {
        List<Rectangle> posicoes = gradeDeFichas.posicionar(descricao.fichas().size(),
                gradeDeFichas.area(getSize()));
        for (int i = 0; i < posicoes.size(); i++) {
            pintorDeFichas.pintar(g, descricao.fichas().get(i), posicoes.get(i));
        }
    }

    private void pintarBorda(Graphics2D g) {
        int espessura = selecionada ? 4 : 1;
        g.setColor(selecionada ? new Color(20, 70, 200) : Color.BLACK);
        g.setStroke(new BasicStroke(1f));
        for (int i = 0; i < espessura; i++) {
            g.drawRect(i, i, getWidth() - 1 - 2 * i, getHeight() - 1 - 2 * i);
        }
    }
}
