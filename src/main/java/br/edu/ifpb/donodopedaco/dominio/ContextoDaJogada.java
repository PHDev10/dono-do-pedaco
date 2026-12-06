package br.edu.ifpb.donodopedaco.dominio;

/**
 * O que uma casa pode usar e comunicar quando um jogador para nela.
 * Evita que as casas conhecam a Partida inteira (baixo acoplamento).
 */
public interface ContextoDaJogada {

    int somaDosDados();

    void ofertarCompra(Propriedade propriedade);

    void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor);

    void impostoPago(Jogador jogador, int valor);
}
