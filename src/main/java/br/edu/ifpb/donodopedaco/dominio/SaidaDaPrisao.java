package br.edu.ifpb.donodopedaco.dominio;

/** O que um estado de prisao precisa do restante do jogo para libertar o jogador. */
public interface SaidaDaPrisao {

    void liberar(Jogador jogador, String motivo);

    void saldoAlterado(Jogador jogador);

    void devolverCarta(Carta carta);
}
