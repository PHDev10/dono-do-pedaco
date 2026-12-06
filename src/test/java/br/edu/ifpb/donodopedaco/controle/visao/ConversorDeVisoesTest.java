package br.edu.ifpb.donodopedaco.controle.visao;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.DesfechoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

public class ConversorDeVisoesTest {

    private final ConversorDeVisoes conversor = new ConversorDeVisoes();

    @Test
    void resultadoOrdenaPorPatrimonioComFalidosPorUltimo() {
        Tabuleiro tabuleiro = new Tabuleiro();
        Jogador pobre = new Jogador("Pobre", "p1", 1000);
        Jogador rico = new Jogador("Rico", "p2", 2000);
        Jogador medio = new Jogador("Medio", "p3", 1500);
        Jogador falido = new Jogador("Falido", "p4", 500);
        tabuleiro.propriedadeEm(1).orElseThrow().comprarPor(pobre); // R$ 60: saldo 940, patrimonio 1000
        falido.entregarSaldo();
        falido.declararFalido(2);

        DesfechoDaPartida desfecho = new DesfechoDaPartida("fim de teste", List.of(rico),
                List.of(pobre, falido, rico, medio), 3);
        ResultadoDaPartida resultado = conversor.resultado(desfecho);

        assertEquals("fim de teste", resultado.motivo());
        assertEquals(List.of("Rico"), resultado.vencedores());
        assertEquals(3, resultado.rodadasJogadas());
        assertEquals(List.of("Rico", "Medio", "Pobre", "Falido"),
                resultado.resumos().stream().map(ResumoDoJogador::nome).toList());
        assertEquals(new ResumoDoJogador("Pobre", "p1", 940, 1000, 1, false, 0), resultado.resumos().get(2));
        assertEquals(new ResumoDoJogador("Falido", "p4", 0, 0, 0, true, 2), resultado.resumos().get(3));
    }

    @Test
    void nomeDoCredorUsaBancoQuandoNaoHaJogador() {
        assertEquals("Banco", conversor.nomeDoCredor(Optional.empty()));
        assertEquals("Ana", conversor.nomeDoCredor(Optional.of(new Jogador("Ana", "x", 0))));
    }
}
