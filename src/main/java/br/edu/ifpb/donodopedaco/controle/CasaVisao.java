package br.edu.ifpb.donodopedaco.controle;

import br.edu.ifpb.donodopedaco.dominio.TipoDeCasa;

/**
 * Retrato imutavel de uma casa. preco e 0 nas casas que nao se compram;
 * dono e o nome do dono (null se nao houver); grupo e a cor do terreno ("" nas demais).
 */
public record CasaVisao(int indice, String nome, TipoDeCasa tipo, int preco, String dono, String grupo) {
}
