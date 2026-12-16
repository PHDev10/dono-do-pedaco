package br.edu.ifpb.donodopedaco.ui.apresentacao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O que cada casa do tabuleiro mostra, sem nenhum componente Swing. */
public class ApresentacaoDoTabuleiroTest {

    private final ApresentacaoDoTabuleiro apresentacao = new ApresentacaoDoTabuleiro();
    private final PaletaDoTabuleiro paleta = new PaletaDoTabuleiro();

    private final JogadorVisao ana = new JogadorVisao("Ana", "Chapeu", 1500, 4, false);
    private final JogadorVisao bruno = new JogadorVisao("Bruno", "Carro", 1500, 4, false);

    @Test
    void terrenoSemDonoTemFaixaDoGrupoEDicaCompleta() {
        DescricaoDaCasa casa = descrever(
                new CasaVisao(4, "Sorte Grande", TipoDeCasa.TERRENO, 150, null, "Rosa"), List.of(), null);

        assertEquals("Sorte Grande", casa.nome());
        assertEquals(paleta.grupo("Rosa"), casa.faixaDoGrupo());
        assertNull(casa.dono());
        assertNull(casa.corDoDono());
        assertEquals("", casa.marcaDeNivel());
        assertEquals("<html><b>Sorte Grande</b><br>Casa 4 · Terreno (grupo Rosa)<br>Preço: R$ 150"
                + "<br>Dono: sem dono</html>", casa.dica());
    }

    @Test
    void terrenoComDonoMostraNivelTresEHotel() {
        DescricaoDaCasa tres = descrever(terreno("Bruno", 3), List.of(ana, bruno), null);
        DescricaoDaCasa hotel = descrever(terreno("Bruno", 5), List.of(ana, bruno), null);

        assertEquals("Bruno", tres.dono());
        assertEquals(paleta.jogador(1), tres.corDoDono());
        assertEquals("C3", tres.marcaDeNivel());
        assertTrue(tres.dica().contains("Dono: Bruno<br>Melhoria: 3 casas"));
        assertEquals("Hotel", hotel.marcaDeNivel());
        assertTrue(hotel.dica().contains("Melhoria: hotel"));
    }

    @Test
    void casasEspeciaisTemFundoProprioENaoTemFaixaNemPreco() {
        DescricaoDaCasa inicio = descrever(
                new CasaVisao(0, "Início", TipoDeCasa.INICIO, 0, null, ""), List.of(), null);
        DescricaoDaCasa imposto = descrever(
                new CasaVisao(11, "Imposto de Renda", TipoDeCasa.IMPOSTO, 0, null, ""), List.of(), null);

        assertNull(inicio.faixaDoGrupo());
        assertNotEquals(inicio.fundo(), imposto.fundo());
        assertEquals("<html><b>Início</b><br>Casa 0 · Início</html>", inicio.dica());
    }

    @Test
    void seisJogadoresViramSeisFichasNaOrdemDeCadastro() {
        List<JogadorVisao> jogadores = new ArrayList<>();
        for (String nome : List.of("Ana", "Bruno", "carla", "Davi", "Érica", "Fábio")) {
            jogadores.add(new JogadorVisao(nome, "x", 1500, 4, false));
        }

        List<FichaDeJogador> fichas = descrever(terreno(null, 0), jogadores, jogadores.get(2)).fichas();

        assertEquals(List.of("A", "B", "C", "D", "É", "F"), fichas.stream().map(FichaDeJogador::inicial).toList());
        assertEquals(6, fichas.stream().map(FichaDeJogador::cor).distinct().count());
        assertEquals(List.of("carla"), fichas.stream().filter(FichaDeJogador::daVez)
                .map(FichaDeJogador::nome).toList());
    }

    @Test
    void falidoNaoApareceEOsOutrosMantemACor() {
        JogadorVisao falida = new JogadorVisao("Ana", "Chapeu", 0, 4, true);

        List<FichaDeJogador> fichas = descrever(terreno(null, 0), List.of(falida, bruno), null).fichas();

        assertEquals(1, fichas.size());
        assertEquals("Bruno", fichas.get(0).nome());
        assertEquals(paleta.jogador(1), fichas.get(0).cor());
    }

    @Test
    void presoApareceMarcadoEVisitanteNao() {
        JogadorVisao preso = new JogadorVisao("Ana", "Chapeu", 1500, 7, false, true, 0);
        JogadorVisao visitante = new JogadorVisao("Bruno", "Carro", 1500, 7, false);
        CasaVisao prisao = new CasaVisao(7, "Prisão (visita)", TipoDeCasa.PRISAO, 0, null, "");

        DescricaoDaCasa casa = descrever(prisao, List.of(preso, visitante), preso);

        assertTrue(casa.fichas().get(0).preso());
        assertFalse(casa.fichas().get(1).preso());
        assertTrue(casa.dica().contains("Aqui: Ana (preso) (da vez), Bruno"));
    }

    @Test
    void nomesNaDicaSaoEscapados() {
        JogadorVisao jogador = new JogadorVisao("<Ze&>", "x", 1500, 4, false);

        String dica = descrever(terreno(null, 0), List.of(jogador), null).dica();

        assertTrue(dica.contains("&lt;Ze&amp;&gt;"));
    }

    private CasaVisao terreno(String dono, int nivel) {
        return new CasaVisao(4, "Terreno", TipoDeCasa.TERRENO, 100, dono, "Marrom", nivel, 50);
    }

    private DescricaoDaCasa descrever(CasaVisao casa, List<JogadorVisao> jogadores, JogadorVisao daVez) {
        return apresentacao.descrever(List.of(casa), jogadores, daVez).get(0);
    }
}
