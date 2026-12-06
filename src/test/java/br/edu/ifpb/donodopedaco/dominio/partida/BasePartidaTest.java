package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.carta.CartaReceber;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.negociacao.Proposta;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Monta uma Partida de Ana e Bruno (e Carla, se pedido) com dados e baralho deterministicos. */
public abstract class BasePartidaTest {

    protected final List<String> eventos = new ArrayList<>();
    protected Jogador ana;
    protected Jogador bruno;
    protected Jogador carla;
    protected Tabuleiro tabuleiro;
    protected Partida partida;

    protected void iniciar(List<Carta> cartas, int... dados) {
        montar(new ModoSemLimite(), 2, cartas, dados);
    }

    protected void iniciar(int... dados) {
        iniciar(List.of(new CartaReceber("neutra", 1)), dados);
    }

    protected void iniciarEmTres(List<Carta> cartas, int... dados) {
        montar(new ModoSemLimite(), 3, cartas, dados);
    }

    protected void iniciarComModo(ModoDeFim modo, int quantidade, int... dados) {
        montar(modo, quantidade, List.of(new CartaReceber("neutra", 1)), dados);
    }

    private void montar(ModoDeFim modo, int quantidade, List<Carta> cartas, int[] dados) {
        ana = new Jogador("Ana", "Chapeu", 1500);
        bruno = new Jogador("Bruno", "Carro", 1500);
        carla = new Jogador("Carla", "Cao", 1500);
        List<Jogador> jogadores = quantidade == 3 ? List.of(ana, bruno, carla) : List.of(ana, bruno);
        tabuleiro = new Tabuleiro(new Baralho(cartas, new SemEmbaralhar()));
        partida = new Partida(jogadores, tabuleiro, new DadosDeterministicos(dados),
                new Regras(1500, 200), modo, new Registro());
    }

    /** Resolve a casa onde o jogador parou (recusa compra) e encerra o turno. */
    protected void resolverEEncerrar() {
        if (partida.fase() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
            partida.recusarCompra();
        }
        partida.encerrarTurno();
    }

    /** Deixa o jogador com exatamente esse saldo (so para montar cenarios). */
    protected void ficarComSaldo(Jogador jogador, int saldo) {
        jogador.pagar(jogador.saldo() - saldo);
    }

    protected Propriedade propriedadeEm(int indice) {
        return tabuleiro.propriedadeEm(indice).orElseThrow();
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
        public void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
            eventos.add("aluguel:" + pagador.nome() + ">" + dono.nome() + ":" + valor);
        }

        @Override
        public void impostoPago(Jogador jogador, int valor) {
            eventos.add("imposto:" + jogador.nome() + ":" + valor);
        }

        @Override
        public void dividaPendente(Jogador devedor, Optional<Jogador> credor, int valor) {
            eventos.add("divida:" + devedor.nome() + ">" + credor.map(Jogador::nome).orElse("Banco") + ":" + valor);
        }

        @Override
        public void dividaQuitada(Jogador devedor, int valor) {
            eventos.add("quitada:" + devedor.nome() + ":" + valor);
        }

        @Override
        public void jogadorFalido(Jogador jogador, Optional<Jogador> credor) {
            eventos.add("falido:" + jogador.nome() + ">" + credor.map(Jogador::nome).orElse("Banco"));
        }

        @Override
        public void fimDePartida(DesfechoDaPartida desfecho) {
            eventos.add("fim:" + desfecho.motivo());
        }

        @Override
        public void propostaFeita(Proposta proposta) {
            eventos.add("proposta:" + proposta.proponente().nome() + ">" + proposta.destinatario().nome());
        }

        @Override
        public void propostaAceita(Proposta proposta) {
            eventos.add("propostaAceita:" + proposta.destinatario().nome());
        }

        @Override
        public void propostaRecusada(Proposta proposta) {
            eventos.add("propostaRecusada:" + proposta.destinatario().nome());
        }

        @Override
        public void propostaCancelada(Proposta proposta, String motivo) {
            eventos.add("propostaCancelada:" + motivo);
        }

        @Override
        public void mudancaDeVez(Jogador novoJogadorDaVez) {
            eventos.add("vez:" + novoJogadorDaVez.nome());
        }
    }
}
