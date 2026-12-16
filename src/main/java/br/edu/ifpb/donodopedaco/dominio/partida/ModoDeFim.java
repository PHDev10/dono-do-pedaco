package br.edu.ifpb.donodopedaco.dominio.partida;

import java.util.Optional;

/** Regra de encerramento da partida. Cada modo e um tipo proprio (polimorfismo, sem static). */
public interface ModoDeFim {

    /** Vazio enquanto a partida continua. */
    Optional<DesfechoDaPartida> avaliar(SituacaoDaPartida situacao);

    /** Regra comum a todos os modos: resta um unico jogador solvente. */
    default Optional<DesfechoDaPartida> porSobrevivente(SituacaoDaPartida situacao) {
        var solventes = situacao.solventes();
        if (solventes.size() != 1) {
            return Optional.empty();
        }
        return Optional.of(new DesfechoDaPartida("Todos os outros jogadores faliram", solventes,
                situacao.jogadores(), situacao.rodadasJogadas()));
    }
}
