package br.edu.ifpb.donodopedaco.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.ComandoForaDeFaseException;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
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
            public void jogadorPreso(JogadorVisao jogador, String motivo) {
                eventos.add("preso:" + jogador.nome());
            }

            @Override
            public void jogadaExtra(JogadorVisao jogador) {
                eventos.add("extra:" + jogador.nome());
            }

            @Override
            public void mudancaDeVez(JogadorVisao novo) {
                eventos.add("vez:" + novo.nome());
            }
        });
        c.iniciarPartida(List.of(new JogadorInicial("Ana", "Chapeu"), new JogadorInicial("Bruno", "Carro")),
                new ModoSemLimite());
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
        ControladorDaPartida c = iniciar(1, 3); // casa 4: Companhia de Agua do Brejo, R$ 150
        c.lancarDados();
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, c.faseAtual());
        assertEquals(List.of("oferta:Companhia de Água do Brejo"), eventos);
        c.comprarPropriedade();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
        assertEquals(1350, c.jogadores().get(0).saldo());
        assertEquals("Ana", c.casas().get(4).dono());
    }

    @Test
    void recusarCompraNaoAlteraSaldoNemDono() {
        ControladorDaPartida c = iniciar(1, 3);
        c.lancarDados();
        c.recusarCompra();
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
        assertEquals(1500, c.jogadores().get(0).saldo());
        assertEquals(null, c.casas().get(4).dono());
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
        ControladorDaPartida c = iniciar(1, 3);
        c.lancarDados();
        c.recusarCompra();
        c.encerrarTurno();
        assertEquals("Bruno", c.jogadorDaVez().nome());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
        assertEquals("vez:Bruno", eventos.get(eventos.size() - 1));
    }

    @Test
    void aluguelEPagoAoDonoEAvisaOuvinte() {
        ControladorDaPartida c = iniciar(1, 3, 1, 3); // ambos caem na casa 4 (empresa: 4 x 4 = 16)
        c.lancarDados();
        c.comprarPropriedade();
        c.encerrarTurno();
        c.lancarDados();
        assertEquals(1484, c.jogadores().get(1).saldo());
        assertEquals(1366, c.jogadores().get(0).saldo());
        assertTrue(eventos.contains("aluguel:Bruno>Ana:16"));
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
    }

    @Test
    void voltaCompletaPaga200EAvisaOuvinte() {
        // Ana: 11 + 11 + 11 = 33 -> volta na terceira jogada (casa 5). Bruno joga no meio.
        ControladorDaPartida c = iniciar(6, 5, 1, 3, 6, 5, 1, 3, 6, 5);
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
        ControladorDaPartida c = iniciar(1, 3);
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
                () -> c.iniciarPartida(List.of(new JogadorInicial("So", "x")), new ModoSemLimite()));
        assertThrows(IllegalArgumentException.class, () -> c.iniciarPartida(
                List.of(new JogadorInicial("Ana", "x"), new JogadorInicial("ana", "y")), new ModoSemLimite()));
        List<JogadorInicial> sete = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            sete.add(new JogadorInicial("J" + i, "p"));
        }
        assertThrows(IllegalArgumentException.class, () -> c.iniciarPartida(sete, new ModoSemLimite()));
    }

    private ControladorDaPartida controladorComTresDuplas() {
        ControladorDaPartida c = iniciar(1, 1, 2, 2, 3, 3);
        for (int i = 0; i < 2; i++) {
            c.lancarDados();
            c.recusarCompra();
            c.encerrarTurno(); // dupla: Ana joga de novo
        }
        c.lancarDados(); // terceira dupla: Ana vai presa
        return c;
    }

    @Test
    void duplaDevolveAMesmaVezEAvisaOuvinte() {
        ControladorDaPartida c = iniciar(1, 1);
        c.lancarDados();
        c.recusarCompra();
        c.encerrarTurno();
        assertEquals("Ana", c.jogadorDaVez().nome());
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, c.faseAtual());
        assertTrue(eventos.contains("extra:Ana"));
    }

    @Test
    void visaoMostraJogadorPresoEPagarFiancaLiberta() {
        ControladorDaPartida c = controladorComTresDuplas();
        JogadorVisao ana = c.jogadores().get(0);
        assertTrue(ana.preso());
        assertEquals(7, ana.posicao());
        assertEquals(0, ana.cartasDeSaida());
        assertTrue(eventos.contains("preso:Ana"));
        c.encerrarTurno();
        assertEquals("Bruno", c.jogadorDaVez().nome());
    }

    @Test
    void pagarFiancaEUsarCartaExigemJogadorPresoEFaseDeDados() {
        ControladorDaPartida livre = iniciar(1, 2);
        assertThrows(IllegalStateException.class, livre::pagarFianca);
        assertThrows(IllegalStateException.class, livre::usarCartaDeSaida);

        ControladorDaPartida c = controladorComTresDuplas(); // fase AGUARDANDO_FIM_DO_TURNO
        assertThrows(ComandoForaDeFaseException.class, c::pagarFianca);
        assertThrows(ComandoForaDeFaseException.class, c::usarCartaDeSaida);
    }

    @Test
    void venderAoBancoPeloControladorAtualizaVisaoEAvisaOuvinte() {
        ControladorDaPartida c = iniciar(1, 3); // Ana cai na casa 4 (R$ 150)
        c.adicionarOuvinte(new OuvinteDaPartida() {
            @Override
            public void propriedadeVendidaAoBanco(JogadorVisao jogador, CasaVisao casa, int valor) {
                eventos.add("banco:" + jogador.nome() + ":" + casa.nome() + ":" + valor);
            }
        });
        c.lancarDados();
        assertEquals(false, c.podeVenderAoBanco(4)); // durante a decisao de compra nada vale
        assertThrows(AcaoNaoPermitidaException.class, () -> c.venderAoBanco(4));
        c.comprarPropriedade();
        assertTrue(c.podeVenderAoBanco(4));
        assertEquals(75, c.valorDeVendaAoBanco(4));
        assertEquals(false, c.podeConstruir(4));
        assertThrows(AcaoNaoPermitidaException.class, () -> c.construir(4));
        c.venderAoBanco(4);
        assertEquals(1425, c.jogadores().get(0).saldo());
        assertEquals(null, c.casas().get(4).dono());
        assertTrue(eventos.contains("banco:Ana:Companhia de Água do Brejo:75"));
    }

    @Test
    void casaVisaoTrazNivelECustoDeMelhoria() {
        ControladorDaPartida c = iniciar();
        assertEquals(50, c.casas().get(1).custoDeMelhoria());
        assertEquals(100, c.casas().get(13).custoDeMelhoria());
        assertEquals(0, c.casas().get(1).nivelDeMelhoria());
        assertEquals(0, c.casas().get(4).custoDeMelhoria());
        CasaVisao antiga = new CasaVisao(1, "x", TipoDeCasa.TERRENO, 60, null, "Marrom");
        assertEquals(0, antiga.nivelDeMelhoria());
    }
}
