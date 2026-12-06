package br.edu.ifpb.donodopedaco.controle.visao;

/** Item que a interface coloca numa proposta de troca. Crie com {@code new OfertaDinheiro(100)} etc. */
public sealed interface ItemOferecido permits OfertaDinheiro, OfertaPropriedade, OfertaCartaDeSaida {
}
