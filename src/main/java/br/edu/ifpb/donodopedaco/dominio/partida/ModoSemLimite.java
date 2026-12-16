package br.edu.ifpb.donodopedaco.dominio.partida;

import java.util.Optional;

/** A partida so termina quando resta um jogador solvente. */
public class ModoSemLimite implements ModoDeFim {

    @Override
    public Optional<DesfechoDaPartida> avaliar(SituacaoDaPartida situacao) {
        return porSobrevivente(situacao);
    }
}
