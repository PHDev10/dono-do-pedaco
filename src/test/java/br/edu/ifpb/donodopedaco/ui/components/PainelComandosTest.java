package br.edu.ifpb.donodopedaco.ui.components;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import java.awt.Component;
import java.lang.reflect.Proxy;
import java.util.Arrays;
import javax.swing.JButton;
import org.junit.jupiter.api.Test;

/** Habilitação e ligação dos botões, sem janela. */
public class PainelComandosTest {

    private int respostasPedidas;
    private final PainelComandos painel = new PainelComandos(acoesQueNaoFazemNada(), () -> -1,
            Runnable::run, () -> respostasPedidas++);

    @Test
    void responderPropostaSoHabilitaEsperandoResposta() {
        for (FaseDoTurno fase : FaseDoTurno.values()) {
            painel.atualizarEstado(new EstadoDosComandos(fase, false, false, false, false, false, false, false));

            assertEquals(fase == FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA,
                    botao("Responder proposta").isEnabled(), "fase " + fase);
        }
    }

    @Test
    void responderPropostaChamaOQueAJanelaEntregou() {
        painel.atualizarEstado(new EstadoDosComandos(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA,
                false, false, false, false, false, false, false));

        botao("Responder proposta").doClick(0);

        assertEquals(1, respostasPedidas);
    }

    @Test
    void botoesQueDependemDeCondicaoExplicamQuandoFuncionam() {
        for (String texto : new String[] {"Construir", "Vender melhoria", "Vender ao banco", "Quitar dívida",
                "Pagar fiança", "Usar carta"}) {
            assertFalse(botao(texto).isEnabled(), texto);
            assertTrue(botao(texto).getToolTipText().length() > 20, texto);
        }
    }

    private JButton botao(String texto) {
        return Arrays.stream(painel.getComponents())
                .map((Component c) -> (JButton) c)
                .filter(b -> texto.equals(b.getText()))
                .findFirst()
                .orElseThrow();
    }

    private PainelComandos.Acoes acoesQueNaoFazemNada() {
        return (PainelComandos.Acoes) Proxy.newProxyInstance(
                PainelComandos.Acoes.class.getClassLoader(),
                new Class<?>[] {PainelComandos.Acoes.class},
                (proxy, metodo, argumentos) -> null);
    }
}
