package br.edu.ifpb.donodopedaco.ui.apresentacao;

import java.awt.Dimension;
import java.awt.Rectangle;

/**
 * Geometria do tabuleiro: perímetro de uma grade 8x8, sentido horário a partir do canto superior esquerdo
 * (cantos 0, 7, 14 e 21), com o centro 6x6 para os painéis.
 */
public class GradeDoTabuleiro {

    private static final int LADO = 8;
    private static final int CASAS_POR_LADO = LADO - 1;

    public int quantidadeDeCasas() {
        return 4 * CASAS_POR_LADO;
    }

    public Rectangle casa(int indice, Dimension area) {
        if (indice < 0 || indice >= quantidadeDeCasas()) {
            throw new IllegalArgumentException("Índice de casa inválido: " + indice);
        }
        int avanco = indice % CASAS_POR_LADO;
        return switch (indice / CASAS_POR_LADO) {
            case 0 -> celulas(avanco, 0, 1, area);
            case 1 -> celulas(CASAS_POR_LADO, avanco, 1, area);
            case 2 -> celulas(CASAS_POR_LADO - avanco, CASAS_POR_LADO, 1, area);
            default -> celulas(0, CASAS_POR_LADO - avanco, 1, area);
        };
    }

    public Rectangle centro(Dimension area) {
        return celulas(1, 1, LADO - 2, area);
    }

    public Dimension tamanho(Dimension casa) {
        return new Dimension(casa.width * LADO, casa.height * LADO);
    }

    /** Quadrado de {@code lado} células; as sobras da divisão são distribuídas entre as colunas e linhas. */
    private Rectangle celulas(int coluna, int linha, int lado, Dimension area) {
        int x = coluna * area.width / LADO;
        int y = linha * area.height / LADO;
        return new Rectangle(x, y, (coluna + lado) * area.width / LADO - x,
                (linha + lado) * area.height / LADO - y);
    }
}
