package br.edu.ifpb.donodopedaco.dominio.partida;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import org.junit.jupiter.api.Test;

public class DuplasTest extends BasePartidaTest {

    @Test
    void duplaDaJogadaExtraAoEncerrarOTurno() {
        iniciar(1, 1);
        partida.lancarDados();
        resolverEEncerrar();
        assertSame(ana);
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        assertTrue(houveEvento("extra:Ana"));
        assertFalse(houveEvento("vez:"));
    }

    @Test
    void semDuplaOTurnoPassaParaOProximo() {
        iniciar(3, 6); // imposto de renda, sem oferta
        partida.lancarDados();
        partida.encerrarTurno();
        assertSame(bruno);
        assertFalse(houveEvento("extra:"));
    }

    @Test
    void terceiraDuplaSeguidaVaiDiretoParaPrisaoSemAndarNemReceberBonus() {
        iniciar(1, 1, 2, 2, 3, 3);
        partida.lancarDados(); // casa 2
        resolverEEncerrar();
        partida.lancarDados(); // casa 6
        resolverEEncerrar();
        assertEquals(6, ana.posicao());
        partida.lancarDados(); // terceira dupla: nao anda, vai para a prisao
        assertTrue(ana.preso());
        assertEquals(7, ana.posicao());
        assertEquals(1500, ana.saldo());
        assertTrue(houveEvento("preso:Ana:Terceira dupla"));
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
        partida.encerrarTurno();
        assertSame(bruno);
    }

    @Test
    void duplaSeguidaPorDuplaNaoContaSeHouverLancamentoComum() {
        iniciar(1, 1, 3, 6, 1, 1, 2, 2, 3, 3);
        partida.lancarDados(); // dupla: casa 2
        resolverEEncerrar();
        partida.lancarDados(); // 3+6 nao e dupla: a sequencia quebra
        resolverEEncerrar(); // vez de Bruno
        assertSame(bruno);
        assertFalse(ana.preso());
    }

    @Test
    void duplaQueLevaAPrisaoNaoDaJogadaExtra() {
        iniciar(1, 1);
        ana.irPara(19);
        partida.lancarDados(); // casa 21: Va para a Prisao
        assertTrue(ana.preso());
        partida.encerrarTurno();
        assertSame(bruno);
    }

    private void assertSame(Jogador esperado) {
        assertEquals(esperado.nome(), partida.jogadorDaVez().nome());
    }
}
