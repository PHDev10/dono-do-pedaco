package br.edu.ifpb.donodopedaco.controle.visao;

import java.util.List;

/**
 * Resultado imutavel da partida. resumos vem do maior patrimonio para o menor, com os falidos por ultimo.
 * Mais de um vencedor significa empate.
 */
public record ResultadoDaPartida(String motivo, List<String> vencedores, int rodadasJogadas,
                                 List<ResumoDoJogador> resumos) {

    public ResultadoDaPartida {
        vencedores = List.copyOf(vencedores);
        resumos = List.copyOf(resumos);
    }
}
