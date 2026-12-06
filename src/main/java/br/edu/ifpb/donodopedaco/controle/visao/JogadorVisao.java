package br.edu.ifpb.donodopedaco.controle.visao;

/** Retrato imutavel de um jogador. */
public record JogadorVisao(String nome, String personagem, int saldo, int posicao, boolean falido,
                           boolean preso, int cartasDeSaida) {

    /** Compatibilidade com a versao anterior do contrato: livre e sem cartas. */
    public JogadorVisao(String nome, String personagem, int saldo, int posicao, boolean falido) {
        this(nome, personagem, saldo, posicao, falido, false, 0);
    }
}
