package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;

class CasaSorteOuReves extends Casa {

    private final Baralho baralho;

    public CasaSorteOuReves(int indice, String nome, Baralho baralho) {
        super(indice, nome);
        this.baralho = baralho;
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.SORTE_OU_REVES;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        Carta carta = baralho.sacar();
        contexto.cartaSacada(jogador, carta.texto());
        carta.aplicar(jogador, contexto);
        if (!carta.ficaComJogador()) {
            baralho.devolver(carta);
        }
    }
}
