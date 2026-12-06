package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.aluguel.AluguelPorQuantidade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;

public class EstabelecimentoComercial extends Propriedade {

    public EstabelecimentoComercial(int indice, String nome, int preco, int aluguelPorEstabelecimento) {
        super(indice, nome, preco, new AluguelPorQuantidade(aluguelPorEstabelecimento));
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.ESTABELECIMENTO_COMERCIAL;
    }
}
