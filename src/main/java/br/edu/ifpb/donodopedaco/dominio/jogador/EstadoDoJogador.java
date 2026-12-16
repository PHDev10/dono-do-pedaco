package br.edu.ifpb.donodopedaco.dominio.jogador;

import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;

/** State: o jogador esta livre ou preso, e cada estado reage de um jeito ao lancamento e aos comandos. */
interface EstadoDoJogador {

    boolean preso();

    /** Decide o que o lancamento significa; devolve true se o jogador deve andar a soma dos dados. */
    boolean aoLancar(Jogador jogador, ResultadoDosDados resultado, SaidaDaPrisao saida);

    /** Consulta sem efeito; o comando pagarFianca usa a mesma checagem. */
    boolean podePagarFianca(Jogador jogador);

    boolean podeUsarCartaDeSaida(Jogador jogador);

    void pagarFianca(Jogador jogador, SaidaDaPrisao saida);

    void usarCartaDeSaida(Jogador jogador, SaidaDaPrisao saida);
}
