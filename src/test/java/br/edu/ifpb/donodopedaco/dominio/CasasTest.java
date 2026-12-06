package br.edu.ifpb.donodopedaco.dominio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class CasasTest {

    private final Tabuleiro tabuleiro = new Tabuleiro();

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
        // O mesmo codigo trata todas as casas; so imposto e propriedade livre produzem efeito.
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        int efeitos = 0;
        for (Casa casa : tabuleiro.casas()) {
            ContextoFalso contexto = new ContextoFalso(5);
            int saldoAntes = ana.saldo();
            casa.aoParar(ana, contexto);
            if (ana.saldo() != saldoAntes || contexto.oferta != null) {
                efeitos++;
            }
        }
        assertEquals(2 + 19, efeitos); // 2 impostos + 19 ofertas de compra
    }

    @Test
    void casasSemEfeitoPorEnquantoNaoAlteramNada() {
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        for (int indice : List.of(0, 3, 7, 14, 21)) {
            ContextoFalso contexto = new ContextoFalso(5);
            tabuleiro.casaEm(indice).aoParar(ana, contexto);
            assertEquals(1500, ana.saldo());
            assertNull(contexto.oferta);
            assertEquals(0, ana.posicao());
        }
    }

    @Test
    void precoEDonoPadraoDeCasasNaoCompraveis() {
        assertEquals(0, tabuleiro.casaEm(0).preco());
        assertEquals(true, tabuleiro.casaEm(0).dono().isEmpty());
    }
}
