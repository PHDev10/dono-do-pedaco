package br.edu.ifpb.donodopedaco.dominio.partida;

/** Valores economicos da partida (em reais). */
public record Regras(int saldoInicial, int bonusDeVolta) {

    public Regras {
        if (saldoInicial < 0 || bonusDeVolta < 0) {
            throw new IllegalArgumentException("Valores das regras nao podem ser negativos");
        }
    }
}
