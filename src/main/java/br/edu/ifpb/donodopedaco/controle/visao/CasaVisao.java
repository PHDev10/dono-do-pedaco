package br.edu.ifpb.donodopedaco.controle.visao;

import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;

/**
 * Retrato imutavel de uma casa. preco e 0 nas casas que nao se compram;
 * dono e o nome do dono (null se nao houver); grupo e a cor do terreno ("" nas demais);
 * nivelDeMelhoria vai de 0 a 5 (5 = hotel) e custoDeMelhoria e 0 nas casas que nao aceitam melhorias.
 */
public record CasaVisao(int indice, String nome, TipoDeCasa tipo, int preco, String dono, String grupo,
                        int nivelDeMelhoria, int custoDeMelhoria) {

    /** Compatibilidade com a versao anterior do contrato: sem melhorias. */
    public CasaVisao(int indice, String nome, TipoDeCasa tipo, int preco, String dono, String grupo) {
        this(indice, nome, tipo, preco, dono, grupo, 0, 0);
    }
}
