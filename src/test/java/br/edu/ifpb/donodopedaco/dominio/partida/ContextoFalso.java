package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.List;

/** Contexto de teste que registra o que as casas e cartas comunicam. */
public class ContextoFalso implements ContextoDaJogada {

    public final int soma;
    public Propriedade oferta;
    public int aluguelPago = -1;
    public int impostoPago = -1;
    public String motivoDaPrisao;
    public String cartaSacada;
    public int dividaCriada = -1;

    public ContextoFalso(int soma) {
        this.soma = soma;
    }

    @Override
    public int somaDosDados() {
        return soma;
    }

    @Override
    public void ofertarCompra(Propriedade propriedade) {
        oferta = propriedade;
    }

    @Override
    public void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
        aluguelPago = valor;
    }

    @Override
    public void impostoPago(Jogador jogador, int valor) {
        impostoPago = valor;
    }

    @Override
    public void pagarAoJogador(Jogador devedor, Jogador credor, int valor, Runnable aoPagar) {
        if (devedor.podePagar(valor)) {
            devedor.pagarA(credor, valor);
            aoPagar.run();
        } else {
            dividaCriada = valor;
        }
    }

    @Override
    public void pagarAoBanco(Jogador devedor, int valor, Runnable aoPagar) {
        if (devedor.podePagar(valor)) {
            devedor.pagar(valor);
            aoPagar.run();
        } else {
            dividaCriada = valor;
        }
    }

    @Override
    public void saldoAlterado(Jogador jogador) {
    }

    @Override
    public void cartaSacada(Jogador jogador, String texto) {
        cartaSacada = texto;
    }

    @Override
    public void enviarParaPrisao(Jogador jogador, String motivo) {
        motivoDaPrisao = motivo;
    }

    @Override
    public void avancarAte(Jogador jogador, int destino) {
    }

    @Override
    public void recuar(Jogador jogador, int casas) {
    }

    @Override
    public List<Jogador> outrosJogadores(Jogador jogador) {
        return List.of();
    }
}
