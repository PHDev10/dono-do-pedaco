package br.edu.ifpb.donodopedaco.ui.dialogos;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/** Toda ação sem volta começa na opção que não faz nada. */
public class ConfirmacoesTest {

    private final Confirmacoes confirmacoes = new Confirmacoes();

    @Test
    void falenciaEVendaComecamEmNao() {
        for (Confirmacao confirmacao : new Confirmacao[] {
                confirmacoes.falencia("Ana"), confirmacoes.vendaAoBanco("Valentina", 40)}) {
            assertArrayEquals(new Object[] {"Sim", "Não"}, confirmacao.opcoes());
            assertEquals("Não", confirmacao.opcaoInicial());
        }
        assertEquals("Vender Valentina ao Banco por R$ 40?", confirmacoes.vendaAoBanco("Valentina", 40).pergunta());
    }

    @Test
    void encerramentoComecaEmContinuarJogando() {
        Confirmacao encerramento = confirmacoes.encerramento();

        assertEquals("Encerrar a partida? O andamento será perdido.", encerramento.pergunta());
        assertArrayEquals(new Object[] {"Encerrar", "Continuar jogando"}, encerramento.opcoes());
        assertEquals("Continuar jogando", encerramento.opcaoInicial());
    }
}
