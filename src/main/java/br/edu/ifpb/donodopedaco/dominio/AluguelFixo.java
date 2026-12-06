package br.edu.ifpb.donodopedaco.dominio;

public class AluguelFixo implements PoliticaDeAluguel {

    private final int valor;

    public AluguelFixo(int valor) {
        this.valor = valor;
    }

    @Override
    public int calcular(Propriedade propriedade, int somaDosDados) {
        return valor;
    }
}
