package br.edu.ifpb.donodopedaco.dominio.propriedade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoFalso;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import org.junit.jupiter.api.Test;

public class PropriedadeTest {

    private final Tabuleiro tabuleiro = new Tabuleiro();
    private final Terreno terreno = (Terreno) tabuleiro.casaEm(1); // R$ 60

    @Test
    void compraComSaldoSuficienteDebitaEDefineDono() {
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        terreno.comprarPor(ana);
        assertEquals(1440, ana.saldo());
        assertSame(ana, terreno.dono().orElseThrow());
        assertEquals(1, ana.propriedades().size());
    }

    @Test
    void compraComSaldoInsuficienteEhRecusada() {
        Jogador pobre = new Jogador("Pobre", "Pe", 59);
        assertFalse(terreno.podeSerCompradaPor(pobre));
        assertThrows(IllegalStateException.class, () -> terreno.comprarPor(pobre));
        assertEquals(59, pobre.saldo());
    }

    @Test
    void saldoExatamenteIgualAoPrecoPermiteComprar() {
        Jogador justo = new Jogador("Justo", "Pe", 60);
        assertTrue(terreno.podeSerCompradaPor(justo));
    }

    @Test
    void propriedadeComDonoNaoPodeSerCompradaDeNovo() {
        terreno.comprarPor(new Jogador("Ana", "Chapeu", 1500));
        assertFalse(terreno.podeSerCompradaPor(new Jogador("Bruno", "Carro", 1500)));
    }

    @Test
    void pararSemDonoOfereceCompraSeHouverSaldo() {
        ContextoFalso contexto = new ContextoFalso(5);
        terreno.aoParar(new Jogador("Ana", "Chapeu", 1500), contexto);
        assertSame(terreno, contexto.oferta);
    }

    @Test
    void pararSemDonoESemSaldoNaoOfereceNada() {
        ContextoFalso contexto = new ContextoFalso(5);
        terreno.aoParar(new Jogador("Pobre", "Pe", 10), contexto);
        assertNull(contexto.oferta);
    }

    @Test
    void pararNaPropriaPropriedadeNaoCobraAluguel() {
        Jogador ana = new Jogador("Ana", "Chapeu", 1500);
        terreno.comprarPor(ana);
        ContextoFalso contexto = new ContextoFalso(5);
        terreno.aoParar(ana, contexto);
        assertEquals(-1, contexto.aluguelPago);
        assertEquals(1440, ana.saldo());
    }
}
