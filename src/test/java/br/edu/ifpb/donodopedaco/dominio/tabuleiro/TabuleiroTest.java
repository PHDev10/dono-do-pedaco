package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.Map;
import org.junit.jupiter.api.Test;

public class TabuleiroTest {

    private final Tabuleiro tabuleiro = new Tabuleiro();

    @Test
    void temVinteEOitoCasasComIndicesSequenciais() {
        assertEquals(28, tabuleiro.tamanho());
        for (int i = 0; i < 28; i++) {
            assertEquals(i, tabuleiro.casaEm(i).indice());
        }
    }

    @Test
    void cantosESpeciaisNosIndicesCertos() {
        assertEquals(TipoDeCasa.INICIO, tabuleiro.casaEm(0).tipo());
        assertEquals(TipoDeCasa.PRISAO, tabuleiro.casaEm(7).tipo());
        assertEquals(TipoDeCasa.DESCANSO, tabuleiro.casaEm(14).tipo());
        assertEquals(TipoDeCasa.VA_PARA_PRISAO, tabuleiro.casaEm(21).tipo());
        for (int i : new int[] {3, 12, 19}) {
            assertEquals(TipoDeCasa.SORTE_OU_REVES, tabuleiro.casaEm(i).tipo());
        }
        for (int i : new int[] {9, 25}) {
            assertEquals(TipoDeCasa.IMPOSTO, tabuleiro.casaEm(i).tipo());
        }
    }

    @Test
    void temDezenoveCasasCompraveisPorTipo() {
        Map<TipoDeCasa, Long> porTipo = tabuleiro.casas().stream()
                .collect(java.util.stream.Collectors.groupingBy(Casa::tipo, java.util.stream.Collectors.counting()));
        assertEquals(12, porTipo.get(TipoDeCasa.TERRENO));
        assertEquals(4, porTipo.get(TipoDeCasa.ESTABELECIMENTO_COMERCIAL));
        assertEquals(3, porTipo.get(TipoDeCasa.EMPRESA));
        assertEquals(19, tabuleiro.casas().stream().filter(c -> c instanceof Propriedade).count());
    }

    @Test
    void indiceInvalidoLancaExcecao() {
        assertThrows(IllegalArgumentException.class, () -> tabuleiro.casaEm(28));
        assertThrows(IllegalArgumentException.class, () -> tabuleiro.casaEm(-1));
    }
}
