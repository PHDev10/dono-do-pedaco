package br.edu.ifpb.donodopedaco.ui.dialogos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import java.awt.Component;
import java.awt.Container;
import java.awt.Frame;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Diálogo inicial montado sem ser exibido. */
public class DialogoDeInicioTest {

    @Test
    void campoDeRodadasSoEditavelComLimite() throws Exception {
        noDialogo((dialogo, janela, conteudo) -> {
            JTextField rodadas = encontrar(conteudo, JTextField.class).stream()
                    .filter(campo -> "15".equals(campo.getText())).findFirst().orElseThrow();
            List<JRadioButton> opcoes = encontrar(conteudo, JRadioButton.class);
            assertTrue(opcoes.get(0).isSelected());
            assertFalse(rodadas.isEnabled());

            opcoes.get(1).doClick();
            assertTrue(rodadas.isEnabled());

            opcoes.get(0).doClick();
            assertFalse(rodadas.isEnabled());
        });
    }

    @Test
    void botaoEncerrarSubstituiCancelarEOTamanhoEhMaior() throws Exception {
        noDialogo((dialogo, janela, conteudo) -> {
            List<String> botoes = encontrar(conteudo, JButton.class).stream().map(JButton::getText).toList();
            assertTrue(botoes.contains("Encerrar"));
            assertFalse(botoes.contains("Cancelar"));

            janela.setContentPane(conteudo);
            dialogo.dimensionar(janela);
            assertTrue(janela.getWidth() >= 720 && janela.getHeight() >= 520);
            assertEquals(720, janela.getMinimumSize().width);
            assertTrue(janela.getWidth() <= 1366 && janela.getHeight() <= 728, "cabe em 1366x768");
        });
    }

    private void noDialogo(Verificacao verificacao) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "sem ambiente grafico");
        SwingUtilities.invokeAndWait(() -> {
            DialogoDeInicio dialogo = new DialogoDeInicio();
            JDialog janela = new JDialog((Frame) null);
            try {
                verificacao.verificar(dialogo, janela, dialogo.criarConteudo(janela));
            } finally {
                janela.dispose();
            }
        });
    }

    private <T> List<T> encontrar(Container raiz, Class<T> tipo) {
        List<T> achados = new ArrayList<>();
        for (Component filho : raiz.getComponents()) {
            if (tipo.isInstance(filho)) {
                achados.add(tipo.cast(filho));
            }
            if (filho instanceof Container container) {
                achados.addAll(encontrar(container, tipo));
            }
        }
        return achados;
    }

    private interface Verificacao {
        void verificar(DialogoDeInicio dialogo, JDialog janela, Container conteudo);
    }
}
