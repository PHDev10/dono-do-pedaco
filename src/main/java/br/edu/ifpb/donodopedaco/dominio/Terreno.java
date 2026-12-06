package br.edu.ifpb.donodopedaco.dominio;

public class Terreno extends Propriedade {

    private final String grupo;

    public Terreno(int indice, String nome, String grupo, int preco, int aluguelBase) {
        super(indice, nome, preco, new AluguelFixo(aluguelBase));
        this.grupo = grupo;
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.TERRENO;
    }

    @Override
    public String grupo() {
        return grupo;
    }
}
