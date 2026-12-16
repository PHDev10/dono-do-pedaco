package br.edu.ifpb.donodopedaco.ui.apresentacao;

import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

/** Onde cada ficha fica na faixa de baixo da casa: lado a lado, quebrando linha e encolhendo se preciso. */
public class GradeDeFichas {

    private static final int ALTURA_DA_FAIXA = 18;
    private static final int DIAMETRO = 16;
    private static final int DIAMETRO_MINIMO = 6;
    private static final int FOLGA = 2;
    private static final int MARGEM = 2;

    public Rectangle area(Dimension casa) {
        return new Rectangle(MARGEM, casa.height - ALTURA_DA_FAIXA - 1, casa.width - 2 * MARGEM, ALTURA_DA_FAIXA);
    }

    public List<Rectangle> posicionar(int quantidade, Rectangle area) {
        int diametro = DIAMETRO;
        while (diametro > DIAMETRO_MINIMO && !cabem(quantidade, diametro, area)) {
            diametro--;
        }
        int porLinha = porLinha(diametro, area);
        List<Rectangle> posicoes = new ArrayList<>();
        for (int i = 0; i < quantidade; i++) {
            int linha = i / porLinha;
            int naLinha = Math.min(porLinha, quantidade - linha * porLinha);
            int inicio = area.x + (area.width - (naLinha * (diametro + FOLGA) - FOLGA)) / 2;
            posicoes.add(new Rectangle(inicio + (i % porLinha) * (diametro + FOLGA),
                    area.y + linha * (diametro + FOLGA), diametro, diametro));
        }
        return posicoes;
    }

    private boolean cabem(int quantidade, int diametro, Rectangle area) {
        int porLinha = porLinha(diametro, area);
        int linhas = (quantidade + porLinha - 1) / porLinha;
        return linhas * (diametro + FOLGA) - FOLGA <= area.height;
    }

    private int porLinha(int diametro, Rectangle area) {
        return Math.max(1, (area.width + FOLGA) / (diametro + FOLGA));
    }
}
