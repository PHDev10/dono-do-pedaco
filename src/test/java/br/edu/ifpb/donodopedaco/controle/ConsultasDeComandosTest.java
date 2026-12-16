package br.edu.ifpb.donodopedaco.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.dominio.carta.CartaSaidaLivre;
import br.edu.ifpb.donodopedaco.dominio.carta.Embaralhador;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import java.util.Comparator;
import java.util.List;
import org.junit.jupiter.api.Test;

/** podePagarFianca, podeUsarCartaDeSaida e podeQuitarDivida, só com a API pública do controlador. */
public class ConsultasDeComandosTest {

    private ControladorDaPartida controlador;

    @Test
    void antesDeIniciarAsConsultasFalhamComoAsDemais() {
        ControladorDaPartida novo = new ControladorDaPartida();

        assertThrows(IllegalStateException.class, novo::podePagarFianca);
        assertThrows(IllegalStateException.class, novo::podeUsarCartaDeSaida);
        assertThrows(IllegalStateException.class, novo::podeQuitarDivida);
    }

    @Test
    void fiancaDependeDeEstarPresoAntesDeLancarEDeTerSaldo() {
        iniciar(new SemEmbaralhar(), 1, 1, 2, 2, 3, 3, 1, 2);
        assertFalse(controlador.podePagarFianca(), "livre");

        anaTiraTresDuplas();
        assertFalse(controlador.podePagarFianca(), "fase de encerrar o turno");
        controlador.encerrarTurno();
        brunoJoga();

        assertTrue(controlador.podePagarFianca());
        assertFalse(controlador.podeUsarCartaDeSaida(), "preso, mas sem carta");
        assertFalse(controlador.podeQuitarDivida(), "sem divida");

        anaTroca(controlador.jogadorDaVez().saldo() - 49, 1);
        assertEquals(50, controlador.jogadorDaVez().saldo());
        assertTrue(controlador.podePagarFianca(), "saldo exato da fianca");
        anaTroca(2, 1);
        assertEquals(49, controlador.jogadorDaVez().saldo());
        assertFalse(controlador.podePagarFianca());
        assertThrows(IllegalStateException.class, controlador::pagarFianca);
    }

    @Test
    void cartaDeSaidaSoComACartaEPreso() {
        Embaralhador saidaNaFrente = cartas -> cartas.sort(
                Comparator.comparing(carta -> !(carta instanceof CartaSaidaLivre)));
        iniciar(saidaNaFrente, 1, 2, 1, 2, 1, 1, 2, 2, 3, 3, 1, 2);

        controlador.lancarDados(); // Ana saca a Saida livre na casa 3
        assertFalse(controlador.podeUsarCartaDeSaida(), "tem a carta, mas esta livre");
        controlador.encerrarTurno();
        brunoJoga();
        anaTiraTresDuplas();
        controlador.encerrarTurno();
        brunoJoga();

        assertTrue(controlador.podeUsarCartaDeSaida());
        controlador.usarCartaDeSaida();
        assertFalse(controlador.podeUsarCartaDeSaida());
        assertFalse(controlador.podePagarFianca());
    }

    @Test
    void quitarSoComSaldoNaFaseDeQuitacaoENadaDepoisDoFim() {
        iniciar(new SemEmbaralhar(), 1, 3, 1, 3);
        controlador.lancarDados(); // Ana cai na empresa da casa 4
        controlador.comprarPropriedade();
        anaTroca(1, 1495); // Bruno fica com R$ 6
        controlador.encerrarTurno();
        assertFalse(controlador.podeQuitarDivida(), "sem divida");

        controlador.lancarDados(); // Bruno deve R$ 16
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, controlador.faseAtual());
        assertFalse(controlador.podeQuitarDivida(), "saldo menor que a divida");

        controlador.proporTroca("Ana", List.of(new OfertaDinheiro(1)), List.of(new OfertaDinheiro(11)));
        controlador.aceitarProposta("Ana"); // Bruno fica com R$ 16
        assertTrue(controlador.podeQuitarDivida(), "saldo igual a divida");

        controlador.proporTroca("Ana", List.of(new OfertaDinheiro(2)), List.of(new OfertaDinheiro(1)));
        assertFalse(controlador.podeQuitarDivida(), "com proposta pendente a fase e outra");
        controlador.aceitarProposta("Ana"); // Bruno fica com R$ 15
        controlador.declararFalencia();

        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, controlador.faseAtual());
        assertFalse(controlador.podeQuitarDivida());
        assertFalse(controlador.podePagarFianca());
        assertFalse(controlador.podeUsarCartaDeSaida());
    }

    private void iniciar(Embaralhador embaralhador, int... dados) {
        controlador = new ControladorDaPartida(new DadosDeterministicos(dados), embaralhador);
        controlador.iniciarPartida(
                List.of(new JogadorInicial("Ana", "Chapeu"), new JogadorInicial("Bruno", "Carro")),
                new ModoSemLimite());
    }

    private void anaTiraTresDuplas() {
        for (int i = 0; i < 2; i++) {
            controlador.lancarDados();
            recusarSeOfertado();
            controlador.encerrarTurno();
        }
        controlador.lancarDados();
        assertTrue(controlador.jogadorDaVez().preso());
    }

    private void brunoJoga() {
        controlador.lancarDados();
        recusarSeOfertado();
        controlador.encerrarTurno();
    }

    private void recusarSeOfertado() {
        if (controlador.faseAtual() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
            controlador.recusarCompra();
        }
    }

    /** O jogador da vez (Ana) da um valor a Bruno e recebe outro. */
    private void anaTroca(int oferece, int pede) {
        controlador.proporTroca("Bruno", List.of(new OfertaDinheiro(oferece)), List.of(new OfertaDinheiro(pede)));
        controlador.aceitarProposta("Bruno");
    }
}
