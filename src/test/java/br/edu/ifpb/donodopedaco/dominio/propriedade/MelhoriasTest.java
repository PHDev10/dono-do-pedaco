package br.edu.ifpb.donodopedaco.dominio.propriedade;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.BasePartidaTest;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoFalso;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class MelhoriasTest extends BasePartidaTest {

    private static final int[] MARROM = {1, 2, 27};

    @BeforeEach
    void preparar() {
        iniciar(1, 3); // dados so para a fase de testes que lancam
    }

    private Propriedade casa(int indice) {
        return tabuleiro.propriedadeEm(indice).orElseThrow();
    }

    private void donoDoGrupoMarrom(Jogador jogador) {
        for (int i : MARROM) {
            casa(i).comprarPor(jogador);
        }
    }

    private int aluguelParaBruno(int indice) {
        ContextoFalso contexto = new ContextoFalso(7);
        casa(indice).aoParar(bruno, contexto);
        return contexto.aluguelPago;
    }

    @Test
    void grupoCompletoSemMelhoriasDobraOAluguelBase() {
        casa(1).comprarPor(ana);
        casa(2).comprarPor(ana);
        assertEquals(4, aluguelParaBruno(1));
        casa(27).comprarPor(ana);
        assertEquals(8, aluguelParaBruno(1));
        assertEquals(12, aluguelParaBruno(27));
    }

    @Test
    void grupoDeTerrenosConheceDonoENiveis() {
        GrupoDeTerrenos marrom = ((Terreno) casa(1)).grupoDeTerrenos().orElseThrow();
        assertEquals(3, marrom.terrenos().size());
        assertFalse(marrom.completoPor(ana));
        donoDoGrupoMarrom(ana);
        assertTrue(marrom.completoPor(ana));
        assertFalse(marrom.completoPor(bruno));
        assertEquals(0, marrom.maiorNivel());
        partida.construir(1);
        assertEquals(0, marrom.menorNivel());
        assertEquals(1, marrom.maiorNivel());
        assertTrue(marrom.temMelhorias());
    }

    @Test
    void comMelhoriasUsaATabelaEOutrosTerrenosVoltamAoAluguelBase() {
        donoDoGrupoMarrom(ana);
        partida.construir(1);
        assertEquals(10, aluguelParaBruno(1));
        assertEquals(4, aluguelParaBruno(2)); // grupo tem melhorias: sem dobro
    }

    @Test
    void tabelaCompletaDoMarromSeguePrimeiroTerrenoPorNivel() {
        donoDoGrupoMarrom(ana);
        int[] esperado = {10, 30, 90, 160, 250};
        for (int nivel = 1; nivel <= 5; nivel++) {
            for (int i : MARROM) {
                partida.construir(i);
            }
            assertEquals(esperado[nivel - 1], aluguelParaBruno(1));
            assertEquals(nivel, casa(1).nivelDeMelhoria());
        }
        assertEquals(1300 - 15 * 50 + (10 + 30 + 90 + 160 + 250), ana.saldo()); // 15 construcoes + 5 alugueis
    }

    @Test
    void construcaoUniformeRejeitaDesnivelar() {
        donoDoGrupoMarrom(ana);
        partida.construir(1);
        assertFalse(partida.podeConstruir(1));
        assertTrue(partida.podeConstruir(2));
        AcaoNaoPermitidaException erro = assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
        assertTrue(erro.getMessage().contains("uniforme"));
        assertEquals(1, casa(1).nivelDeMelhoria());
    }

    @Test
    void naoConstroiSemGrupoCompleto() {
        casa(1).comprarPor(ana);
        casa(2).comprarPor(ana);
        assertFalse(partida.podeConstruir(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
    }

    @Test
    void naoConstroiSemSaldo() {
        donoDoGrupoMarrom(ana);
        ana.pagar(ana.saldo() - 40);
        assertFalse(partida.podeConstruir(1));
        AcaoNaoPermitidaException erro = assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
        assertTrue(erro.getMessage().contains("Saldo insuficiente"));
        assertEquals(40, ana.saldo());
    }

    @Test
    void naoConstroiAcimaDoHotel() {
        donoDoGrupoMarrom(ana);
        for (int nivel = 1; nivel <= 5; nivel++) {
            for (int i : MARROM) {
                partida.construir(i);
            }
        }
        assertFalse(partida.podeConstruir(1));
        AcaoNaoPermitidaException erro = assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
        assertTrue(erro.getMessage().contains("hotel"));
    }

    @Test
    void construirCobraCustoEAvisaOuvinte() {
        donoDoGrupoMarrom(ana);
        int antes = ana.saldo();
        partida.construir(2);
        assertEquals(antes - 50, ana.saldo());
        assertTrue(eventos.contains("construida:Ana:Mandacaru:1"));
    }

    @Test
    void venderMelhoriaDevolveMetadeEEhUniforme() {
        donoDoGrupoMarrom(ana);
        partida.construir(1);
        partida.construir(2);
        partida.construir(27);
        partida.construir(1); // 1 no nivel 2; 2 e 27 no nivel 1
        assertFalse(partida.podeVenderMelhoria(2));
        assertTrue(partida.podeVenderMelhoria(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderMelhoria(2));
        int antes = ana.saldo();
        partida.venderMelhoria(1);
        assertEquals(antes + 25, ana.saldo());
        assertEquals(1, casa(1).nivelDeMelhoria());
        assertTrue(eventos.contains("melhoriaVendida:Ana:Alto do Mateus:1"));
        assertTrue(partida.podeVenderMelhoria(2));
    }

    @Test
    void venderMelhoriaSemMelhoriaFalha() {
        donoDoGrupoMarrom(ana);
        assertFalse(partida.podeVenderMelhoria(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderMelhoria(1));
    }

    @Test
    void venderAoBancoDevolveMetadeELiberaAPropriedade() {
        casa(5).comprarPor(ana);
        int antes = ana.saldo();
        assertEquals(100, partida.valorDeVendaAoBanco(5));
        partida.venderAoBanco(5);
        assertEquals(antes + 100, ana.saldo());
        assertTrue(casa(5).dono().isEmpty());
        assertEquals(0, ana.propriedades().size());
        assertTrue(casa(5).podeSerCompradaPor(bruno));
        assertTrue(eventos.contains("banco:Ana:Feira Central de Guarabira:100"));
    }

    @Test
    void venderTerrenoSemMelhoriasNoGrupoFunciona() {
        casa(1).comprarPor(ana);
        assertTrue(partida.podeVenderAoBanco(1));
        assertEquals(30, partida.valorDeVendaAoBanco(1));
        partida.venderAoBanco(1);
        assertTrue(casa(1).dono().isEmpty());
    }

    @Test
    void venderAoBancoEhRejeitadoComMelhoriasNoGrupo() {
        donoDoGrupoMarrom(ana);
        partida.construir(1);
        for (int i : MARROM) {
            assertFalse(partida.podeVenderAoBanco(i));
            assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderAoBanco(i));
        }
        partida.venderMelhoria(1);
        assertTrue(partida.podeVenderAoBanco(2));
    }

    @Test
    void naoMexeNaPropriedadeDeOutroJogador() {
        casa(5).comprarPor(bruno);
        assertFalse(partida.podeVenderAoBanco(5));
        assertEquals(0, partida.valorDeVendaAoBanco(5));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderAoBanco(5));
        donoDoGrupoMarrom(bruno);
        assertFalse(partida.podeConstruir(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
    }

    @Test
    void acoesSoNasFasesDeDadosEFimDoTurno() {
        donoDoGrupoMarrom(ana);
        casa(4).comprarPor(bruno); // com dono, nao ha oferta de compra
        partida.lancarDados(); // (1,3): casa 4, de Bruno; Ana paga aluguel
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
        assertTrue(partida.podeConstruir(1));
        partida.construir(1);
    }

    @Test
    void acoesSaoRecusadasDuranteADecisaoDeCompra() {
        donoDoGrupoMarrom(ana);
        partida.lancarDados(); // casa 4 livre: oferta de compra
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, partida.fase());
        assertFalse(partida.podeConstruir(1));
        assertFalse(partida.podeVenderAoBanco(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderMelhoria(1));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderAoBanco(1));
        partida.recusarCompra();
        assertTrue(partida.podeConstruir(1));
    }

    @Test
    void acoesSaoSempreDoJogadorDaVez() {
        donoDoGrupoMarrom(bruno);
        // Ana e a da vez; o grupo e do Bruno
        assertFalse(partida.podeConstruir(1));
        partida.lancarDados();
        resolverEEncerrar();
        assertEquals("Bruno", partida.jogadorDaVez().nome());
        assertTrue(partida.podeConstruir(1));
        partida.construir(1);
        assertEquals(1, casa(1).nivelDeMelhoria());
    }

    @Test
    void empresasEComerciaisNaoAceitamMelhoriasMasPodemSerVendidos() {
        casa(4).comprarPor(ana);
        casa(5).comprarPor(ana);
        for (int i : new int[] {4, 5}) {
            assertFalse(partida.podeConstruir(i));
            assertFalse(partida.podeVenderMelhoria(i));
            assertTrue(partida.podeVenderAoBanco(i));
            assertEquals(0, casa(i).nivelDeMelhoria());
            assertEquals(0, casa(i).custoDeMelhoria());
        }
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(4));
        assertEquals(75, partida.valorDeVendaAoBanco(4));
    }

    @Test
    void casaQueNaoEPropriedadeNaoTemAcoes() {
        assertFalse(partida.podeConstruir(0));
        assertFalse(partida.podeVenderAoBanco(9));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.venderAoBanco(7));
    }

    @Test
    void aluguelDeEmpresaEComercialNaoMudouComTerrenosMelhorados() {
        donoDoGrupoMarrom(ana);
        casa(5).comprarPor(ana);
        casa(4).comprarPor(ana);
        partida.construir(1);
        assertEquals(25, aluguelParaBruno(5));
        ContextoFalso contexto = new ContextoFalso(10);
        casa(4).aoParar(bruno, contexto);
        assertEquals(40, contexto.aluguelPago);
    }

    @Test
    void custosPorGrupoSaoOsDefinidos() {
        assertEquals(50, casa(1).custoDeMelhoria());
        assertEquals(50, casa(6).custoDeMelhoria());
        assertEquals(100, casa(13).custoDeMelhoria());
        assertEquals(100, casa(24).custoDeMelhoria());
    }
}
