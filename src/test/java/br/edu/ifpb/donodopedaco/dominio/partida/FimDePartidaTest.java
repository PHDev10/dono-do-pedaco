package br.edu.ifpb.donodopedaco.dominio.partida;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

public class FimDePartidaTest extends BasePartidaTest {

    /** Ana cai no imposto (R$ 200) com R$ 100 e declara falencia: sobra so o Bruno. */
    private void anaFaleEmDuasPessoas() {
        ficarComSaldo(ana, 100);
        partida.lancarDados();
        partida.declararFalencia();
    }

    /** Um turno completo sem dividas nem duplas: quem joga anda 9 casas por vez (imposto, oferta...). */
    private void turno() {
        partida.lancarDados();
        resolverEEncerrar();
    }

    @Test
    void semLimiteTerminaQuandoRestaUmSolvente() {
        iniciar(3, 6);
        anaFaleEmDuasPessoas();
        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, partida.fase());
        DesfechoDaPartida desfecho = partida.desfecho().orElseThrow();
        assertEquals(1, desfecho.vencedores().size());
        assertEquals("Bruno", desfecho.vencedores().get(0).nome());
        assertEquals("Todos os outros jogadores faliram", desfecho.motivo());
        assertEquals(1, desfecho.rodadasJogadas());
        assertEquals(1, partida.rodadaAtual());
        assertTrue(houveEvento("fim:Todos os outros"));
        assertFalse(houveEvento("vez:"));
    }

    @Test
    void depoisDoFimTodosOsComandosDeJogoSaoRecusados() {
        iniciar(3, 6);
        anaFaleEmDuasPessoas();
        assertThrows(ComandoForaDeFaseException.class, partida::lancarDados);
        assertThrows(ComandoForaDeFaseException.class, partida::comprarPropriedade);
        assertThrows(ComandoForaDeFaseException.class, partida::recusarCompra);
        assertThrows(ComandoForaDeFaseException.class, partida::encerrarTurno);
        assertThrows(ComandoForaDeFaseException.class, partida::quitarDivida);
        assertThrows(ComandoForaDeFaseException.class, partida::declararFalencia);
        assertThrows(ComandoForaDeFaseException.class, partida::pagarFianca);
        assertThrows(ComandoForaDeFaseException.class, partida::usarCartaDeSaida);
        assertThrows(ComandoForaDeFaseException.class, () -> partida.construir(1));
        assertThrows(ComandoForaDeFaseException.class, () -> partida.venderMelhoria(1));
        assertThrows(ComandoForaDeFaseException.class, () -> partida.venderAoBanco(1));
        assertFalse(partida.podeConstruir(1));
        assertFalse(partida.podeVenderAoBanco(1));
        assertTrue(partida.dividaPendente().isEmpty());
    }

    @Test
    void comLimiteContaRodadasEEncerraAoFecharAUltima() {
        iniciarComModo(new ModoComLimite(2), 2, 3, 6, 3, 6, 3, 6, 3, 6);
        assertEquals(1, partida.rodadaAtual());
        turno(); // Ana
        assertEquals(1, partida.rodadaAtual());
        turno(); // Bruno fecha a rodada 1
        assertEquals(2, partida.rodadaAtual());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        turno(); // Ana
        assertTrue(partida.desfecho().isEmpty());
        turno(); // Bruno fecha a rodada 2
        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, partida.fase());
        assertEquals(2, partida.desfecho().orElseThrow().rodadasJogadas());
        assertEquals(2, partida.rodadaAtual());
    }

    @Test
    void comLimiteVenceOMaiorPatrimonio() {
        iniciarComModo(new ModoComLimite(2), 2, 3, 6, 3, 6, 3, 6, 3, 6);
        ana.receber(100);
        for (int i = 0; i < 4; i++) {
            turno();
        }
        DesfechoDaPartida desfecho = partida.desfecho().orElseThrow();
        assertEquals(1, desfecho.vencedores().size());
        assertEquals("Ana", desfecho.vencedores().get(0).nome());
        assertEquals("Limite de 2 rodadas atingido", desfecho.motivo());
    }

    @Test
    void empateDePatrimonioGeraVariosVencedores() {
        iniciarComModo(new ModoComLimite(2), 2, 3, 6, 3, 6, 3, 6, 3, 6);
        for (int i = 0; i < 4; i++) {
            turno();
        }
        DesfechoDaPartida desfecho = partida.desfecho().orElseThrow();
        assertEquals(2, desfecho.vencedores().size());
        assertTrue(desfecho.motivo().contains("empate"));
    }

    @Test
    void patrimonioContaPrecoDasPropriedadesECustoDasMelhorias() {
        iniciar(3, 6);
        for (int i : new int[] {1, 2, 27}) {
            propriedadeEm(i).comprarPor(ana);
        }
        partida.construir(1);
        partida.construir(2);
        ana.receber(70);
        // saldo 1500 - 200 - 100 + 70 = 1270; propriedades 200; melhorias 2 x 50
        assertEquals(1270 + 200 + 100, ana.patrimonio());
    }

    @Test
    void melhoriasDecidemOVencedorPorPatrimonio() {
        iniciarComModo(new ModoComLimite(2), 2, 3, 6, 3, 6, 3, 6, 3, 6);
        for (int i : new int[] {1, 2, 27}) {
            propriedadeEm(i).comprarPor(ana);
        }
        partida.construir(1); // Ana: 1250 de saldo, mas 1500 de patrimonio
        ficarComSaldo(bruno, 1480);
        for (int i = 0; i < 4; i++) {
            turno();
        }
        DesfechoDaPartida desfecho = partida.desfecho().orElseThrow();
        assertEquals(1, desfecho.vencedores().size());
        assertEquals("Ana", desfecho.vencedores().get(0).nome());
    }

    @Test
    void comLimiteUmSobreviventeAntesDoLimiteVenceCitandoAFalencia() {
        iniciarComModo(new ModoComLimite(5), 2, 3, 6);
        anaFaleEmDuasPessoas();
        DesfechoDaPartida desfecho = partida.desfecho().orElseThrow();
        assertEquals("Bruno", desfecho.vencedores().get(0).nome());
        assertEquals("Todos os outros jogadores faliram", desfecho.motivo());
        assertEquals(1, desfecho.rodadasJogadas());
    }

    @Test
    void falenciaNaUltimaRodadaDoLimiteAindaRespeitaOLimite() {
        iniciarComModo(new ModoComLimite(1), 3, 3, 6, 3, 6, 3, 6);
        turno(); // Ana
        turno(); // Bruno
        ficarComSaldo(carla, 100);
        partida.lancarDados(); // Carla cai no imposto sem saldo
        partida.declararFalencia(); // fecha a rodada 1 com dois solventes
        DesfechoDaPartida desfecho = partida.desfecho().orElseThrow();
        assertEquals(1, desfecho.rodadasJogadas());
        assertEquals(2, desfecho.vencedores().size()); // Ana e Bruno empatados
        assertTrue(desfecho.motivo().startsWith("Limite de 1 rodadas"));
    }
}
