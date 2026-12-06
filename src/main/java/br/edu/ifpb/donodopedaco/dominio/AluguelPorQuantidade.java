package br.edu.ifpb.donodopedaco.dominio;

/** Aluguel = valor por unidade x quantidade de propriedades do mesmo tipo que o dono possui. */
public class AluguelPorQuantidade implements PoliticaDeAluguel {

    private final int valorPorUnidade;

    public AluguelPorQuantidade(int valorPorUnidade) {
        this.valorPorUnidade = valorPorUnidade;
    }

    @Override
    public int calcular(Propriedade propriedade, int somaDosDados) {
        Jogador dono = propriedade.dono().orElseThrow();
        return (int) (valorPorUnidade * dono.quantidadeDe(propriedade.getClass()));
    }
}
