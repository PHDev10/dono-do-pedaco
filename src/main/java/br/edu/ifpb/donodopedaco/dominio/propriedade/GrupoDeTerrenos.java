package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Grupo de cor. Sabe quem o possui por inteiro e em que nivel de melhoria seus terrenos estao. */
public class GrupoDeTerrenos {

    private final String nome;
    private final int custoDeMelhoria;
    private final List<Terreno> terrenos = new ArrayList<>();

    public GrupoDeTerrenos(String nome, int custoDeMelhoria) {
        this.nome = nome;
        this.custoDeMelhoria = custoDeMelhoria;
    }

    public void adicionar(Terreno terreno) {
        terrenos.add(terreno);
    }

    public boolean completoPor(Jogador jogador) {
        return !terrenos.isEmpty()
                && terrenos.stream().allMatch(t -> t.dono().filter(d -> d == jogador).isPresent());
    }

    int menorNivel() {
        return terrenos.stream().mapToInt(Terreno::nivelDeMelhoria).min().orElse(0);
    }

    int maiorNivel() {
        return terrenos.stream().mapToInt(Terreno::nivelDeMelhoria).max().orElse(0);
    }

    public boolean temMelhorias() {
        return maiorNivel() > 0;
    }

    public String nome() {
        return nome;
    }

    public int custoDeMelhoria() {
        return custoDeMelhoria;
    }

    List<Terreno> terrenos() {
        return Collections.unmodifiableList(terrenos);
    }
}
