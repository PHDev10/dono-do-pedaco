package br.edu.ifpb.donodopedaco.dominio.carta;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.partida.BasePartidaTest;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import org.junit.jupiter.api.Test;

public class CartasTest extends BasePartidaTest {

    /** Ana cai na casa 3 (Sorte ou Reves) e saca a unica carta do baralho. */
    private void sacar(Carta carta) {
        iniciar(List.of(carta, new CartaReceber("reserva", 1)), 1, 2);
        partida.lancarDados();
    }

    @Test
    void receberValor() {
        sacar(new CartaReceber("ganhou", 80));
        assertEquals(1580, ana.saldo());
        assertTrue(houveEvento("carta:Ana:ganhou"));
    }

    @Test
    void pagarValor() {
        sacar(new CartaPagar("perdeu", 90));
        assertEquals(1410, ana.saldo());
    }

    @Test
    void avancarAteCasaSemPassarPeloInicioNaoPagaBonus() {
        sacar(new CartaAvancarAte("vai", 15));
        assertEquals(15, ana.posicao());
        assertEquals(1500, ana.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, partida.fase()); // Tambau livre
    }

    @Test
    void avancarAtePassandoPeloInicioPagaBonus() {
        iniciar(List.of(new CartaAvancarAte("vai", 5)), 1, 2);
        ana.irPara(16); // 16 + 3 = 19 (Sorte)
        partida.lancarDados();
        assertEquals(5, ana.posicao());
        assertEquals(1700, ana.saldo());
        assertTrue(houveEvento("volta:Ana:200"));
    }

    @Test
    void voltarTresCasasAplicaACasaDeChegada() {
        iniciar(List.of(new CartaVoltar("volta", 3)), 1, 2);
        ana.irPara(16);
        partida.lancarDados(); // casa 19 -> volta para 16 (comercial livre)
        assertEquals(16, ana.posicao());
        assertEquals(1500, ana.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, partida.fase());
    }

    @Test
    void voltarTresCasasDoInicioDaAVoltaPeloTabuleiroSemBonus() {
        iniciar(List.of(new CartaVoltar("volta", 3)), 1, 2);
        partida.lancarDados(); // casa 3 -> 0
        assertEquals(0, ana.posicao());
        assertEquals(1500, ana.saldo());
    }

    @Test
    void irParaPrisaoPrendeSemBonus() {
        sacar(new CartaIrParaPrisao("preso"));
        assertTrue(ana.preso());
        assertEquals(7, ana.posicao());
        assertEquals(1500, ana.saldo());
    }

    @Test
    void saidaLivreFicaComOJogadorAteSerUsadaEDepoisVoltaAoBaralho() {
        iniciar(List.of(new CartaSaidaLivre("saida"), new CartaReceber("reserva", 1)), 1, 2, 3, 6);
        partida.lancarDados(); // Ana saca a carta de saida
        assertEquals(1, ana.quantidadeDeCartasDeSaida());
        assertEquals(1, tabuleiro.baralho().quantidade()); // so a reserva ficou
        ana.irPara(7);
        ana.prender();
        partida.encerrarTurno();
        partida.lancarDados(); // Bruno cai no imposto
        partida.encerrarTurno();
        partida.usarCartaDeSaida(); // volta a vez da Ana, presa
        assertFalse(ana.preso());
        assertEquals(0, ana.quantidadeDeCartasDeSaida());
        assertEquals(2, tabuleiro.baralho().quantidade());
    }

    @Test
    void pagarATodosDebitaDeAnaECreditaOsOutros() {
        sacar(new CartaPagarATodos("festa", 30));
        assertEquals(1470, ana.saldo());
        assertEquals(1530, bruno.saldo());
    }

    @Test
    void receberDeTodosCreditaAnaEDebitaOsOutros() {
        sacar(new CartaReceberDeTodos("vaquinha", 25));
        assertEquals(1525, ana.saldo());
        assertEquals(1475, bruno.saldo());
    }

    @Test
    void presoTambemEhCobradoPorCartaDeTodos() {
        iniciar(List.of(new CartaReceberDeTodos("vaquinha", 25)), 1, 2);
        bruno.irPara(7);
        bruno.prender();
        partida.lancarDados();
        assertEquals(1475, bruno.saldo());
    }

    @Test
    void cartaUsadaVoltaAoFimDoBaralho() {
        Carta a = new CartaReceber("a", 1);
        Carta b = new CartaReceber("b", 1);
        Baralho baralho = new Baralho(List.of(a, b), new SemEmbaralhar());
        Carta sacada = baralho.sacar();
        baralho.devolver(sacada);
        assertSame(b, baralho.sacar());
        assertSame(a, baralho.sacar());
    }

    @Test
    void embaralhadorInjetadoControlaAOrdem() {
        Carta a = new CartaReceber("a", 1);
        Carta b = new CartaReceber("b", 1);
        Baralho baralho = new Baralho(List.of(a, b), Collections::reverse);
        assertSame(b, baralho.sacar());
    }

    @Test
    void baralhoPadraoTemQuatorzeCartasDistintasComOsEfeitosPedidos() {
        List<Carta> cartas = new CartasPadrao().criar();
        assertEquals(14, cartas.size());
        assertEquals(14, new HashSet<>(cartas.stream().map(Carta::texto).toList()).size());
        for (Class<?> tipo : List.of(CartaReceber.class, CartaPagar.class, CartaAvancarAte.class,
                CartaVoltar.class, CartaIrParaPrisao.class, CartaSaidaLivre.class,
                CartaPagarATodos.class, CartaReceberDeTodos.class)) {
            assertTrue(cartas.stream().anyMatch(c -> c.getClass() == tipo), tipo.getSimpleName());
        }
        assertEquals(1, cartas.stream().filter(Carta::ficaComJogador).count());
        assertFalse(cartas.isEmpty());
    }
}
