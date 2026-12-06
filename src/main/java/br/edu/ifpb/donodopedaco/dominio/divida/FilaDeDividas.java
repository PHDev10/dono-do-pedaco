package br.edu.ifpb.donodopedaco.dominio.divida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/** Dividas pendentes, tratadas uma de cada vez na ordem em que surgiram. */
class FilaDeDividas {

    private final Deque<Divida> dividas = new ArrayDeque<>();

    void adicionar(Divida divida) {
        dividas.addLast(divida);
    }

    Optional<Divida> atual() {
        return Optional.ofNullable(dividas.peekFirst());
    }

    void removerAtual() {
        dividas.removeFirst();
    }

    void cancelarDe(Jogador devedor) {
        dividas.removeIf(d -> d.devedor() == devedor);
    }

    boolean vazia() {
        return dividas.isEmpty();
    }
}
