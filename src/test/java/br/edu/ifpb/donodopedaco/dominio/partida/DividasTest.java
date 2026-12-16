package br.edu.ifpb.donodopedaco.dominio.partida;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.divida.Divida;
import org.junit.jupiter.api.Test;

public class DividasTest extends BasePartidaTest {

    /** Bruno e dono da Empresa da casa 4: Ana (dados 1+3) paga 4 x 4 = R$ 16 de aluguel. */
    private void anaDeveAluguelAoBruno(int saldoDaAna) {
        iniciar(1, 3);
        propriedadeEm(4).comprarPor(bruno);
        propriedadeEm(5).comprarPor(ana); // algo para vender depois
        ficarComSaldo(ana, saldoDaAna);
        partida.lancarDados();
    }

    @Test
    void pagamentoComSaldoSuficienteContinuaImediatoESemDivida() {
        iniciar(1, 3);
        propriedadeEm(4).comprarPor(bruno);
        partida.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
        assertTrue(partida.dividaPendente().isEmpty());
        assertEquals(1484, ana.saldo());
        assertEquals(1350 + 16, bruno.saldo());
        assertTrue(houveEvento("aluguel:Ana>Bruno:16"));
    }

    @Test
    void faltaDeSaldoCriaDividaSemTransferirNada() {
        anaDeveAluguelAoBruno(10);
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        Divida divida = partida.dividaPendente().orElseThrow();
        assertEquals(16, divida.valor());
        assertSame(bruno, divida.credor().orElseThrow());
        assertEquals(10, ana.saldo());
        assertEquals(1350, bruno.saldo());
        assertTrue(houveEvento("divida:Ana>Bruno:16"));
        assertFalse(houveEvento("aluguel:"));
    }

    @Test
    void quitarSemSaldoEhRecusadoEMantemADivida() {
        anaDeveAluguelAoBruno(10);
        AcaoNaoPermitidaException erro = assertThrows(AcaoNaoPermitidaException.class, partida::quitarDivida);
        assertTrue(erro.getMessage().contains("Saldo insuficiente"));
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertEquals(10, ana.saldo());
    }

    @Test
    void quitarDepoisDeVenderPropriedadeTransfereERetomaOTurno() {
        anaDeveAluguelAoBruno(10);
        partida.venderAoBanco(5); // +100
        assertEquals(110, ana.saldo());
        partida.quitarDivida();
        assertEquals(94, ana.saldo());
        assertEquals(1366, bruno.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
        assertTrue(partida.dividaPendente().isEmpty());
        assertTrue(houveEvento("quitada:Ana:16"));
        assertTrue(houveEvento("aluguel:Ana>Bruno:16"));
    }

    @Test
    void quitarDepoisDeVenderMelhoria() {
        iniciar(1, 3);
        propriedadeEm(4).comprarPor(bruno);
        for (int i : new int[] {1, 2, 27}) {
            propriedadeEm(i).comprarPor(ana);
        }
        partida.construir(1);
        ficarComSaldo(ana, 10);
        partida.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        partida.venderMelhoria(1); // +25
        partida.quitarDivida();
        assertEquals(19, ana.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
    }

    @Test
    void dividaComOBancoVemDeImpostoEFicaPendenteAteQuitar() {
        iniciar(3, 6); // casa 9: Imposto de Renda, R$ 200
        propriedadeEm(5).comprarPor(ana);
        ficarComSaldo(ana, 100);
        partida.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertTrue(partida.dividaPendente().orElseThrow().credor().isEmpty());
        assertTrue(houveEvento("divida:Ana>Banco:200"));
        assertFalse(houveEvento("imposto:"));
        partida.venderAoBanco(5);
        partida.quitarDivida();
        assertEquals(0, ana.saldo());
        assertEquals(1500, bruno.saldo());
        assertTrue(houveEvento("imposto:Ana:200"));
    }

    @Test
    void saldoNuncaFicaNegativo() {
        anaDeveAluguelAoBruno(10);
        assertTrue(ana.saldo() >= 0);
        assertThrows(IllegalStateException.class, () -> ana.pagar(11));
    }

    @Test
    void comandosForaDaQuitacaoSaoRecusados() {
        anaDeveAluguelAoBruno(10);
        assertThrows(ComandoForaDeFaseException.class, partida::lancarDados);
        assertThrows(ComandoForaDeFaseException.class, partida::comprarPropriedade);
        assertThrows(ComandoForaDeFaseException.class, partida::recusarCompra);
        assertThrows(ComandoForaDeFaseException.class, partida::encerrarTurno);
        assertThrows(ComandoForaDeFaseException.class, partida::pagarFianca);
        assertThrows(ComandoForaDeFaseException.class, partida::usarCartaDeSaida);
        AcaoNaoPermitidaException erro = assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
        assertTrue(erro.getMessage().contains("etapa do turno"), erro.getMessage());
        assertFalse(partida.podeConstruir(1));
        assertTrue(partida.podeVenderAoBanco(5));
    }

    @Test
    void quitarOuFalirForaDaQuitacaoEhRecusado() {
        iniciar(1, 3);
        assertThrows(ComandoForaDeFaseException.class, partida::quitarDivida);
        assertThrows(ComandoForaDeFaseException.class, partida::declararFalencia);
    }

    @Test
    void dividaEmJogadaDeDuplaMantemAJogadaExtraDepoisDeQuitar() {
        iniciar(2, 2);
        propriedadeEm(4).comprarPor(bruno);
        propriedadeEm(5).comprarPor(ana);
        ficarComSaldo(ana, 10);
        partida.lancarDados(); // dupla 2+2 cai na casa 4: aluguel 16 vira divida
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        partida.venderAoBanco(5);
        partida.quitarDivida();
        partida.encerrarTurno();
        assertEquals("Ana", partida.jogadorDaVez().nome());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        assertTrue(houveEvento("extra:Ana"));
    }

    @Test
    void fiancaObrigatoriaSemSaldoViraDivida() {
        iniciar(1, 2, 1, 3, 1, 2, 1, 3, 1, 2);
        ana.irPara(7);
        ana.prender();
        propriedadeEm(5).comprarPor(ana);
        ficarComSaldo(ana, 20);
        for (int tentativa = 1; tentativa <= 2; tentativa++) {
            partida.lancarDados(); // Ana falha
            resolverEEncerrar();
            partida.lancarDados(); // Bruno
            resolverEEncerrar();
        }
        partida.lancarDados(); // terceira falha: fianca de R$ 50 sem saldo
        assertFalse(ana.preso());
        assertEquals(10, ana.posicao());
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertTrue(houveEvento("divida:Ana>Banco:50"));
        assertTrue(houveEvento("liberto:Ana:Fiança obrigatória"));
        partida.venderAoBanco(5);
        partida.quitarDivida();
        assertEquals(70, ana.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
    }

    private void assertSame(Object esperado, Object atual) {
        org.junit.jupiter.api.Assertions.assertSame(esperado, atual);
    }
}
