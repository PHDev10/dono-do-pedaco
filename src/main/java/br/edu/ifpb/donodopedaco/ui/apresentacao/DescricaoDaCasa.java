package br.edu.ifpb.donodopedaco.ui.apresentacao;

import java.awt.Color;
import java.util.List;

/**
 * Tudo o que uma casa do tabuleiro mostra. {@code faixaDoGrupo}, {@code dono} e {@code corDoDono} são
 * nulos quando não se aplicam; {@code marcaDeNivel} é "", "C1" a "C4" ou "Hotel".
 */
public record DescricaoDaCasa(int indice, String nome, Color fundo, Color faixaDoGrupo, String dono,
                              Color corDoDono, String marcaDeNivel, List<FichaDeJogador> fichas, String dica) {
}
