package br.edu.ifpb.donodopedaco.dominio.dados;

import java.util.ArrayDeque;
import java.util.Deque;

/** Dados de teste: devolve os pares informados, em ordem. Ex.: new DadosDeterministicos(2, 3, 6, 6). */
public class DadosDeterministicos implements Dados {

    private final Deque<ResultadoDosDados> fila = new ArrayDeque<>();

    public DadosDeterministicos(int... valores) {
        for (int i = 0; i < valores.length; i += 2) {
            fila.add(new ResultadoDosDados(valores[i], valores[i + 1]));
        }
    }

    @Override
    public ResultadoDosDados lancar() {
        return fila.removeFirst();
    }
}
