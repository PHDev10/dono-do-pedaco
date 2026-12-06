package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.List;

/** De quem e a vez e quantas rodadas (voltas completas na ordem dos jogadores) ja terminaram. */
class OrdemDosTurnos {

    private final List<Jogador> jogadores;
    private int indice;
    private int rodadasCompletas;

    OrdemDosTurnos(List<Jogador> jogadores) {
        this.jogadores = jogadores;
    }

    Jogador atual() {
        return jogadores.get(indice);
    }

    /** Passa para o proximo jogador nao falido; devolve true se isso fechou uma rodada. */
    boolean avancar() {
        int anterior = indice;
        do {
            indice = (indice + 1) % jogadores.size();
        } while (atual().falido());
        boolean fechouRodada = indice <= anterior;
        if (fechouRodada) {
            rodadasCompletas++;
        }
        return fechouRodada;
    }

    int rodadasCompletas() {
        return rodadasCompletas;
    }

    int rodadaAtual() {
        return rodadasCompletas + 1;
    }
}
