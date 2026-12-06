package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.List;

/**
 * O que uma casa ou carta pode usar e comunicar quando um jogador age.
 * Evita que casas e cartas conhecam a Partida inteira (baixo acoplamento).
 */
public interface ContextoDaJogada {

    int somaDosDados();

    void ofertarCompra(Propriedade propriedade);

    void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor);

    void impostoPago(Jogador jogador, int valor);

    void saldoAlterado(Jogador jogador);

    void cartaSacada(Jogador jogador, String texto);

    void enviarParaPrisao(Jogador jogador, String motivo);

    /** Leva o jogador a uma casa (pagando o bonus se passar pelo Inicio) e aplica o efeito dela. */
    void avancarAte(Jogador jogador, int destino);

    /** Volta algumas casas, sem bonus, e aplica o efeito da casa de chegada. */
    void recuar(Jogador jogador, int casas);

    List<Jogador> outrosJogadores(Jogador jogador);
}
