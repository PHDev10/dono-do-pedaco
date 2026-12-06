package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.List;

/** Como e quem terminou a partida. Um ou mais vencedores (empate). */
public record DesfechoDaPartida(String motivo, List<Jogador> vencedores, List<Jogador> jogadores,
                                int rodadasJogadas) {
}
