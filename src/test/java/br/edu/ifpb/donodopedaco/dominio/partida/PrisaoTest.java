package br.edu.ifpb.donodopedaco.dominio.partida;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.carta.CartaSaidaLivre;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import org.junit.jupiter.api.Test;

class PrisaoTest extends BasePartidaTest {

    private void prenderAna() {
        ana.irPara(7);
        ana.prender();
    }

    @Test
    void cairEmVaParaPrisaoPrendeSemBonus() {
        iniciar(1, 2);
        ana.irPara(18);
        partida.lancarDados(); // 18 + 3 = 21
        assertTrue(ana.preso());
        assertEquals(7, ana.posicao());
        assertEquals(1500, ana.saldo());
        assertTrue(houveEvento("preso:Ana:Caiu em"));
    }

    @Test
    void passarPelaCasaDaPrisaoSemParaNaoPrende() {
        iniciar(3, 6);
        ana.irPara(2); // 2 + 9 = 11
        partida.lancarDados();
        assertFalse(ana.preso());
    }

    @Test
    void sairPorDuplaAndaASomaENaoJogaDeNovo() {
        iniciar(2, 2);
        prenderAna();
        partida.lancarDados();
        assertFalse(ana.preso());
        assertEquals(11, ana.posicao());
        assertTrue(houveEvento("liberto:Ana:Tirou dupla"));
        resolverEEncerrar();
        assertEquals("Bruno", partida.jogadorDaVez().nome());
    }

    @Test
    void semDuplaFicaPresoESemAndar() {
        iniciar(1, 2);
        prenderAna();
        partida.lancarDados();
        assertTrue(ana.preso());
        assertEquals(7, ana.posicao());
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
    }

    @Test
    void pagarFiancaLibertaAntesDeLancarEDebita50() {
        iniciar(1, 2);
        prenderAna();
        partida.pagarFianca();
        assertFalse(ana.preso());
        assertEquals(1450, ana.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        partida.lancarDados();
        assertEquals(10, ana.posicao());
    }

    @Test
    void fiancaSemSaldoEhRecusada() {
        iniciar();
        prenderAna();
        ana.pagar(1480);
        assertThrows(IllegalStateException.class, partida::pagarFianca);
        assertTrue(ana.preso());
        assertEquals(20, ana.saldo());
    }

    @Test
    void usarCartaDeSaidaLibertaEDevolveACartaAoBaralho() {
        iniciar();
        prenderAna();
        ana.guardarCartaDeSaida(new CartaSaidaLivre("saida"));
        int noBaralho = tabuleiro.baralho().quantidade();
        partida.usarCartaDeSaida();
        assertFalse(ana.preso());
        assertEquals(0, ana.quantidadeDeCartasDeSaida());
        assertEquals(noBaralho + 1, tabuleiro.baralho().quantidade());
        assertEquals(1500, ana.saldo());
    }

    @Test
    void usarCartaSemTerCartaLancaExcecao() {
        iniciar();
        prenderAna();
        assertThrows(IllegalStateException.class, partida::usarCartaDeSaida);
        assertTrue(ana.preso());
    }

    @Test
    void terceiraFalhaPagaFiancaObrigatoriaEAnda() {
        iniciar(1, 2, 1, 3, 1, 2, 1, 3, 1, 2);
        prenderAna();
        for (int tentativa = 1; tentativa <= 2; tentativa++) {
            partida.lancarDados();
            assertTrue(ana.preso());
            resolverEEncerrar();
            partida.lancarDados(); // Bruno
            resolverEEncerrar();
        }
        assertEquals(1500, ana.saldo());
        partida.lancarDados(); // terceira tentativa: 7 + 3 = 10
        assertFalse(ana.preso());
        assertEquals(1450, ana.saldo());
        assertEquals(10, ana.posicao());
        assertTrue(houveEvento("liberto:Ana:Pagou a fianca obrigatoria"));
    }

    @Test
    void presoAindaRecebeAluguel() {
        iniciar(1, 1);
        ((Propriedade) tabuleiro.casaEm(2)).comprarPor(bruno);
        bruno.irPara(7);
        bruno.prender();
        partida.lancarDados(); // Ana cai na casa 2, do Bruno preso
        assertEquals(1500 - 60 + 4, bruno.saldo());
        assertEquals(1496, ana.saldo());
    }

    @Test
    void comandosDeSaidaForaDeFaseOuSemPrisaoFalham() {
        iniciar(1, 2);
        assertThrows(IllegalStateException.class, partida::pagarFianca); // livre
        assertThrows(IllegalStateException.class, partida::usarCartaDeSaida);
        prenderAna();
        partida.lancarDados();
        assertThrows(ComandoForaDeFaseException.class, partida::pagarFianca);
        assertThrows(ComandoForaDeFaseException.class, partida::usarCartaDeSaida);
    }
}
