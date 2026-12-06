package br.edu.ifpb.donodopedaco.dominio;

public class CasaVaParaPrisao extends Casa {

    public CasaVaParaPrisao(int indice, String nome) {
        super(indice, nome);
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.VA_PARA_PRISAO;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        contexto.enviarParaPrisao(jogador, "Caiu em Vá para a Prisão");
    }
}
