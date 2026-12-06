package br.edu.ifpb.donodopedaco.dominio.carta;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

/** Monte de cartas: saca do topo e devolve no fim. */
public class Baralho {

    private final Deque<Carta> cartas = new ArrayDeque<>();

    public Baralho(List<Carta> iniciais, Embaralhador embaralhador) {
        List<Carta> copia = new ArrayList<>(iniciais);
        embaralhador.embaralhar(copia);
        cartas.addAll(copia);
    }

    public Carta sacar() {
        return cartas.removeFirst();
    }

    public void devolver(Carta carta) {
        cartas.addLast(carta);
    }

    public int quantidade() {
        return cartas.size();
    }
}
