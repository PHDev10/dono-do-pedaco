package br.edu.ifpb.donodopedaco.dominio.dados;

import java.util.Random;

public class DadosAleatorios implements Dados {

    private final Random sorteio;

    public DadosAleatorios() {
        this(new Random());
    }

    public DadosAleatorios(Random sorteio) {
        this.sorteio = sorteio;
    }

    @Override
    public ResultadoDosDados lancar() {
        return new ResultadoDosDados(sorteio.nextInt(6) + 1, sorteio.nextInt(6) + 1);
    }
}
