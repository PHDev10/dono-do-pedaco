package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.aluguel.PoliticaDeAluguel;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;

public class Empresa extends Propriedade {

    public Empresa(int indice, String nome, int preco, PoliticaDeAluguel politica) {
        super(indice, nome, preco, politica);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.EMPRESA;
    }
}
