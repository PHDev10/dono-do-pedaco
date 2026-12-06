package br.edu.ifpb.donodopedaco.dominio;

import java.util.List;

/** Maquina de estados do turno: aplica a jogada, encadeia as casas e emite eventos. */
public class Partida {

    private final List<Jogador> jogadores;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final Regras regras;
    private final ModoDeFim modoDeFim;
    private final EventosDaPartida eventos;

    private int indiceDaVez;
    private FaseDoTurno fase = FaseDoTurno.AGUARDANDO_DADOS;
    private Propriedade ofertaPendente;

    public Partida(List<Jogador> jogadores, Tabuleiro tabuleiro, Dados dados, Regras regras,
                   ModoDeFim modoDeFim, EventosDaPartida eventos) {
        this.jogadores = List.copyOf(jogadores);
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.regras = regras;
        this.modoDeFim = modoDeFim;
        this.eventos = eventos;
    }

    public void lancarDados() {
        exigirFase("lancarDados", FaseDoTurno.AGUARDANDO_DADOS);
        Jogador jogador = jogadorDaVez();
        ResultadoDosDados resultado = dados.lancar();
        eventos.dadosLancados(jogador, resultado);

        int origem = jogador.posicao();
        boolean completouVolta = jogador.mover(resultado.soma(), tabuleiro.tamanho());
        eventos.jogadorMovido(jogador, origem, jogador.posicao());
        if (completouVolta) {
            jogador.receber(regras.bonusDeVolta());
            eventos.voltaCompleta(jogador, regras.bonusDeVolta());
            eventos.saldoAlterado(jogador);
        }

        ofertaPendente = null;
        tabuleiro.casaEm(jogador.posicao()).aoParar(jogador, new JogadaEmAndamento(resultado.soma()));

        if (ofertaPendente == null) {
            fase = FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;
        } else {
            fase = FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA;
            eventos.ofertaDeCompra(jogador, ofertaPendente);
        }
    }

    public void comprarPropriedade() {
        exigirFase("comprarPropriedade", FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        Jogador jogador = jogadorDaVez();
        Propriedade propriedade = ofertaPendente;
        propriedade.comprarPor(jogador);
        ofertaPendente = null;
        fase = FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;
        eventos.propriedadeComprada(jogador, propriedade);
        eventos.saldoAlterado(jogador);
    }

    public void recusarCompra() {
        exigirFase("recusarCompra", FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        Propriedade propriedade = ofertaPendente;
        ofertaPendente = null;
        fase = FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;
        eventos.compraRecusada(jogadorDaVez(), propriedade);
    }

    public void encerrarTurno() {
        exigirFase("encerrarTurno", FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        do {
            indiceDaVez = (indiceDaVez + 1) % jogadores.size();
        } while (jogadorDaVez().falido());
        fase = FaseDoTurno.AGUARDANDO_DADOS;
        eventos.mudancaDeVez(jogadorDaVez());
    }

    public Jogador jogadorDaVez() {
        return jogadores.get(indiceDaVez);
    }

    public FaseDoTurno fase() {
        return fase;
    }

    public List<Jogador> jogadores() {
        return jogadores;
    }

    public Tabuleiro tabuleiro() {
        return tabuleiro;
    }

    public ModoDeFim modoDeFim() {
        return modoDeFim;
    }

    private void exigirFase(String comando, FaseDoTurno esperada) {
        if (fase != esperada) {
            throw new ComandoForaDeFaseException(comando, fase, esperada);
        }
    }

    /** Contexto entregue a casa onde o jogador parou, valido apenas para uma jogada. */
    private class JogadaEmAndamento implements ContextoDaJogada {

        private final int somaDosDados;

        JogadaEmAndamento(int somaDosDados) {
            this.somaDosDados = somaDosDados;
        }

        @Override
        public int somaDosDados() {
            return somaDosDados;
        }

        @Override
        public void ofertarCompra(Propriedade propriedade) {
            ofertaPendente = propriedade;
        }

        @Override
        public void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
            eventos.aluguelPago(pagador, dono, propriedade, valor);
            eventos.saldoAlterado(pagador);
            eventos.saldoAlterado(dono);
        }

        @Override
        public void impostoPago(Jogador jogador, int valor) {
            eventos.impostoPago(jogador, valor);
            eventos.saldoAlterado(jogador);
        }
    }
}
