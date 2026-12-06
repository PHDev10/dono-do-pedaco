package br.edu.ifpb.donodopedaco.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaCartaDeSaida;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.ComandoForaDeFaseException;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class NegociacaoControladorTest {

    private final List<String> eventos = new ArrayList<>();
    private ControladorDaPartida c;

    /** Ana cai na casa 6 (R$ 100), compra e encerra; Bruno cai na visita da Prisao (casa 7). Limite de 1 rodada. */
    @BeforeEach
    void preparar() {
        c = new ControladorDaPartida(new DadosDeterministicos(2, 4, 3, 4), new SemEmbaralhar());
        c.adicionarOuvinte(new OuvinteDaPartida() {
            @Override
            public void propostaFeita(PropostaVisao proposta) {
                eventos.add("feita:" + proposta.proponente() + ">" + proposta.destinatario());
            }

            @Override
            public void propostaAceita(PropostaVisao proposta) {
                eventos.add("aceita");
            }

            @Override
            public void propostaRecusada(PropostaVisao proposta) {
                eventos.add("recusada");
            }

            @Override
            public void propostaCancelada(PropostaVisao proposta, String motivo) {
                eventos.add("cancelada:" + motivo);
            }
        });
        c.iniciarPartida(List.of(new JogadorInicial("Ana", "Chapeu"), new JogadorInicial("Bruno", "Carro")),
                new ModoComLimite(1));
        c.lancarDados();
        c.comprarPropriedade();
        c.encerrarTurno(); // vez de Bruno
    }

    @Test
    void fluxoCompletoComConsultasVisoesEEventos() {
        assertTrue(c.podeNegociar());
        assertTrue(c.propostaPendente().isEmpty());

        c.proporTroca("Ana", List.of(new OfertaDinheiro(150)), List.of(new OfertaPropriedade(6)));

        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, c.faseAtual());
        assertFalse(c.podeNegociar());
        PropostaVisao visao = c.propostaPendente().orElseThrow();
        assertEquals("Bruno", visao.proponente());
        assertEquals("Ana", visao.destinatario());
        assertEquals(List.of("R$ 150"), visao.oferece());
        assertEquals(1, visao.pede().size());
        assertTrue(visao.pede().get(0).endsWith("(casa 6)"));

        c.aceitarProposta("Ana");

        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
        assertEquals("Bruno", c.casas().get(6).dono());
        assertEquals(1500 - 100 + 150, c.jogadores().get(0).saldo());
        assertEquals(1500 - 150, c.jogadores().get(1).saldo());
        assertEquals(List.of("feita:Bruno>Ana", "aceita"), eventos);
    }

    @Test
    void recusaECancelamentoPeloControlador() {
        c.proporTroca("Ana", List.of(new OfertaDinheiro(10)), List.of(new OfertaDinheiro(10)));
        c.recusarProposta("Ana");
        c.proporTroca("Ana", List.of(new OfertaDinheiro(10)), List.of(new OfertaDinheiro(10)));
        c.cancelarProposta();
        assertEquals(List.of("feita:Bruno>Ana", "recusada", "feita:Bruno>Ana", "cancelada:Cancelada por Bruno"),
                eventos);
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
    }

    @Test
    void entradasInvalidasViramAcaoNaoPermitida() {
        assertThrows(AcaoNaoPermitidaException.class,
                () -> c.proporTroca("Zeca", List.of(new OfertaDinheiro(10)), List.of(new OfertaDinheiro(10))));
        assertThrows(AcaoNaoPermitidaException.class,
                () -> c.proporTroca("Ana", List.of(new OfertaDinheiro(10)), List.of(new OfertaPropriedade(0))));
        assertThrows(AcaoNaoPermitidaException.class,
                () -> c.proporTroca("Ana", List.of(new OfertaCartaDeSaida(1)), List.of(new OfertaDinheiro(10))));
        assertThrows(ComandoForaDeFaseException.class, () -> c.aceitarProposta("Ana"));
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
    }

    @Test
    void soODestinatarioAceita() {
        c.proporTroca("Ana", List.of(new OfertaDinheiro(10)), List.of(new OfertaDinheiro(10)));
        assertThrows(AcaoNaoPermitidaException.class, () -> c.aceitarProposta("Bruno"));
        assertTrue(c.propostaPendente().isPresent());
    }

    @Test
    void resultadoFinalEPatrimonioRefletemATroca() {
        c.proporTroca("Ana", List.of(new OfertaDinheiro(150)), List.of(new OfertaPropriedade(6)));
        c.aceitarProposta("Ana");
        assertEquals(1550, c.patrimonioDe("Ana"));
        assertEquals(1450, c.patrimonioDe("Bruno"));

        c.lancarDados();
        c.encerrarTurno();

        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, c.faseAtual());
        ResultadoDaPartida resultado = c.resultado().orElseThrow();
        assertEquals(List.of("Ana"), resultado.vencedores());
        assertEquals(1550, resultado.resumos().get(0).patrimonio());
        assertEquals(1450, resultado.resumos().get(1).patrimonio());
        assertTrue(c.propostaPendente().isEmpty());
    }
}
