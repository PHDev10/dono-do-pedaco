package br.edu.ifpb.donodopedaco.controle;

/** Retrato imutavel de um jogador. */
public record JogadorVisao(String nome, String personagem, int saldo, int posicao, boolean falido) {
}
