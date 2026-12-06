package br.edu.ifpb.donodopedaco.controle.visao;

/** Divida pendente do jogador da vez. credor e o nome do jogador ou "Banco". */
public record DividaVisao(String devedor, String credor, int valor) {
}
