package br.edu.ifpb.donodopedaco.dominio;

public class EstabelecimentoComercial extends Propriedade {

    public EstabelecimentoComercial(int indice, String nome, int preco, int aluguelPorEstabelecimento) {
        super(indice, nome, preco, new AluguelPorQuantidade(aluguelPorEstabelecimento));
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.ESTABELECIMENTO_COMERCIAL;
    }
}
