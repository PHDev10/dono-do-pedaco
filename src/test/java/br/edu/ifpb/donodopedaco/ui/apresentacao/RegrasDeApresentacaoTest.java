package br.edu.ifpb.donodopedaco.ui.apresentacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Textos, cores e geometria do tabuleiro. */
public class RegrasDeApresentacaoTest {

    private final TextosDaInterface textos = new TextosDaInterface();
    private final PaletaDoTabuleiro paleta = new PaletaDoTabuleiro();
    private final GradeDoTabuleiro grade = new GradeDoTabuleiro();
    private final GradeDeFichas fichas = new GradeDeFichas();
    private final QuebraDeTexto quebra = new QuebraDeTexto();

    @Test
    void todaFaseETodoTipoTemNomeLegivel() {
        for (FaseDoTurno fase : FaseDoTurno.values()) {
            assertFalse(textos.fase(fase).contains("_"));
        }
        for (TipoDeCasa tipo : TipoDeCasa.values()) {
            assertFalse(textos.tipo(tipo).contains("_"));
        }
        assertEquals("Decisão de compra", textos.fase(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA));
        assertEquals("Estabelecimento", textos.tipo(TipoDeCasa.ESTABELECIMENTO_COMERCIAL));
    }

    @Test
    void cabecalhoETituloMudamNoFimDaPartida() {
        assertEquals("Rodada 2 – vez de Ana – Aguardando lançamento dos dados",
                textos.cabecalho(2, "Ana", FaseDoTurno.AGUARDANDO_DADOS));
        assertEquals("Fim de partida – 1 rodada jogada", textos.cabecalho(1, "Ana", FaseDoTurno.FIM_DE_PARTIDA));
        assertEquals("Dono do Pedaço", textos.tituloDaJanela(FaseDoTurno.AGUARDANDO_QUITACAO));
        assertEquals("Dono do Pedaço – fim de partida", textos.tituloDaJanela(FaseDoTurno.FIM_DE_PARTIDA));
    }

    @Test
    void pluralECredorConcordam() {
        assertEquals("1 propriedade", textos.quantidade(1, "propriedade", "propriedades"));
        assertEquals("0 propriedades", textos.quantidade(0, "propriedade", "propriedades"));
        assertEquals("ao Banco", textos.aoCredor("Banco"));
        assertEquals("a Ana", textos.aoCredor("Ana"));
        assertEquals("para o Banco", textos.paraOCredor("Banco"));
        assertEquals("1 casa", textos.melhoria(1));
        assertEquals("hotel", textos.melhoria(5));
        assertEquals("", textos.melhoria(0));
    }

    @Test
    void dicaDeVendaSoApareceNaQuitacaoSemSelecao() {
        Optional<DividaVisao> divida = Optional.of(new DividaVisao("Ana", "Banco", 100));

        assertEquals("Dívida: Ana deve R$ 100 ao Banco. Para vender, selecione uma propriedade na lista "
                + "ou no tabuleiro.", textos.situacaoDaDivida(divida, FaseDoTurno.AGUARDANDO_QUITACAO, false));
        assertEquals("Dívida: Ana deve R$ 100 ao Banco",
                textos.situacaoDaDivida(divida, FaseDoTurno.AGUARDANDO_QUITACAO, true));
        assertEquals("Sem dívidas pendentes",
                textos.situacaoDaDivida(Optional.empty(), FaseDoTurno.AGUARDANDO_DADOS, false));
    }

    @Test
    void grupoDesconhecidoECinza() {
        Color cinza = new Color(150, 150, 150);
        for (String grupo : List.of("Marrom", "Azul-claro", "Rosa", "Laranja")) {
            assertNotEquals(cinza, paleta.grupo(grupo));
        }
        assertEquals(cinza, paleta.grupo("Roxo"));
    }

    @Test
    void cantosDoTabuleiroSaoAsCasasZeroSeteQuatorzeEVinteEUm() {
        Dimension area = new Dimension(800, 640);

        assertEquals(new Rectangle(0, 0, 100, 80), grade.casa(0, area));
        assertEquals(new Rectangle(700, 0, 100, 80), grade.casa(7, area));
        assertEquals(new Rectangle(700, 560, 100, 80), grade.casa(14, area));
        assertEquals(new Rectangle(0, 560, 100, 80), grade.casa(21, area));
        assertEquals(new Rectangle(0, 80, 100, 80), grade.casa(27, area));
        assertEquals(new Rectangle(100, 80, 600, 480), grade.centro(area));
        assertThrows(IllegalArgumentException.class, () -> grade.casa(28, area));
    }

    @Test
    void seisFichasCabemSemSobreposicaoMesmoNumaCasaEstreita() {
        for (Dimension casa : List.of(new Dimension(123, 76), new Dimension(60, 60))) {
            Rectangle area = fichas.area(casa);
            List<Rectangle> posicoes = fichas.posicionar(6, area);

            assertEquals(6, posicoes.size());
            for (Rectangle ficha : posicoes) {
                assertTrue(area.contains(ficha), casa + " " + ficha);
                assertEquals(1, posicoes.stream().filter(ficha::intersects).count());
            }
        }
    }

    @Test
    void nomeQuebraEmDuasLinhasEGanhaReticencias() {
        assertEquals(List.of("Alto do", "Mateus"), quebra.quebrar("Alto do Mateus", 8, 2, String::length));
        assertEquals(List.of("Mercado", "Central…"),
                quebra.quebrar("Mercado Central de Campina", 8, 2, String::length));
        assertEquals(List.of("Intermar…"), quebra.quebrar("Intermarellos", 9, 2, String::length));
    }
}
