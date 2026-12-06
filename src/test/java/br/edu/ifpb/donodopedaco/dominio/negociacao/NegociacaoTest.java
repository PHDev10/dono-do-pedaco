package br.edu.ifpb.donodopedaco.dominio.negociacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.carta.CartaReceber;
import br.edu.ifpb.donodopedaco.dominio.carta.CartaSaidaLivre;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.BasePartidaTest;
import br.edu.ifpb.donodopedaco.dominio.partida.ComandoForaDeFaseException;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoFalso;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NegociacaoTest extends BasePartidaTest {

    @BeforeEach
    void preparar() {
        iniciar(1, 3, 1, 3); // casa 4 (empresa): a decisao de compra so aparece se um teste lancar
    }

    private ItemDeNegociacao dinheiro(int valor) {
        return new ItemDinheiro(valor);
    }

    private ItemDeNegociacao casa(int indice) {
        return new ItemPropriedade(propriedadeEm(indice));
    }

    private ItemDeNegociacao cartas(int quantidade) {
        return new ItemCartaDeSaida(quantidade);
    }

    private void proporAoBruno(List<ItemDeNegociacao> oferece, List<ItemDeNegociacao> pede) {
        partida.proporTroca(bruno, oferece, pede);
    }

    private String motivoDaRecusa(List<ItemDeNegociacao> oferece, List<ItemDeNegociacao> pede) {
        return assertThrows(AcaoNaoPermitidaException.class, () -> proporAoBruno(oferece, pede)).getMessage();
    }

    // --- trocas validas ---

    @Test
    void dinheiroPorDinheiro() {
        proporAoBruno(List.of(dinheiro(100)), List.of(dinheiro(40)));
        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, partida.fase());
        assertTrue(partida.propostaPendente().isPresent());
        partida.aceitarProposta("Bruno");
        assertEquals(1440, ana.saldo());
        assertEquals(1560, bruno.saldo());
        assertTrue(partida.propostaPendente().isEmpty());
        assertTrue(houveEvento("propostaAceita:Bruno"));
    }

    @Test
    void propriedadePorDinheiro() {
        propriedadeEm(6).comprarPor(bruno);
        int antes = ana.saldo();
        proporAoBruno(List.of(dinheiro(150)), List.of(casa(6)));
        partida.aceitarProposta("Bruno");
        assertSame(ana, propriedadeEm(6).dono().orElseThrow());
        assertTrue(ana.propriedades().contains(propriedadeEm(6)));
        assertFalse(bruno.propriedades().contains(propriedadeEm(6)));
        assertEquals(antes - 150, ana.saldo());
    }

    @Test
    void propriedadePorPropriedade() {
        propriedadeEm(6).comprarPor(ana);
        propriedadeEm(8).comprarPor(bruno);
        proporAoBruno(List.of(casa(6)), List.of(casa(8)));
        partida.aceitarProposta("Bruno");
        assertSame(bruno, propriedadeEm(6).dono().orElseThrow());
        assertSame(ana, propriedadeEm(8).dono().orElseThrow());
    }

    @Test
    void cartaDeSaidaLivre() {
        ana.guardarCartaDeSaida(new CartaSaidaLivre("a"));
        ana.guardarCartaDeSaida(new CartaSaidaLivre("b"));
        proporAoBruno(List.of(cartas(1)), List.of(dinheiro(30)));
        partida.aceitarProposta("Bruno");
        assertEquals(1, ana.quantidadeDeCartasDeSaida());
        assertEquals(1, bruno.quantidadeDeCartasDeSaida());
        assertEquals(1530, ana.saldo());
    }

    @Test
    void combinacaoDeItensDosDoisLados() {
        propriedadeEm(6).comprarPor(ana);
        propriedadeEm(8).comprarPor(bruno);
        bruno.guardarCartaDeSaida(new CartaSaidaLivre("x"));
        proporAoBruno(List.of(casa(6), dinheiro(20)), List.of(casa(8), cartas(1)));
        partida.aceitarProposta("Bruno");
        assertSame(bruno, propriedadeEm(6).dono().orElseThrow());
        assertSame(ana, propriedadeEm(8).dono().orElseThrow());
        assertEquals(1, ana.quantidadeDeCartasDeSaida());
        assertEquals(0, bruno.quantidadeDeCartasDeSaida());
        assertEquals(1380, ana.saldo());
        assertEquals(1420, bruno.saldo());
    }

    // --- recusas ao propor ---

    @Test
    void naoPropoeNaFaseDeDecisaoDeCompra() {
        partida.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, partida.fase());
        assertFalse(partida.podeNegociar());
        assertThrows(AcaoNaoPermitidaException.class, () -> proporAoBruno(List.of(dinheiro(1)), List.of(dinheiro(1))));
    }

    @Test
    void naoPropoeDepoisDoFimDaPartida() {
        iniciarComModo(new ModoComLimite(1), 2, 1, 2, 1, 2);
        partida.lancarDados();
        resolverEEncerrar();
        partida.lancarDados();
        resolverEEncerrar();
        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, partida.fase());
        assertThrows(ComandoForaDeFaseException.class,
                () -> proporAoBruno(List.of(dinheiro(1)), List.of(dinheiro(1))));
    }

    @Test
    void naoPropoeComPropostaPendente() {
        proporAoBruno(List.of(dinheiro(10)), List.of(dinheiro(10)));
        assertThrows(AcaoNaoPermitidaException.class, () -> proporAoBruno(List.of(dinheiro(5)), List.of(dinheiro(5))));
        assertEquals(1, eventos.stream().filter(e -> e.startsWith("proposta:")).count());
    }

    @Test
    void destinatarioInvalido() {
        assertThrows(AcaoNaoPermitidaException.class,
                () -> partida.proporTroca(ana, List.of(dinheiro(1)), List.of(dinheiro(1))));
        bruno.declararFalido(1);
        assertTrue(motivoDaRecusa(List.of(dinheiro(1)), List.of(dinheiro(1))).contains("falido"));
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
    }

    @Test
    void precisaDeItensDosDoisLados() {
        assertTrue(motivoDaRecusa(List.of(dinheiro(10)), List.of()).contains("cada lado"));
        assertTrue(motivoDaRecusa(List.of(), List.of(dinheiro(10))).contains("cada lado"));
    }

    @Test
    void saldoInsuficienteDeQuemOfereceEDeQuemPede() {
        assertTrue(motivoDaRecusa(List.of(dinheiro(1501)), List.of(dinheiro(1))).contains("Ana"));
        assertTrue(motivoDaRecusa(List.of(dinheiro(1)), List.of(dinheiro(1501))).contains("Bruno"));
    }

    @Test
    void valorEQuantidadeTemQueSerPositivos() {
        assertThrows(AcaoNaoPermitidaException.class, () -> proporAoBruno(List.of(dinheiro(0)), List.of(dinheiro(5))));
        assertThrows(AcaoNaoPermitidaException.class, () -> proporAoBruno(List.of(dinheiro(5)), List.of(cartas(0))));
    }

    @Test
    void propriedadeDeOutroNaoEntraNaOferta() {
        propriedadeEm(6).comprarPor(bruno);
        assertTrue(motivoDaRecusa(List.of(casa(6)), List.of(dinheiro(10))).contains("nao pertence"));
        // e uma propriedade livre nao pode ser pedida
        assertTrue(motivoDaRecusa(List.of(dinheiro(10)), List.of(casa(8))).contains("nao pertence"));
    }

    @Test
    void cartaInexistente() {
        assertTrue(motivoDaRecusa(List.of(cartas(1)), List.of(dinheiro(10))).contains("Saida livre"));
        assertTrue(motivoDaRecusa(List.of(dinheiro(10)), List.of(cartas(1))).contains("Saida livre"));
    }

    @Test
    void itemRepetidoNoMesmoLado() {
        assertTrue(motivoDaRecusa(List.of(dinheiro(10), dinheiro(20)), List.of(dinheiro(5))).contains("repetido"));
    }

    @Test
    void grupoComMelhoriasNaoEntraNaTroca() {
        for (int i : new int[] {1, 2, 27}) {
            propriedadeEm(i).comprarPor(ana);
        }
        partida.construir(1);
        assertTrue(motivoDaRecusa(List.of(casa(2)), List.of(dinheiro(10))).contains("melhorias"));
    }

    @Test
    void grupoMelhoradoDoDestinatarioTambemNaoPodeSerPedido() {
        for (int i : new int[] {1, 2, 27}) {
            propriedadeEm(i).comprarPor(ana);
        }
        partida.construir(1);
        partida.lancarDados();
        resolverEEncerrar(); // agora e a vez de Bruno
        String motivo = assertThrows(AcaoNaoPermitidaException.class,
                () -> partida.proporTroca(ana, List.of(dinheiro(10)), List.of(casa(2)))).getMessage();
        assertTrue(motivo.contains("melhorias"));
    }

    // --- aceite, recusa, cancelamento ---

    @Test
    void faseAnteriorEhRestauradaNoFimDoTurno() {
        partida.lancarDados();
        partida.recusarCompra();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
        proporAoBruno(List.of(dinheiro(10)), List.of(dinheiro(5)));
        partida.aceitarProposta("Bruno");
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, partida.fase());
        assertSame(ana, partida.jogadorDaVez());
    }

    @Test
    void recusarNaoMudaNada() {
        proporAoBruno(List.of(dinheiro(100)), List.of(dinheiro(1)));
        partida.recusarProposta("Bruno");
        assertEquals(1500, ana.saldo());
        assertEquals(1500, bruno.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        assertTrue(partida.propostaPendente().isEmpty());
        assertTrue(houveEvento("propostaRecusada:Bruno"));
    }

    @Test
    void cancelarNaoMudaNada() {
        proporAoBruno(List.of(dinheiro(100)), List.of(dinheiro(1)));
        partida.cancelarProposta();
        assertEquals(1500, ana.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        assertTrue(houveEvento("propostaCancelada:Cancelada por Ana"));
    }

    @Test
    void soODestinatarioResponde() {
        proporAoBruno(List.of(dinheiro(100)), List.of(dinheiro(1)));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.aceitarProposta("Ana"));
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.recusarProposta("Carla"));
        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, partida.fase());
        assertTrue(partida.propostaPendente().isPresent());
    }

    @Test
    void nadaMaisValeEnquantoHaProposta() {
        proporAoBruno(List.of(dinheiro(100)), List.of(dinheiro(1)));
        assertThrows(ComandoForaDeFaseException.class, partida::lancarDados);
        assertThrows(ComandoForaDeFaseException.class, partida::encerrarTurno);
        assertThrows(AcaoNaoPermitidaException.class, () -> partida.construir(1));
    }

    @Test
    void respostaSemPropostaEForaDeFase() {
        assertThrows(ComandoForaDeFaseException.class, () -> partida.aceitarProposta("Bruno"));
        assertThrows(ComandoForaDeFaseException.class, partida::cancelarProposta);
    }

    @Test
    void revalidacaoNoAceiteCancelaAPropostaComOMotivo() {
        proporAoBruno(List.of(dinheiro(100)), List.of(dinheiro(1)));
        ficarComSaldo(ana, 50); // o estado mudou depois da proposta
        AcaoNaoPermitidaException erro = assertThrows(AcaoNaoPermitidaException.class,
                () -> partida.aceitarProposta("Bruno"));
        assertTrue(erro.getMessage().contains("Ana"));
        assertEquals(50, ana.saldo());
        assertEquals(1500, bruno.saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, partida.fase());
        assertTrue(partida.propostaPendente().isEmpty());
        assertTrue(houveEvento("propostaCancelada:"));
    }

    // --- interacoes ---

    @Test
    void trocaQueCompletaOGrupoDobraOAluguel() {
        propriedadeEm(1).comprarPor(ana);
        propriedadeEm(2).comprarPor(ana);
        propriedadeEm(27).comprarPor(bruno);
        ContextoFalso antes = new ContextoFalso(7);
        propriedadeEm(1).aoParar(bruno, antes);
        assertEquals(4, antes.aluguelPago);

        proporAoBruno(List.of(dinheiro(100)), List.of(casa(27)));
        partida.aceitarProposta("Bruno");

        ContextoFalso depois = new ContextoFalso(7);
        propriedadeEm(1).aoParar(bruno, depois);
        assertEquals(8, depois.aluguelPago);
    }

    @Test
    void patrimonioRefleteATroca() {
        propriedadeEm(6).comprarPor(bruno); // preco 100
        int anaAntes = ana.patrimonio();
        int brunoAntes = bruno.patrimonio();
        proporAoBruno(List.of(dinheiro(50)), List.of(casa(6)));
        partida.aceitarProposta("Bruno");
        assertEquals(anaAntes + 50, ana.patrimonio());
        assertEquals(brunoAntes - 50, bruno.patrimonio());
    }

    @Test
    void negociarComDividaVendendoPropriedadeEDepoisQuitar() {
        iniciarEmTres(List.of(new CartaReceber("neutra", 1)), 1, 3);
        propriedadeEm(4).comprarPor(bruno);
        propriedadeEm(6).comprarPor(ana);
        ficarComSaldo(ana, 10);
        partida.lancarDados(); // Ana cai na casa 4 e deve R$ 16 a Bruno
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertTrue(partida.podeNegociar());

        partida.proporTroca(carla, List.of(casa(6)), List.of(dinheiro(100)));
        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, partida.fase());
        partida.aceitarProposta("Carla");

        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, partida.fase());
        assertTrue(partida.dividaPendente().isPresent()); // a divida segue pendente
        assertEquals(110, ana.saldo());
        partida.quitarDivida();
        assertEquals(94, ana.saldo());
        assertEquals(1366, bruno.saldo()); // 1500 - 150 (casa 4) + 16
    }

    @Test
    void gerenteCancelaAPropostaQuandoUmLadoSaiDaPartida() {
        GerenteDeNegociacao gerente = new GerenteDeNegociacao(new EventosDaPartida() { });
        Jogador a = new Jogador("A", "x", 100);
        Jogador b = new Jogador("B", "y", 100);
        Jogador c = new Jogador("C", "z", 100);
        gerente.propor(a, b, List.of(dinheiro(10)), List.of(dinheiro(10)));
        gerente.cancelarSeEnvolve(c, "irrelevante");
        assertTrue(gerente.pendente().isPresent());
        gerente.cancelarSeEnvolve(b, "Jogador faliu");
        assertTrue(gerente.pendente().isEmpty());
        assertThrows(AcaoNaoPermitidaException.class, gerente::aceitar);
    }
}
