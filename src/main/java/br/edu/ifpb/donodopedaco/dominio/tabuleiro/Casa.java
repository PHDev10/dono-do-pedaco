package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.Optional;

/** Casa do tabuleiro. Cada subclasse define seu proprio efeito em aoParar (polimorfismo). */
public abstract class Casa {

    private final int indice;
    private final String nome;

    protected Casa(int indice, String nome) {
        this.indice = indice;
        this.nome = nome;
    }

    public abstract TipoDeCasa tipo();

    public abstract void aoParar(Jogador jogador, ContextoDaJogada contexto);

    public int indice() {
        return indice;
    }

    public String nome() {
        return nome;
    }

    /** Preco de compra; 0 para casas que nao se compram. */
    public int preco() {
        return 0;
    }

    public Optional<Jogador> dono() {
        return Optional.empty();
    }

    /** Nivel de melhoria (0 a 5); 0 nas casas que nao tem melhorias. */
    public int nivelDeMelhoria() {
        return 0;
    }

    /** Custo de construir uma melhoria; 0 nas casas que nao aceitam. */
    public int custoDeMelhoria() {
        return 0;
    }

    /** A propria casa, se puder ser comprada (polimorfismo no lugar de instanceof). */
    public Optional<Propriedade> comoPropriedade() {
        return Optional.empty();
    }

    /** Grupo de cor para terrenos; vazio nas demais casas. */
    public String grupo() {
        return "";
    }
}
