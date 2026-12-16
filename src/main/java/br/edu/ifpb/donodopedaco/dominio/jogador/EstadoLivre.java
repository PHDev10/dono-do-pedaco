package br.edu.ifpb.donodopedaco.dominio.jogador;

import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;

class EstadoLivre implements EstadoDoJogador {

    @Override
    public boolean preso() {
        return false;
    }

    @Override
    public boolean aoLancar(Jogador jogador, ResultadoDosDados resultado, SaidaDaPrisao saida) {
        return true;
    }

    @Override
    public boolean podePagarFianca(Jogador jogador) {
        return false;
    }

    @Override
    public boolean podeUsarCartaDeSaida(Jogador jogador) {
        return false;
    }

    @Override
    public void pagarFianca(Jogador jogador, SaidaDaPrisao saida) {
        throw new IllegalStateException(jogador.nome() + " não está preso");
    }

    @Override
    public void usarCartaDeSaida(Jogador jogador, SaidaDaPrisao saida) {
        throw new IllegalStateException(jogador.nome() + " não está preso");
    }
}
