package br.edu.ifpb.donodopedaco.ui;

import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * Decide o tamanho da janela principal a partir da área útil da tela, sem criar janela nenhuma.
 * Nem o mínimo nem o tamanho inicial passam da área útil.
 */
class DimensionamentoDaJanela {

    private static final int LARGURA_MINIMA = 1000;
    private static final int ALTURA_MINIMA = 650;
    private static final int LARGURA_DESEJADA = 1200;
    private static final int ALTURA_DESEJADA = 900;

    Tamanho calcular(Rectangle areaUtil) {
        return new Tamanho(
                limitar(LARGURA_MINIMA, ALTURA_MINIMA, areaUtil),
                limitar(LARGURA_DESEJADA, ALTURA_DESEJADA, areaUtil));
    }

    private Dimension limitar(int largura, int altura, Rectangle areaUtil) {
        return new Dimension(Math.min(largura, areaUtil.width), Math.min(altura, areaUtil.height));
    }

    record Tamanho(Dimension minimo, Dimension inicial) {
    }
}
