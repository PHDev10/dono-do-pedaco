package br.edu.ifpb.donodopedaco.dominio.divida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.Optional;

/** Valor que um jogador deve a outro jogador ou ao banco (credor vazio) e ainda nao foi transferido. */
public class Divida {

    private final Jogador devedor;
    private final Optional<Jogador> credor;
    private final int valor;
    private final Runnable aoQuitar;

    Divida(Jogador devedor, Optional<Jogador> credor, int valor, Runnable aoQuitar) {
        this.devedor = devedor;
        this.credor = credor;
        this.valor = valor;
        this.aoQuitar = aoQuitar;
    }

    public Jogador devedor() {
        return devedor;
    }

    /** Vazio quando o credor e o banco. */
    public Optional<Jogador> credor() {
        return credor;
    }

    public int valor() {
        return valor;
    }

    /** Avisa o que motivou a cobranca (aluguel, imposto...) no momento em que ela e paga. */
    void quitada() {
        aoQuitar.run();
    }
}
