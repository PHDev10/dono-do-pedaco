package br.edu.ifpb.donodopedaco.controle.visao;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

/** As visões guardam cópias: mexer na lista original ou na devolvida não muda o que já foi entregue. */
public class VisoesImutaveisTest {

    @Test
    void propostaEResultadoCopiamAsListas() {
        List<String> nomes = new ArrayList<>(List.of("Ana"));

        PropostaVisao proposta = new PropostaVisao("Ana", "Bruno", nomes, nomes);
        ResultadoDaPartida resultado = new ResultadoDaPartida("motivo", nomes, 1, new ArrayList<>());
        nomes.add("Carla");

        assertEquals(List.of("Ana"), proposta.oferece());
        assertEquals(List.of("Ana"), proposta.pede());
        assertEquals(List.of("Ana"), resultado.vencedores());
        assertThrows(UnsupportedOperationException.class, () -> proposta.oferece().add("x"));
        assertThrows(UnsupportedOperationException.class, () -> resultado.resumos().add(null));
    }
}
