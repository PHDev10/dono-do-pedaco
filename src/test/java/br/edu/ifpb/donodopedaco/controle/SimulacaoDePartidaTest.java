package br.edu.ifpb.donodopedaco.controle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import br.edu.ifpb.donodopedaco.dominio.carta.EmbaralhadorAleatorio;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosAleatorios;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoDeFim;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;

/** Integracao: partidas inteiras com bots, sementes fixas, verificando invariantes a cada passo. */
public class SimulacaoDePartidaTest {

    private static final int PARTIDAS_POR_MODO = 200;
    private static final int LIMITE_DE_PASSOS = 100_000;
    private static final int RODADAS_DO_MODO_COM_LIMITE = 15;

    @Test
    void duzentasPartidasSemLimiteTerminamComUmSolvente() {
        for (int i = 0; i < PARTIDAS_POR_MODO; i++) {
            jogar(i, new ModoSemLimite(), 2 + i % 5);
        }
    }

    @Test
    void duzentasPartidasComLimiteDeQuinzeRodadas() {
        for (int i = 0; i < PARTIDAS_POR_MODO; i++) {
            jogar(1000 + i, new ModoComLimite(RODADAS_DO_MODO_COM_LIMITE), 2 + i % 5);
        }
    }

    private void jogar(int semente, ModoDeFim modo, int quantidade) {
        String id = "[semente " + semente + ", " + quantidade + " jogadores, " + modo.getClass().getSimpleName() + "]";
        ControladorDaPartida c = new ControladorDaPartida(new DadosAleatorios(new Random(semente)),
                new EmbaralhadorAleatorio(new Random(semente + 1L)));
        List<JogadorInicial> participantes = new ArrayList<>();
        for (int n = 1; n <= quantidade; n++) {
            participantes.add(new JogadorInicial("J" + n, "P" + n));
        }
        c.iniciarPartida(participantes, modo);
        JogadorAutomatico bot = new JogadorAutomatico(c, new Random(semente * 31L + 7));

        int passos = 0;
        boolean seguindo = true;
        while (seguindo) {
            if (++passos > LIMITE_DE_PASSOS) {
                fail(id + " nao terminou em " + LIMITE_DE_PASSOS + " passos; rodada " + c.rodadaAtual() + ", fase "
                        + c.faseAtual() + ", jogadores " + c.jogadores());
            }
            try {
                seguindo = bot.passo();
            } catch (RuntimeException inesperada) {
                throw new AssertionError(id + " excecao inesperada no passo " + passos + ": " + inesperada, inesperada);
            }
            verificarInvariantes(c, id);
        }
        verificarFim(c, modo, id);
    }

    private void verificarInvariantes(ControladorDaPartida c, String id) {
        List<JogadorVisao> jogadores = c.jogadores();
        List<CasaVisao> casas = c.casas();
        Set<String> nomes = jogadores.stream().map(JogadorVisao::nome).collect(Collectors.toSet());
        FaseDoTurno fase = c.faseAtual();

        // 2. saldo nunca negativo (dividas so existem como pendencia, nunca como saldo)
        for (JogadorVisao j : jogadores) {
            assertTrue(j.saldo() >= 0, id + " saldo negativo de " + j.nome() + ": " + j.saldo());
            if (j.falido()) {
                assertEquals(0, j.saldo(), id + " falido com saldo");
            }
        }
        // 3. dono existe, nao e falido, e o patrimonio calculado pela lista do dono bate com as casas
        Map<String, Integer> valorPorDono = new HashMap<>();
        for (CasaVisao casa : casas) {
            if (casa.dono() != null) {
                assertTrue(nomes.contains(casa.dono()), id + " dono desconhecido em " + casa.nome());
                valorPorDono.merge(casa.dono(), casa.preco() + casa.nivelDeMelhoria() * casa.custoDeMelhoria(),
                        Integer::sum);
            }
        }
        for (JogadorVisao j : jogadores) {
            int esperado = j.saldo() + valorPorDono.getOrDefault(j.nome(), 0);
            assertEquals(esperado, c.patrimonioDe(j.nome()), id + " lista de propriedades de " + j.nome()
                    + " nao bate com os donos das casas");
            if (j.falido()) {
                assertFalse(valorPorDono.containsKey(j.nome()), id + " falido ainda tem propriedades");
            }
        }
        // 4. niveis entre 0 e 5, so terrenos, e uniformes por grupo
        Map<String, List<CasaVisao>> grupos = new HashMap<>();
        for (CasaVisao casa : casas) {
            assertTrue(casa.nivelDeMelhoria() >= 0 && casa.nivelDeMelhoria() <= 5, id + " nivel invalido");
            if (casa.tipo() != TipoDeCasa.TERRENO) {
                assertEquals(0, casa.nivelDeMelhoria(), id + " melhoria fora de terreno");
            } else {
                grupos.computeIfAbsent(casa.grupo(), g -> new ArrayList<>()).add(casa);
            }
        }
        for (List<CasaVisao> grupo : grupos.values()) {
            int maior = grupo.stream().mapToInt(CasaVisao::nivelDeMelhoria).max().orElse(0);
            int menor = grupo.stream().mapToInt(CasaVisao::nivelDeMelhoria).min().orElse(0);
            assertTrue(maior - menor <= 1, id + " melhorias nao uniformes no grupo " + grupo.get(0).grupo());
            if (maior > 0) {
                long donos = grupo.stream().map(CasaVisao::dono).distinct().count();
                assertEquals(1, donos, id + " grupo com melhorias dividido entre donos");
            }
        }
        // 5. fase coerente com a proposta e com a divida
        assertEquals(fase == FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, c.propostaPendente().isPresent(),
                id + " proposta pendente incoerente com a fase " + fase);
        assertEquals(fase == FaseDoTurno.AGUARDANDO_QUITACAO, c.dividaPendente().isPresent()
                && fase == FaseDoTurno.AGUARDANDO_QUITACAO, id + " divida incoerente com a fase " + fase);
        assertEquals(fase == FaseDoTurno.FIM_DE_PARTIDA, c.resultado().isPresent(), id + " resultado incoerente");
    }

