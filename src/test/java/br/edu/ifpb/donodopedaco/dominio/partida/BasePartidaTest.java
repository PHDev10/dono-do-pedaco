package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.carta.CartaReceber;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.ArrayList;
import java.util.List;

/** Monta uma Partida de Ana e Bruno com dados e baralho deterministicos e registra os eventos. */
public abstract class BasePartidaTest {

    protected final List<String> eventos = new ArrayList<>();
    protected Jogador ana;
    protected Jogador bruno;
    protected Tabuleiro tabuleiro;
    protected Partida partida;

    protected void iniciar(List<Carta> cartas, int... dados) {
        ana = new Jogador("Ana", "Chapeu", 1500);
        bruno = new Jogador("Bruno", "Carro", 1500);
        tabuleiro = new Tabuleiro(new Baralho(cartas, new SemEmbaralhar()));
        partida = new Partida(List.of(ana, bruno), tabuleiro, new DadosDeterministicos(dados),
                new Regras(1500, 200), new ModoSemLimite(), new Registro());
    }

    protected void iniciar(int... dados) {
        iniciar(List.of(new CartaReceber("neutra", 1)), dados);
    }

    /** Resolve a casa onde o jogador parou (recusa compra) e encerra o turno. */
    protected void resolverEEncerrar() {
        if (partida.fase() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
            partida.recusarCompra();
        }
        partida.encerrarTurno();
    }

    protected boolean houveEvento(String prefixo) {
        return eventos.stream().anyMatch(e -> e.startsWith(prefixo));
    }

    private class Registro implements EventosDaPartida {

        @Override
        public void jogadorPreso(Jogador jogador, String motivo) {
            eventos.add("preso:" + jogador.nome() + ":" + motivo);
        }

        @Override
        public void jogadorLiberto(Jogador jogador, String motivo) {
            eventos.add("liberto:" + jogador.nome() + ":" + motivo);
        }

        @Override
        public void cartaSacada(Jogador jogador, String texto) {
            eventos.add("carta:" + jogador.nome() + ":" + texto);
        }

        @Override
        public void jogadaExtra(Jogador jogador) {
            eventos.add("extra:" + jogador.nome());
        }

        @Override
        public void melhoriaConstruida(Jogador jogador, Propriedade propriedade, int nivel) {
            eventos.add("construida:" + jogador.nome() + ":" + propriedade.nome() + ":" + nivel);
        }

        @Override
        public void melhoriaVendida(Jogador jogador, Propriedade propriedade, int nivel) {
            eventos.add("melhoriaVendida:" + jogador.nome() + ":" + propriedade.nome() + ":" + nivel);
        }

        @Override
        public void propriedadeVendidaAoBanco(Jogador jogador, Propriedade propriedade, int valor) {
            eventos.add("banco:" + jogador.nome() + ":" + propriedade.nome() + ":" + valor);
        }

        @Override
        public void voltaCompleta(Jogador jogador, int bonus) {
            eventos.add("volta:" + jogador.nome() + ":" + bonus);
        }

        @Override
        public void mudancaDeVez(Jogador novoJogadorDaVez) {
            eventos.add("vez:" + novoJogadorDaVez.nome());
        }
    }
}
