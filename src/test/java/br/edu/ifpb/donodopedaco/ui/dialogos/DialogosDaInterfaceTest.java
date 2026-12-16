package br.edu.ifpb.donodopedaco.ui.dialogos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.List;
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
    void trocaMontaUmItemDeCadaTipoPorLado() {
        List<CasaVisao> casas = List.of(
                new CasaVisao(6, "Cristo Redentor", TipoDeCasa.TERRENO, 100, "Ana", "Azul-claro"),
                new CasaVisao(8, "Mangabeira", TipoDeCasa.TERRENO, 100, "Bruno", "Azul-claro"));
        DialogoDeTroca dialogo = new DialogoDeTroca("Ana", List.of("Bruno"), casas);
        dialogo.preencherCampos("50", "Cristo Redentor", "", "Mangabeira");

        PedidoDeTroca pedido = dialogo.montarPedido();

        assertEquals("Bruno", pedido.destinatario());
        assertEquals(List.of(new OfertaDinheiro(50), new OfertaPropriedade(6)), pedido.oferece());
        assertEquals(List.of(new OfertaPropriedade(8)), pedido.pede());
        dialogo.preencherCampos("x", "(nenhuma)", "0", "(nenhuma)");
        assertThrows(IllegalArgumentException.class, dialogo::montarPedido);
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
