package br.edu.ifpb.donodopedaco.dominio.aluguel;

import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;

class AluguelFixo implements PoliticaDeAluguel {

    private final int valor;

    public AluguelFixo(int valor) {
        this.valor = valor;
    }

    @Override
    public int calcular(Propriedade propriedade, int somaDosDados) {
        return valor;
    }
}
