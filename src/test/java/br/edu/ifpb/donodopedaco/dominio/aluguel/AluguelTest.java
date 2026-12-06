package br.edu.ifpb.donodopedaco.dominio.aluguel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoFalso;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import org.junit.jupiter.api.Test;

public class AluguelTest {

    private final Tabuleiro tabuleiro = new Tabuleiro();
    private final Jogador dono = new Jogador("Dono", "Chapeu", 1500);
    private final Jogador visitante = new Jogador("Visita", "Carro", 1500);

    private int pararEm(int indice, int somaDosDados) {
        ContextoFalso contexto = new ContextoFalso(somaDosDados);
        tabuleiro.casaEm(indice).aoParar(visitante, contexto);
        return contexto.aluguelPago;
    }

    @Test
    void terrenoCobraAluguelBaseFixo() {
        tabuleiro.casaEm(1);
        ((Propriedade) tabuleiro.casaEm(1)).comprarPor(dono);
        assertEquals(4, pararEm(1, 9));
        assertEquals(1496, visitante.saldo());
        assertEquals(1440 + 4, dono.saldo());
    }

    @Test
    void comercialCobra25PorEstabelecimentoDoDono() {
        ((Propriedade) tabuleiro.casaEm(5)).comprarPor(dono);
        assertEquals(25, pararEm(5, 7));
        ((Propriedade) tabuleiro.casaEm(16)).comprarPor(dono);
        assertEquals(50, pararEm(5, 7));
        ((Propriedade) tabuleiro.casaEm(23)).comprarPor(dono);
        assertEquals(75, pararEm(5, 7));
    }

    @Test
    void empresaCobraSomaDosDadosVezes4() {
        ((Propriedade) tabuleiro.casaEm(4)).comprarPor(dono);
        assertEquals(40, pararEm(4, 10));
    }

    @Test
    void empresaCobraVezes10SeDonoTemTodas() {
        ((Propriedade) tabuleiro.casaEm(4)).comprarPor(dono);
        ((Propriedade) tabuleiro.casaEm(11)).comprarPor(dono);
        ((Propriedade) tabuleiro.casaEm(18)).comprarPor(dono);
        assertEquals(100, pararEm(4, 10));
    }

    @Test
    void empresaDeOutroDonoNaoContaParaMultiplicador() {
        ((Propriedade) tabuleiro.casaEm(4)).comprarPor(dono);
        ((Propriedade) tabuleiro.casaEm(11)).comprarPor(dono);
        ((Propriedade) tabuleiro.casaEm(18)).comprarPor(new Jogador("Outro", "Cao", 1500));
        assertEquals(40, pararEm(4, 10));
    }
}
