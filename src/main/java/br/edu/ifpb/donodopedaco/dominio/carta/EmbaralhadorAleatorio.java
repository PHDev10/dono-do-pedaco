package br.edu.ifpb.donodopedaco.dominio.carta;

import java.util.Collections;
import java.util.List;
import java.util.Random;

public class EmbaralhadorAleatorio implements Embaralhador {

    private final Random sorteio;

    public EmbaralhadorAleatorio() {
        this(new Random());
    }

    public EmbaralhadorAleatorio(Random sorteio) {
        this.sorteio = sorteio;
    }

    @Override
    public void embaralhar(List<Carta> cartas) {
        Collections.shuffle(cartas, sorteio);
    }
}
