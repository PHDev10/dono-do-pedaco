package br.edu.ifpb.donodopedaco.dominio;

public class CartaSaidaLivre extends Carta {

    public CartaSaidaLivre(String texto) {
        super(texto);
    }

    @Override
    public void aplicar(Jogador jogador, ContextoDaJogada contexto) {
        jogador.guardarCartaDeSaida(this);
    }

    @Override
    public boolean ficaComJogador() {
        return true;
    }
}
