package br.edu.ifpb.donodopedaco.controle.visao;

/** Linha do resultado final. rodadaDaFalencia e 0 para quem nao faliu. */
public record ResumoDoJogador(String nome, String personagem, int saldoFinal, int patrimonio,
                              int propriedades, boolean falido, int rodadaDaFalencia) {
}
