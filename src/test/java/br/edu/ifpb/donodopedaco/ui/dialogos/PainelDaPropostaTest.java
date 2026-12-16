package br.edu.ifpb.donodopedaco.ui.dialogos;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import java.awt.Dimension;
import java.util.Collections;
import java.util.List;
import org.junit.jupiter.api.Test;

/** O texto e o tamanho da pergunta ao destinatário, sem abrir diálogo. */
public class PainelDaPropostaTest {

    @Test
    void cadaItemFicaNumaLinha() {
        PainelDaProposta painel = new PainelDaProposta(new PropostaVisao("Ana", "Bruno",
                List.of("R$ 100", "Mangabeira (casa 8)"), List.of("1 carta de Saída livre")));

        assertEquals("Ana oferece:\n• R$ 100\n• Mangabeira (casa 8)\n\nPede em troca:\n• 1 carta de Saída livre",
                painel.texto());
    }

    @Test
    void muitasPropriedadesNaoEstouramATela() {
        List<String> muitas = Collections.nCopies(20, "Mercado Central de Campina Grande (casa 16)");

        Dimension tamanho = new PainelDaProposta(new PropostaVisao("Ana", "Bruno", muitas, muitas))
                .getPreferredSize();

        assertTrue(tamanho.width <= 540 && tamanho.height <= 300, tamanho.toString());
    }
}
