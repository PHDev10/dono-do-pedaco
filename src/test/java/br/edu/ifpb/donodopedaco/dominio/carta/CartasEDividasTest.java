package br.edu.ifpb.donodopedaco.dominio.carta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.partida.BasePartidaTest;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Cartas que mexem em dinheiro com varios jogadores: filas de divida e jogadores falidos. */
public class CartasEDividasTest extends BasePartidaTest {

    @Test
    void filaDeDividasDoPagarATodosQuitaUmaDeCadaVez() {
        iniciarEmTres(List.of(new CartaPagarATodos("festa", 30)), 1, 2);
        propriedadeEm(5).comprarPor(ana);
        ficarComSaldo(ana, 20);
        partida.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertSame(bruno, partida.dividaPendente().orElseThrow().credor().orElseThrow());
        assertTrue(houveEvento("divida:Ana>Bruno:30"));
        assertTrue(houveEvento("divida:Ana>Carla:30"));
        assertEquals(20, ana.saldo());
        assertEquals(1500, bruno.saldo());

        partida.venderAoBanco(5); // saldo 120
        partida.quitarDivida();
        assertEquals(90, ana.saldo());
        assertEquals(1530, bruno.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertSame(carla, partida.dividaPendente().orElseThrow().credor().orElseThrow());

        partida.quitarDivida();
        assertEquals(60, ana.saldo());
        assertEquals(1530, carla.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
    }

    @Test
    void pagarATodosPagaNaHoraQuemTemSaldoEEnfileiraSoOQueFalta() {
        iniciarEmTres(List.of(new CartaPagarATodos("festa", 30)), 1, 2);
        ficarComSaldo(ana, 40);
        partida.lancarDados();
        assertEquals(10, ana.saldo());
        assertEquals(1530, bruno.saldo()); // primeiro credor pago na hora
        assertSame(carla, partida.dividaPendente().orElseThrow().credor().orElseThrow());
        assertEquals(1500, carla.saldo());
    }

    @Test
    void falenciaCancelaAsDividasRestantesDaFila() {
        iniciarEmTres(List.of(new CartaPagarATodos("festa", 30)), 1, 2);
        propriedadeEm(5).comprarPor(ana);
        ficarComSaldo(ana, 20);
        partida.lancarDados();
        partida.declararFalencia();
        assertTrue(ana.falido());
        assertTrue(partida.dividaPendente().isEmpty());
        assertEquals(1520, bruno.saldo()); // primeiro credor fica com tudo
        assertEquals(1500, carla.saldo());
        assertSame(bruno, propriedadeEm(5).dono().orElseThrow());
        assertEquals("Bruno", partida.jogadorDaVez().nome());
    }

    @Test
    void falidoNaoPagaNemRecebeDeCartasQueMexemComTodos() {
        iniciarEmTres(List.of(new CartaPagarATodos("festa", 30)), 1, 2);
        bruno.declararFalido(1);
        partida.lancarDados();
        assertEquals(1470, ana.saldo());
        assertEquals(1500, bruno.saldo());
        assertEquals(1530, carla.saldo());
    }

    @Test
    void falidoNaoPagaNaCartaReceberDeTodos() {
        iniciarEmTres(List.of(new CartaReceberDeTodos("vaquinha", 25)), 1, 2);
        bruno.declararFalido(1);
        partida.lancarDados();
        assertEquals(1525, ana.saldo());
        assertEquals(1500, bruno.saldo());
        assertEquals(1475, carla.saldo());
    }

    @Test
    void receberDeTodosCobraSoOQueOJogadorTemSemCriarDinheiro() {
        iniciarEmTres(List.of(new CartaReceberDeTodos("vaquinha", 25)), 1, 2);
        ficarComSaldo(carla, 10);
        partida.lancarDados();
        assertEquals(1500 + 25 + 10, ana.saldo());
        assertEquals(0, carla.saldo());
        assertEquals(1475, bruno.saldo());
        assertTrue(partida.dividaPendente().isEmpty());
        assertFalse(carla.falido());
    }
}
