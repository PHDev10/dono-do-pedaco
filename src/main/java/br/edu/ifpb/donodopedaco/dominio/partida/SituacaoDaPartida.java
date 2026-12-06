package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.List;

/** Retrato do jogo entregue ao ModoDeFim para decidir se a partida acabou. */
public record SituacaoDaPartida(List<Jogador> jogadores, int rodadasCompletas, boolean rodadaEmAndamento) {

    public List<Jogador> solventes() {
        return jogadores.stream().filter(j -> !j.falido()).toList();
    }

    /** Rodadas completas, mais a que estava em andamento quando a situacao foi avaliada. */
    public int rodadasJogadas() {
        return rodadasCompletas + (rodadaEmAndamento ? 1 : 0);
    }
}
