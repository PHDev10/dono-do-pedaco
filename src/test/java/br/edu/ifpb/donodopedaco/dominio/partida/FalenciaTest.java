package br.edu.ifpb.donodopedaco.dominio.partida;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.carta.CartaReceber;
import br.edu.ifpb.donodopedaco.dominio.carta.CartaSaidaLivre;
import java.util.List;
import org.junit.jupiter.api.Test;

public class FalenciaTest extends BasePartidaTest {

    /** Ana, com 10 no bolso, deve R$ 16 de aluguel a Bruno (dono da casa 4). Tem o grupo Marrom melhorado e uma carta. */
    private void anaFalidaParaOBruno(int... maisDados) {
        int[] dados = new int[2 + maisDados.length];
        dados[0] = 1;
        dados[1] = 3;
        System.arraycopy(maisDados, 0, dados, 2, maisDados.length);
        iniciarEmTres(List.of(new CartaReceber("neutra", 1)), dados);
        propriedadeEm(4).comprarPor(bruno);
        for (int i : new int[] {1, 2, 27}) {
            propriedadeEm(i).comprarPor(ana);
        }
        partida.construir(1);
        ana.guardarCartaDeSaida(new CartaSaidaLivre("saida"));
        ficarComSaldo(ana, 10);
        partida.lancarDados();
    }

    @Test
    void falenciaParaJogadorTransfereDinheiroPropriedadesECartaEZeraMelhorias() {
        anaFalidaParaOBruno();
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        partida.declararFalencia();

        assertTrue(ana.falido());
        assertEquals(1, ana.rodadaDaFalencia());
        assertEquals(0, ana.saldo());
        assertTrue(ana.propriedades().isEmpty());
        assertEquals(0, ana.quantidadeDeCartasDeSaida());

        assertEquals(1350 + 10, bruno.saldo());
        assertEquals(4, bruno.propriedades().size()); // casa 4 + as 3 do Marrom
        assertSame(bruno, propriedadeEm(1).dono().orElseThrow());
        for (int i : new int[] {1, 2, 27}) {
            assertEquals(0, propriedadeEm(i).nivelDeMelhoria());
        }
        assertEquals(1, bruno.quantidadeDeCartasDeSaida());
        assertTrue(houveEvento("falido:Ana>Bruno"));
        assertTrue(partida.dividaPendente().isEmpty());
    }

    @Test
    void falenciaEncerraOTurnoEPassaAVez() {
        anaFalidaParaOBruno();
        partida.declararFalencia();
        assertEquals("Bruno", partida.jogadorDaVez().nome());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        assertTrue(houveEvento("vez:Bruno"));
    }

    @Test
    void falidoSaiDaRotacaoDeVez() {
        anaFalidaParaOBruno(3, 6, 3, 6);
        partida.declararFalencia();
        partida.lancarDados(); // Bruno
        resolverEEncerrar();
        assertEquals("Carla", partida.jogadorDaVez().nome());
        partida.lancarDados(); // Carla
        resolverEEncerrar();
        assertEquals("Bruno", partida.jogadorDaVez().nome()); // Ana ficou de fora
        assertFalse(houveEvento("vez:Ana"));
    }

    @Test
    void falenciaNaoDaJogadaExtraMesmoComDupla() {
        iniciarEmTres(List.of(new CartaReceber("neutra", 1)), 2, 2);
        propriedadeEm(4).comprarPor(bruno);
        ficarComSaldo(ana, 10);
        partida.lancarDados(); // dupla, mas cai em divida
        partida.declararFalencia();
        assertEquals("Bruno", partida.jogadorDaVez().nome());
        assertFalse(houveEvento("extra:"));
    }

    @Test
    void falenciaParaOBancoLiberaPropriedadesEDevolveACartaAoBaralho() {
        iniciarEmTres(List.of(new CartaReceber("neutra", 1)), 3, 6); // casa 9: Imposto de Renda
        propriedadeEm(1).comprarPor(ana);
        propriedadeEm(5).comprarPor(ana);
        ana.guardarCartaDeSaida(new CartaSaidaLivre("saida"));
        ficarComSaldo(ana, 100);
        int noBaralho = tabuleiro.baralho().quantidade();
        partida.lancarDados();
        assertTrue(partida.dividaPendente().orElseThrow().credor().isEmpty());
        partida.declararFalencia();

        assertTrue(ana.falido());
        assertEquals(0, ana.saldo());
        assertTrue(propriedadeEm(1).dono().isEmpty());
        assertTrue(propriedadeEm(5).dono().isEmpty());
        assertEquals(60, propriedadeEm(1).preco()); // volta ao mercado com o preco de sempre
        assertEquals(noBaralho + 1, tabuleiro.baralho().quantidade());
        assertEquals(1500, bruno.saldo());
        assertEquals(1500, carla.saldo());
        assertTrue(houveEvento("falido:Ana>Banco"));
    }

    @Test
    void falirForaDaQuitacaoNaoEPermitido() {
        iniciarEmTres(List.of(new CartaReceber("neutra", 1)), 1, 3);
        assertThrows(ComandoForaDeFaseException.class, partida::declararFalencia);
        partida.lancarDados();
        assertThrows(ComandoForaDeFaseException.class, partida::declararFalencia);
    }
}
