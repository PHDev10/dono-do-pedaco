package br.edu.ifpb.donodopedaco.ui.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import br.edu.ifpb.donodopedaco.ui.apresentacao.GradeDeFichas;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;

/** Tabuleiro montado, medido e desenhado numa imagem, sem janela. */
public class PainelTabuleiroTest {

    private static final Dimension AREA_NA_JANELA_MINIMA = new Dimension(986, 612);

    private final PainelTabuleiro tabuleiro = criarTabuleiro();

    @Test
    void preferidoCabeNaJanelaMinima() {
        Dimension preferido = tabuleiro.getPreferredSize();

        assertTrue(preferido.width <= AREA_NA_JANELA_MINIMA.width
                && preferido.height <= AREA_NA_JANELA_MINIMA.height, preferido.toString());
    }

    @Test
    void seisFichasFicamDentroDaCasaNaJanelaMinima() {
        List<JogadorVisao> jogadores = IntStream.range(0, 6)
                .mapToObj(i -> new JogadorVisao("J" + i, "x", 1500, 7, false, i == 0, 0))
                .toList();
        tabuleiro.atualizar(casas(), jogadores, jogadores.get(1));
        tabuleiro.setSize(AREA_NA_JANELA_MINIMA);
        tabuleiro.doLayout();
        CasaPainel prisao = tabuleiro.casas().get(7);

        GradeDeFichas grade = new GradeDeFichas();
        List<Rectangle> posicoes = grade.posicionar(prisao.descricao().fichas().size(),
                grade.area(prisao.getSize()));

        assertEquals(6, posicoes.size());
        Rectangle dentro = new Rectangle(prisao.getSize());
        assertTrue(posicoes.stream().allMatch(dentro::contains), posicoes.toString());

        BufferedImage imagem = new BufferedImage(986, 612, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = imagem.createGraphics();
        tabuleiro.paint(g); // exercita o desenho de todas as casas
        g.dispose();
        Rectangle casa = prisao.getBounds();
        Rectangle ficha = posicoes.get(0);
        assertEquals(prisao.descricao().fichas().get(0).cor().getRGB(),
                imagem.getRGB(casa.x + ficha.x + 2, casa.y + ficha.y + ficha.height / 2));
    }

    @Test
    void cliqueAvisaOIndiceEDestaqueMarcaSoUmaCasa() {
        List<Integer> cliques = new ArrayList<>();
        tabuleiro.aoClicarNaCasa(cliques::add);
        CasaPainel casa = tabuleiro.casas().get(12);

        casa.dispatchEvent(new MouseEvent(casa, MouseEvent.MOUSE_PRESSED, 0L, 0, 3, 3, 1, false,
                MouseEvent.BUTTON1));
        tabuleiro.destacarCasa(12);

        assertEquals(List.of(12), cliques);
        assertEquals(List.of(casa), tabuleiro.casas().stream().filter(CasaPainel::destacada).toList());
        tabuleiro.destacarCasa(-1);
        assertTrue(tabuleiro.casas().stream().noneMatch(CasaPainel::destacada));
    }

    private List<CasaVisao> casas() {
        return IntStream.range(0, 28)
                .mapToObj(i -> new CasaVisao(i, "Casa de nome bem comprido " + i, TipoDeCasa.TERRENO, 100,
                        i % 2 == 0 ? "J1" : null, "Marrom", i % 6, 50))
                .toList();
    }

    private PainelTabuleiro criarTabuleiro() {
        PainelComandos.Acoes acoes = (PainelComandos.Acoes) Proxy.newProxyInstance(
                PainelComandos.Acoes.class.getClassLoader(),
                new Class<?>[] {PainelComandos.Acoes.class}, (proxy, metodo, argumentos) -> null);
        return new PainelTabuleiro(
                new PainelComandos(acoes, () -> -1, Runnable::run, () -> { }),
                new PainelHistorico(),
                new PainelInformacoes());
    }
}
