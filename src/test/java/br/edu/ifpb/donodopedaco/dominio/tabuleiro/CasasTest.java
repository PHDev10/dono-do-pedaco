package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.carta.CartaReceber;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoFalso;
import java.util.List;
import org.junit.jupiter.api.Test;

public class CasasTest {

    private final Tabuleiro tabuleiro =
            new Tabuleiro(new Baralho(List.of(new CartaReceber("neutra", 1)), new SemEmbaralhar()));

    @Test
    void impostoDebitaValorFixo() {
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        ContextoFalso contexto = new ContextoFalso(5);
        tabuleiro.casaEm(9).aoParar(ana, contexto);
        assertEquals(1300, ana.saldo());
        assertEquals(200, contexto.impostoPago);

        tabuleiro.casaEm(25).aoParar(ana, contexto);
        assertEquals(1200, ana.saldo());
    }

    @Test
    void aoPararEhPolimorficoEDependeDoTipoDaCasa() {
        // O mesmo codigo trata todas as casas; cada tipo reage a sua maneira.
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        int impostos = 0;
        int ofertas = 0;
        int prisoes = 0;
        int cartas = 0;
        for (Casa casa : tabuleiro.casas()) {
            ContextoFalso contexto = new ContextoFalso(5);
            int saldoAntes = ana.saldo();
            casa.aoParar(ana, contexto);
            if (contexto.impostoPago >= 0) {
                impostos++;
            }
            if (contexto.oferta != null) {
                ofertas++;
            }
            if (contexto.motivoDaPrisao != null) {
                prisoes++;
            }
            if (contexto.cartaSacada != null) {
                cartas++;
            }
            assertEquals(contexto.impostoPago >= 0, ana.saldo() < saldoAntes && casa instanceof CasaImposto);
        }
        assertEquals(2, impostos);
        assertEquals(19, ofertas);
        assertEquals(1, prisoes);
        assertEquals(3, cartas);
    }

    @Test
    void casasSemEfeitoProprioNaoAlteramNada() {
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        for (int indice : List.of(0, 7, 14)) {
            ContextoFalso contexto = new ContextoFalso(5);
            tabuleiro.casaEm(indice).aoParar(ana, contexto);
            assertEquals(1500, ana.saldo());
            assertNull(contexto.oferta);
            assertNull(contexto.motivoDaPrisao);
            assertEquals(0, ana.posicao());
        }
    }

    @Test
    void precoEDonoPadraoDeCasasNaoCompraveis() {
        assertEquals(0, tabuleiro.casaEm(0).preco());
        assertEquals(true, tabuleiro.casaEm(0).dono().isEmpty());
    }
}
