package br.edu.ifpb.donodopedaco.ui.apresentacao;

import java.awt.Color;

/** Peão de um jogador numa casa: o que desenhar, sem como desenhar. */
public record FichaDeJogador(String inicial, String nome, Color cor, boolean preso, boolean daVez) {
}
