package br.edu.ifpb.donodopedaco.dominio.jogador;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class JogadorTest {

    private final Jogador jogador = new Jogador("Ana", "Chapeu", 1500);

    @Test
    void moverSemVoltaNaoCompletaVolta() {
        assertFalse(jogador.mover(5, 28));
        assertEquals(5, jogador.posicao());
    }

    @Test
    void passarPeloInicioCompletaVolta() {
        jogador.mover(25, 28);
        assertTrue(jogador.mover(6, 28));
        assertEquals(3, jogador.posicao());
    }

    @Test
    void cairExatamenteNoInicioCompletaVolta() {
        jogador.mover(20, 28);
        assertTrue(jogador.mover(8, 28));
        assertEquals(0, jogador.posicao());
    }

    @Test
    void pagarAMovimentaSaldoDosDois() {
        Jogador outro = new Jogador("Bruno", "Carro", 1500);
        jogador.pagarA(outro, 100);
        assertEquals(1400, jogador.saldo());
        assertEquals(1600, outro.saldo());
    }

    @Test
    void valorNegativoELancadoComoErro() {
        assertThrows(IllegalArgumentException.class, () -> jogador.receber(-1));
    }
}
