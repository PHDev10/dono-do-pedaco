package br.edu.ifpb.donodopedaco.dominio.carta;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

/** Carta de Sorte ou Reves. Cada subclasse tem o proprio efeito (polimorfismo, sem switch por tipo). */
public abstract class Carta {

    private final String texto;

    protected Carta(String texto) {
        this.texto = texto;
    }

    public String texto() {
        return texto;
    }

    public abstract void aplicar(Jogador jogador, ContextoDaJogada contexto);

    /** True se a carta fica com o jogador ate ser usada (so entao volta ao baralho). */
    public boolean ficaComJogador() {
        return false;
    }
}
