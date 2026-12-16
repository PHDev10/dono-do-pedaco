package br.edu.ifpb.donodopedaco.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.carta.Embaralhador;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.ComandoForaDeFaseException;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoDeFim;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

public class ControladorDaPartidaTest {

    private final List<String> eventos = new ArrayList<>();

    private ControladorDaPartida iniciar(int... dados) {
        return iniciarComModo(new ModoSemLimite(), new SemEmbaralhar(), dados);
    }

    private ControladorDaPartida iniciarComModo(ModoDeFim modo, Embaralhador embaralhador, int... dados) {
        ControladorDaPartida c = new ControladorDaPartida(new DadosDeterministicos(dados), embaralhador);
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
            public void dividaPendente(JogadorVisao devedor, String credor, int valor) {
                eventos.add("divida:" + devedor.nome() + ">" + credor + ":" + valor);
            }

            @Override
            public void dividaQuitada(JogadorVisao devedor, int valor) {
                eventos.add("quitada:" + devedor.nome() + ":" + valor);
            }

            @Override
            public void jogadorFalido(JogadorVisao jogador, String credor) {
                eventos.add("falido:" + jogador.nome() + ">" + credor);
            }

            @Override
            public void fimDePartida(List<JogadorVisao> vencedores) {
                eventos.add("fimResumido:" + vencedores.size());
            }

            @Override
            public void fimDePartida(ResultadoDaPartida resultado) {
                eventos.add("fim:" + resultado.vencedores());
            }

            @Override
            public void mudancaDeVez(JogadorVisao novo) {
                eventos.add("vez:" + novo.nome());
            }
        });
        c.iniciarPartida(List.of(new JogadorInicial("Ana", "Chapeu"), new JogadorInicial("Bruno", "Carro")),
                modo);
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
        assertEquals("lancarDados", erro.comando());
        assertEquals(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA, erro.faseAtual());
        assertFalse(erro.getMessage().contains("_"), erro.getMessage());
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

    /** Carta de teste que cobra do banco: permite criar dividas sem montar um jogo inteiro. */
    private Embaralhador baralhoQueCobra(int valor) {
        return cartas -> {
            cartas.clear();
            cartas.add(new Carta("cobranca de teste") {
                @Override
                public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
                    contexto.pagarAoBanco(jogador, valor, () -> { });
                }
            });
        };
    }

    @Test
    void dividaViraQuitacaoEPodeSerQuitadaDepoisDeVender() {
        ControladorDaPartida c = iniciarComModo(new ModoSemLimite(), baralhoQueCobra(1400),
                2, 3, 3, 6, 3, 4);
        c.lancarDados(); // Ana na casa 5 (R$ 200)
        c.comprarPropriedade();
        c.encerrarTurno();
        c.lancarDados(); // Bruno paga imposto
        c.encerrarTurno();
        assertTrue(c.dividaPendente().isEmpty());

        c.lancarDados(); // Ana na casa 12 (Sorte): carta cobra R$ 1400 com R$ 1300 no bolso
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, c.faseAtual());
        assertEquals(new DividaVisao("Ana", "Banco", 1400), c.dividaPendente().orElseThrow());
        assertEquals(1300, c.jogadores().get(0).saldo());
        assertTrue(eventos.contains("divida:Ana>Banco:1400"));
        assertThrows(AcaoNaoPermitidaException.class, c::quitarDivida);
        assertThrows(ComandoForaDeFaseException.class, c::lancarDados);

        assertTrue(c.podeVenderAoBanco(5));
        c.venderAoBanco(5);
        c.quitarDivida();
        assertEquals(0, c.jogadores().get(0).saldo());
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, c.faseAtual());
        assertTrue(c.dividaPendente().isEmpty());
        assertTrue(eventos.contains("quitada:Ana:1400"));
    }

    @Test
    void falenciaPeloControladorEncerraAPartidaEPublicaOResultado() {
        ControladorDaPartida c = iniciarComModo(new ModoSemLimite(), baralhoQueCobra(2000), 1, 2);
        c.lancarDados(); // Ana na casa 3 (Sorte): cobranca de R$ 2000 sem saldo
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, c.faseAtual());
        assertTrue(c.resultado().isEmpty());
        c.declararFalencia();

        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, c.faseAtual());
        ResultadoDaPartida resultado = c.resultado().orElseThrow();
        assertEquals(List.of("Bruno"), resultado.vencedores());
        assertEquals("Todos os outros jogadores faliram", resultado.motivo());
        assertEquals(1, resultado.rodadasJogadas());
        assertEquals(1, c.rodadaAtual());
        assertEquals(List.of("Bruno", "Ana"), resultado.resumos().stream().map(ResumoDoJogador::nome).toList());
        ResumoDoJogador ana = resultado.resumos().get(1);
        assertTrue(ana.falido());
        assertEquals(1, ana.rodadaDaFalencia());
        assertEquals(0, ana.saldoFinal());
        assertEquals(0, ana.patrimonio());
        assertEquals(1500, c.patrimonioDe("Bruno"));
        assertThrows(IllegalArgumentException.class, () -> c.patrimonioDe("Fulano"));
        assertTrue(eventos.contains("falido:Ana>Banco"));
        assertTrue(eventos.contains("fim:[Bruno]"));
        assertTrue(eventos.contains("fimResumido:1"));
        assertFalse(eventos.stream().anyMatch(e -> e.startsWith("vez:")));
        assertThrows(ComandoForaDeFaseException.class, c::lancarDados);
        assertThrows(ComandoForaDeFaseException.class, () -> c.construir(1));
    }

    @Test
    void comLimiteOResultadoOrdenaPorPatrimonio() {
        ControladorDaPartida c = iniciarComModo(new ModoComLimite(1), new SemEmbaralhar(), 3, 6, 4, 2);
        c.lancarDados(); // Ana: imposto, patrimonio 1300
        c.encerrarTurno();
        c.lancarDados(); // Bruno: casa 6, Cristo Redentor
        c.comprarPropriedade(); // patrimonio continua 1500
        assertTrue(c.resultado().isEmpty());
        c.encerrarTurno();

        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, c.faseAtual());
        ResultadoDaPartida resultado = c.resultado().orElseThrow();
        assertEquals(List.of("Bruno"), resultado.vencedores());
        assertEquals("Limite de 1 rodada atingido", resultado.motivo());
        assertEquals(List.of("Bruno", "Ana"), resultado.resumos().stream().map(ResumoDoJogador::nome).toList());
        ResumoDoJogador bruno = resultado.resumos().get(0);
        assertEquals(1400, bruno.saldoFinal());
        assertEquals(1500, bruno.patrimonio());
        assertEquals(1, bruno.propriedades());
        assertFalse(bruno.falido());
        assertEquals(0, bruno.rodadaDaFalencia());
        assertTrue(eventos.contains("fim:[Bruno]"));
    }
}
