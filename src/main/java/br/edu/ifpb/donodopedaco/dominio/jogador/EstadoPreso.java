package br.edu.ifpb.donodopedaco.dominio.jogador;

import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;

class EstadoPreso implements EstadoDoJogador {

    public static final int FIANCA = 50;
    public static final int TENTATIVAS_ATE_FIANCA_OBRIGATORIA = 3;

    private int tentativasFalhas;

    @Override
    public boolean preso() {
        return true;
    }

    @Override
    public boolean aoLancar(Jogador jogador, ResultadoDosDados resultado, SaidaDaPrisao saida) {
        if (resultado.dupla()) {
            saida.liberar(jogador, "Tirou dupla");
            return true;
        }
        tentativasFalhas++;
        if (tentativasFalhas >= TENTATIVAS_ATE_FIANCA_OBRIGATORIA) {
            saida.cobrarFiancaObrigatoria(jogador, FIANCA);
            saida.liberar(jogador, "Fianca obrigatoria de R$ " + FIANCA + " na terceira tentativa");
            return true;
        }
        return false;
    }

    @Override
    public boolean podePagarFianca(Jogador jogador) {
        return jogador.podePagar(FIANCA);
    }

    @Override
    public boolean podeUsarCartaDeSaida(Jogador jogador) {
        return jogador.temCartaDeSaida();
    }

    @Override
    public void pagarFianca(Jogador jogador, SaidaDaPrisao saida) {
        if (!podePagarFianca(jogador)) {
            throw new IllegalStateException("Saldo insuficiente para a fianca de R$ " + FIANCA);
        }
        jogador.pagar(FIANCA);
        saida.saldoAlterado(jogador);
        saida.liberar(jogador, "Pagou a fianca de R$ " + FIANCA);
    }

    @Override
    public void usarCartaDeSaida(Jogador jogador, SaidaDaPrisao saida) {
        Carta carta = jogador.retirarCartaDeSaida();
        saida.liberar(jogador, "Usou a carta Saida livre da Prisao");
        saida.devolverCarta(carta);
    }
}
