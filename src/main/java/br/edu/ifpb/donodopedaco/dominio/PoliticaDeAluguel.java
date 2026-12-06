package br.edu.ifpb.donodopedaco.dominio;

/** Strategy: como o aluguel de uma propriedade e calculado. Novos tipos entram sem alterar as existentes. */
public interface PoliticaDeAluguel {

    int calcular(Propriedade propriedade, int somaDosDados);
}
