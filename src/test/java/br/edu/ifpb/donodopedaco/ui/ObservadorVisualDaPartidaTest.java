package br.edu.ifpb.donodopedaco.ui;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.ResumoDoJogador;
import br.edu.ifpb.donodopedaco.ui.components.PainelHistorico;
import java.awt.Component;
import java.awt.Container;
import java.util.List;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Concordância e plural das mensagens do histórico. */
public class ObservadorVisualDaPartidaTest {

    @Test
    void historicoConcordaComOBancoEComOSingular() throws Exception {
        PainelHistorico historico = new PainelHistorico();
        ObservadorVisualDaPartida observador = new ObservadorVisualDaPartida(historico, () -> { });
        JogadorVisao ana = new JogadorVisao("Ana", "Chapeu", 0, 4, false);

        SwingUtilities.invokeAndWait(() -> {
            observador.dividaPendente(ana, "Banco", 100);
            observador.dividaPendente(ana, "Bruno", 20);
            observador.jogadorFalido(ana, "Banco");
            observador.fimDePartida(new ResultadoDaPartida("motivo", List.of("Bruno"), 3,
                    List.of(new ResumoDoJogador("Bruno", "Carro", 10, 110, 1, false, 0))));
        });

        String texto = areaDeTexto(historico).getText();
        assertTrue(texto.contains("deve R$ 100 ao Banco"), texto);
        assertTrue(texto.contains("deve R$ 20 a Bruno"), texto);
        assertTrue(texto.contains("seus bens foram para o Banco"), texto);
        assertTrue(texto.contains("Vencedor: Bruno"), texto);
        assertTrue(texto.contains("1 propriedade"), texto);
        assertFalse(texto.contains("1 propriedades"), texto);
    }

    private JTextArea areaDeTexto(Container raiz) {
        for (Component filho : raiz.getComponents()) {
            if (filho instanceof JTextArea area) {
                return area;
            }
            if (filho instanceof Container interno) {
                JTextArea achada = areaDeTexto(interno);
                if (achada != null) {
                    return achada;
                }
            }
        }
        return null;
    }
}
