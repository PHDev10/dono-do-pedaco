package br.edu.ifpb.donodopedaco.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Dimension;
import java.awt.Rectangle;
import org.junit.jupiter.api.Test;

/** Regra do tamanho da janela, testada sem criar janela. */
public class DimensionamentoDaJanelaTest {

    private final DimensionamentoDaJanela dimensionamento = new DimensionamentoDaJanela();

    @Test
    void emTelaDe1366x768AJanelaCabeNaAreaUtil() {
        DimensionamentoDaJanela.Tamanho tamanho = dimensionamento.calcular(new Rectangle(1366, 728));

        assertEquals(new Dimension(1000, 650), tamanho.minimo());
        assertEquals(new Dimension(1200, 728), tamanho.inicial());
    }

    @Test
    void emTelaGrandeUsaOTamanhoDesejado() {
        DimensionamentoDaJanela.Tamanho tamanho = dimensionamento.calcular(new Rectangle(1920, 1040));

        assertEquals(new Dimension(1000, 650), tamanho.minimo());
        assertEquals(new Dimension(1200, 900), tamanho.inicial());
    }

    @Test
    void emAreaMuitoPequenaNaoPassaDela() {
        DimensionamentoDaJanela.Tamanho tamanho = dimensionamento.calcular(new Rectangle(800, 600));

        assertEquals(new Dimension(800, 600), tamanho.minimo());
        assertEquals(new Dimension(800, 600), tamanho.inicial());
    }
}
