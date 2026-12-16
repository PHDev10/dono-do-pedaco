package br.edu.ifpb.donodopedaco.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Quando fechar a janela pergunta antes, sem abrir janela nenhuma. */
public class EncerramentoDaJanelaTest {

    private final List<String> perguntas = new ArrayList<>();
    private boolean resposta;
    private final EncerramentoDaJanela encerramento = new EncerramentoDaJanela(
            (DialogosDaPartida) Proxy.newProxyInstance(DialogosDaPartida.class.getClassLoader(),
                    new Class<?>[] {DialogosDaPartida.class}, (proxy, metodo, argumentos) -> {
                        perguntas.add(metodo.getName());
                        return resposta;
                    }));

    @Test
    void noMeioDaPartidaSoFechaSeConfirmarem() {
        for (FaseDoTurno fase : FaseDoTurno.values()) {
            if (fase != FaseDoTurno.FIM_DE_PARTIDA) {
                resposta = false;
                assertFalse(encerramento.podeFechar(fase));
                resposta = true;
                assertTrue(encerramento.podeFechar(fase));
            }
        }
        assertEquals(10, perguntas.size());
        assertTrue(perguntas.stream().allMatch("confirmarEncerramento"::equals));
    }

    @Test
    void depoisDoFimFechaSemPerguntar() {
        assertTrue(encerramento.podeFechar(FaseDoTurno.FIM_DE_PARTIDA));
        assertEquals(List.of(), perguntas);
    }
}
