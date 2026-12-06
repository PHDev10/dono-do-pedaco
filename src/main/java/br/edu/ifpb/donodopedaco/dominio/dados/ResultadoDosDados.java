package br.edu.ifpb.donodopedaco.dominio.dados;

/** Valores dos dois dados de uma jogada. */
public record ResultadoDosDados(int primeiro, int segundo) {

    public ResultadoDosDados {
        if (primeiro < 1 || primeiro > 6 || segundo < 1 || segundo > 6) {
            throw new IllegalArgumentException("Cada dado deve valer de 1 a 6");
        }
    }

    public int soma() {
        return primeiro + segundo;
    }

    public boolean dupla() {
        return primeiro == segundo;
    }
}