    private void verificarFim(ControladorDaPartida c, ModoDeFim modo, String id) {
        List<JogadorVisao> jogadores = c.jogadores();
        List<JogadorVisao> solventes = jogadores.stream().filter(j -> !j.falido()).toList();
        ResultadoDaPartida resultado = c.resultado().orElseThrow();
        Set<String> nomes = jogadores.stream().map(JogadorVisao::nome).collect(Collectors.toSet());

        assertFalse(resultado.vencedores().isEmpty(), id + " sem vencedor");
        assertTrue(nomes.containsAll(resultado.vencedores()), id + " vencedor desconhecido");
        assertEquals(jogadores.size(), resultado.resumos().size(), id + " resumos incompletos");
        List<ResumoDoJogador> resumos = resultado.resumos();
        for (int i = 1; i < resumos.size(); i++) {
            ResumoDoJogador a = resumos.get(i - 1);
            ResumoDoJogador b = resumos.get(i);
            boolean ordenados = a.falido() == b.falido() ? a.patrimonio() >= b.patrimonio() : !a.falido();
            assertTrue(ordenados, id + " resumos fora de ordem");
        }
        if (modo instanceof ModoSemLimite) {
            assertEquals(1, solventes.size(), id + " sem limite deve terminar com 1 solvente");
            assertEquals(List.of(solventes.get(0).nome()), resultado.vencedores());
        } else {
            boolean porSobrevivente = solventes.size() == 1;
            assertTrue(porSobrevivente || resultado.rodadasJogadas() == RODADAS_DO_MODO_COM_LIMITE,
                    id + " terminou sem sobrevivente e sem completar as rodadas: " + resultado.rodadasJogadas());
            if (!porSobrevivente) {
                int maior = resumos.stream().filter(r -> !r.falido()).mapToInt(ResumoDoJogador::patrimonio).max()
                        .orElseThrow();
                for (String vencedor : resultado.vencedores()) {
                    assertEquals(maior, c.patrimonioDe(vencedor), id + " vencedor sem o maior patrimonio");
                }
            }
        }
        // 7. depois do fim, nenhum comando de jogo funciona
        assertThrows(RuntimeException.class, c::lancarDados, id);
        assertThrows(RuntimeException.class, c::comprarPropriedade, id);
        assertThrows(RuntimeException.class, c::recusarCompra, id);
        assertThrows(RuntimeException.class, c::encerrarTurno, id);
        assertThrows(RuntimeException.class, c::quitarDivida, id);
        assertThrows(RuntimeException.class, c::declararFalencia, id);
        assertThrows(RuntimeException.class, c::pagarFianca, id);
        assertThrows(RuntimeException.class, c::usarCartaDeSaida, id);
        assertThrows(RuntimeException.class, () -> c.construir(1), id);
        assertThrows(RuntimeException.class, () -> c.venderMelhoria(1), id);
        assertThrows(RuntimeException.class, () -> c.venderAoBanco(1), id);
        assertThrows(RuntimeException.class, () -> c.cancelarProposta(), id);
        assertThrows(RuntimeException.class, () -> c.aceitarProposta(jogadores.get(0).nome()), id);
        assertThrows(RuntimeException.class, () -> c.proporTroca(jogadores.get(1).nome(),
                List.of(new OfertaDinheiro(1)), List.of(new OfertaDinheiro(1))), id);
    }
}
