package br.edu.ifpb.donodopedaco.ui.dialogos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaCartaDeSaida;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.awt.Component;
import java.awt.Container;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import org.junit.jupiter.api.Test;

/** Logica dos dialogos que nao precisa de tela. */
public class DialogosDaInterfaceTest {

    private final FormularioDeInicio formulario = new FormularioDeInicio();

    @Test
    void formularioMontaJogadoresEModo() {
        ConfiguracaoDaPartida semLimite = formulario.montar(List.of(" Ana ", "Bruno"), List.of("a", "b"), false, "");
        assertEquals("Ana", semLimite.jogadores().get(0).nome());
        assertTrue(semLimite.modoDeFim() instanceof ModoSemLimite);
        ConfiguracaoDaPartida limitada = formulario.montar(List.of("Ana", "Bruno"), List.of("a", "b"), true, " 3 ");
        assertEquals(new ModoComLimite(3), limitada.modoDeFim());
    }

    @Test
    void formularioRecusaDadosInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> formulario.montar(List.of("Ana", " "), List.of("a", "b"), false, ""));
        assertThrows(IllegalArgumentException.class,
                () -> formulario.montar(List.of("Ana", "ana"), List.of("a", "b"), false, ""));
        for (String rodadas : new String[] {"0", "-1", "abc", ""}) {
            assertThrows(IllegalArgumentException.class,
                    () -> formulario.montar(List.of("Ana", "Bruno"), List.of("a", "b"), true, rodadas));
        }
    }

    @Test
    void nomeEPersonagemSaoObrigatoriosComAteDezoitoCaracteres() {
        String dezoito = "a".repeat(18);
        ConfiguracaoDaPartida noLimite = formulario.montar(
                List.of(dezoito, " Bruno "), List.of(dezoito, "Carro"), false, "");
        assertEquals(dezoito, noLimite.jogadores().get(0).nome());

        assertMensagem("O nome do jogador 2 deve ter no máximo 18 caracteres.",
                List.of("Ana", dezoito + "a"), List.of("a", "b"));
        assertMensagem("Preencha o personagem do jogador 1.", List.of("Ana", "Bruno"), List.of("  ", "b"));
        assertMensagem("O personagem do jogador 2 deve ter no máximo 18 caracteres.",
                List.of("Ana", "Bruno"), List.of("a", dezoito + "b"));
        assertMensagem("Preencha o nome do jogador 1.", List.of("", "Bruno"), List.of("a", "b"));
    }

    private void assertMensagem(String esperada, List<String> nomes, List<String> personagens) {
        IllegalArgumentException erro = assertThrows(IllegalArgumentException.class,
                () -> formulario.montar(nomes, personagens, false, ""));
        assertEquals(esperada, erro.getMessage());
    }

    private final OpcoesDeTroca opcoes = new OpcoesDeTroca(
            new JogadorVisao("Ana", "Chapeu", 1500, 0, false, false, 2),
            List.of(new JogadorVisao("Bruno", "Carro", 1500, 0, false, false, 0),
                    new JogadorVisao("Carla", "Navio", 1500, 0, false, false, 1)),
            List.of(new CasaVisao(6, "Cristo Redentor", TipoDeCasa.TERRENO, 100, "Ana", "Azul-claro"),
                    new CasaVisao(8, "Mangabeira", TipoDeCasa.TERRENO, 100, "Bruno", "Azul-claro"),
                    new CasaVisao(9, "Imposto de Renda", TipoDeCasa.IMPOSTO, 0, null, ""),
                    new CasaVisao(10, "Bancários", TipoDeCasa.TERRENO, 120, "Ana", "Azul-claro")));

    @Test
    void trocaJuntaDinheiroVariasPropriedadesECartas() {
        DialogoDeTroca dialogo = new DialogoDeTroca(opcoes);
        dialogo.oferta().preencher("50", Set.of(6, 10), 2);
        dialogo.pedido().preencher("", Set.of(8), 0);

        PedidoDeTroca pedido = dialogo.montarPedido();

        assertEquals("Bruno", pedido.destinatario());
        assertEquals(List.of(new OfertaDinheiro(50), new OfertaPropriedade(6), new OfertaPropriedade(10),
                new OfertaCartaDeSaida(2)), pedido.oferece());
        assertEquals(List.of(new OfertaPropriedade(8)), pedido.pede());
    }

    @Test
    void oDestinatarioEscolhidoDefineOQuePodeSerPedido() {
        DialogoDeTroca dialogo = new DialogoDeTroca(opcoes);
        assertEquals(0, dialogo.pedido().maximoDeCartas());
        assertEquals(2, dialogo.oferta().maximoDeCartas());

        dialogo.escolherDestinatario("Carla");
        dialogo.pedido().preencher("10", Set.of(8), 1); // a casa 8 e de Bruno: nao esta na lista de Carla

        assertEquals(1, dialogo.pedido().maximoDeCartas());
        assertEquals("Carla", dialogo.montarPedido().destinatario());
        assertEquals(List.of(new OfertaDinheiro(10), new OfertaCartaDeSaida(1)), dialogo.montarPedido().pede());
    }

    @Test
    void valorInvalidoNaoMontaPedido() {
        DialogoDeTroca dialogo = new DialogoDeTroca(opcoes);
        for (String valor : new String[] {"x", "-1", "1,5"}) {
            dialogo.oferta().preencher(valor, Set.of(), 0);
            assertThrows(IllegalArgumentException.class, dialogo::montarPedido);
        }
    }

    @Test
    void formularioDeTrocaCabeNaJanelaMinima() {
        Dimension tamanho = new DialogoDeTroca(opcoes).campos().getPreferredSize();

        assertTrue(tamanho.width <= 900 && tamanho.height <= 560, tamanho.toString());
    }

    @Test
    void botoesPadraoDosDialogosFicamEmPortugues() {
        new RotulosDosDialogos().aplicar();
        JOptionPane painel = new JOptionPane("?", JOptionPane.QUESTION_MESSAGE,
                JOptionPane.YES_NO_CANCEL_OPTION);

        List<String> textos = new ArrayList<>();
        coletarBotoes(painel, textos);

        assertEquals(List.of("Sim", "Não", "Cancelar"), textos);
    }

    private void coletarBotoes(Container raiz, List<String> textos) {
        for (Component filho : raiz.getComponents()) {
            if (filho instanceof JButton botao) {
                textos.add(botao.getText());
            } else if (filho instanceof Container interno) {
                coletarBotoes(interno, textos);
            }
        }
    }

    @Test
    void painelDeResultadoTemUmaLinhaPorJogador() {
        ResultadoDaPartida resultado = new ResultadoDaPartida("motivo", List.of("Ana"), 3, List.of(
                new ResumoDoJogador("Ana", "Chapeu", 100, 250, 1, false, 0),
                new ResumoDoJogador("Bruno", "Carro", 0, 0, 0, true, 2)));

        PainelDeResultado painel = new PainelDeResultado(resultado);

        assertEquals(2, painel.tabela().getRowCount());
        assertEquals("rodada 2", painel.tabela().getValueAt(1, 5));
    }
}
