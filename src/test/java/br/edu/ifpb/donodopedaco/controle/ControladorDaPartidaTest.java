package br.edu.ifpb.donodopedaco.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.ComandoForaDeFaseException;
import br.edu.ifpb.donodopedaco.dominio.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.ModoDeFim;
import br.edu.ifpb.donodopedaco.dominio.TipoDeCasa;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ControladorDaPartidaTest {

    private final List<String> eventos = new ArrayList<>();

    private ControladorDaPartida iniciar(int... dados) {
        ControladorDaPartida c = new ControladorDaPartida(new DadosDeterministicos(dados));
        c.adicionarOuvinte(new OuvinteDaPartida() {
            @Override
            public void voltaCompleta(JogadorVisao jogador, int bonus) {
                eventos.add("volta:" + jogador.nome() + ":" + bonus);
            }

            @Override
            public void ofertaDeCompra(JogadorVisao jogador, CasaVisao casa) {
                eventos.add("oferta:" + casa.nome());
            }

            @Override
            public void aluguelPago(JogadorVisao pagador, JogadorVisao dono, CasaVisao casa, int valor) {
                eventos.add("aluguel:" + pagador.nome() + ">" + dono.nome() + ":" + valor);
            }

            @Override
            public void impostoPago(JogadorVisao jogador, int valor) {
                eventos.add("imposto:" + valor);
            }

            @Override
            public void mudancaDeVez(JogadorVisao novo) {
                eventos.add("vez:" + novo.nome());
            }
        });
        c.iniciarPartida(List.of(new JogadorInicial("Ana", "Chapeu"), new JogadorInicial("Bruno", "Carro")),
                ModoDeFim.semLimite());
        return c;
    }

    @Test
    void partidaComecaComSaldo1500NaFaseDeDados() {
        ControladorDaPartida c = iniciar();
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
        assertEquals("Ana", c.jogadorDaVez().nome());
        assertTrue(c.jogadores().stream().allMatch(j -> j.saldo() == 1500 && j.posicao() == 0));
        assertEquals(28, c.casas().size());
        assertEquals(TipoDeCasa.PRISAO, c.casas().get(7).tipo());
    }

    @Test
    void cairEmPropriedadeLivreOfereceCompraEComprarAvancaFase() {
        ControladorDaPartida c = iniciar(1, 1); // casa 2: Mandacaru, R$ 60
        c.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, c.faseAtual());
        assertEquals(List.of("oferta:Mandacaru"), eventos);
        c.comprarPropriedade();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
        assertEquals(1440, c.jogadores().get(0).saldo());
        assertEquals("Ana", c.casas().get(2).dono());
    }

    @Test
    void recusarCompraNaoAlteraSaldoNemDono() {
        ControladorDaPartida c = iniciar(1, 1);
        c.lancarDados();
        c.recusarCompra();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
        assertEquals(1500, c.jogadores().get(0).saldo());
        assertEquals(null, c.casas().get(2).dono());
    }

    @Test
    void impostoDebitaSaldoEAvisaOuvinte() {
        ControladorDaPartida c = iniciar(6, 3); // Ana: casa 9, Imposto de Renda (R$ 200)
        c.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
        assertEquals(1300, c.jogadores().get(0).saldo());
        assertEquals(List.of("imposto:200"), eventos);
    }

    @Test
    void encerrarTurnoPassaAVezEVoltaParaAguardandoDados() {
        ControladorDaPartida c = iniciar(1, 1);
        c.lancarDados();
        c.recusarCompra();
        c.encerrarTurno();
        assertEquals("Bruno", c.jogadorDaVez().nome());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
        assertEquals("vez:Bruno", eventos.get(eventos.size() - 1));
    }

    @Test
    void aluguelEPagoAoDonoEAvisaOuvinte() {
        ControladorDaPartida c = iniciar(1, 1, 1, 1); // ambos caem na casa 2 (aluguel 4)
        c.lancarDados();
        c.comprarPropriedade();
        c.encerrarTurno();
        c.lancarDados();
        assertEquals(1496, c.jogadores().get(1).saldo());
        assertEquals(1444, c.jogadores().get(0).saldo());
        assertTrue(eventos.contains("aluguel:Bruno>Ana:4"));
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
    }

    @Test
    void voltaCompletaPaga200EAvisaOuvinte() {
        // Ana: 12 + 12 + 6 = 30 -> volta na terceira jogada (casa 2). Bruno joga no meio.
        ControladorDaPartida c = iniciar(6, 6, 1, 2, 6, 6, 1, 2, 6, 6);
        for (int rodada = 0; rodada < 3; rodada++) {
            c.lancarDados();
            if (c.faseAtual() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
                c.recusarCompra();
            }
            c.encerrarTurno();
            if (rodada < 2) {
                c.lancarDados();
                if (c.faseAtual() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
                    c.recusarCompra();
                }
                c.encerrarTurno();
            }
        }
        assertTrue(eventos.contains("volta:Ana:200"));
    }

    @Test
    void comandosForaDeFaseLancamExcecaoClara() {
        ControladorDaPartida c = iniciar(1, 1);
        assertThrows(ComandoForaDeFaseException.class, c::comprarPropriedade);
        assertThrows(ComandoForaDeFaseException.class, c::recusarCompra);
        assertThrows(ComandoForaDeFaseException.class, c::encerrarTurno);
        c.lancarDados();
        ComandoForaDeFaseException erro = assertThrows(ComandoForaDeFaseException.class, c::lancarDados);
        assertTrue(erro.getMessage().contains("lancarDados"));
        assertTrue(erro.getMessage().contains("AGUARDANDO_DECISAO_DE_COMPRA"));
        assertThrows(ComandoForaDeFaseException.class, c::encerrarTurno);
    }

    @Test
    void consultasAntesDeIniciarFalham() {
        ControladorDaPartida c = new ControladorDaPartida();
        assertThrows(IllegalStateException.class, c::faseAtual);
        assertThrows(IllegalStateException.class, c::lancarDados);
    }

    @Test
    void iniciarValidaQuantidadeENomes() {
        ControladorDaPartida c = new ControladorDaPartida();
        assertThrows(IllegalArgumentException.class,
                () -> c.iniciarPartida(List.of(new JogadorInicial("So", "x")), ModoDeFim.semLimite()));
        assertThrows(IllegalArgumentException.class, () -> c.iniciarPartida(
                List.of(new JogadorInicial("Ana", "x"), new JogadorInicial("ana", "y")), ModoDeFim.semLimite()));
        List<JogadorInicial> sete = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            sete.add(new JogadorInicial("J" + i, "p"));
        }
        assertThrows(IllegalArgumentException.class, () -> c.iniciarPartida(sete, ModoDeFim.semLimite()));
    }
}
