package br.edu.ifpb.donodopedaco.controle.observador;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ConversorDeVisoes;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.negociacao.Proposta;
import br.edu.ifpb.donodopedaco.dominio.partida.DesfechoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/** Recebe eventos do dominio, converte em visoes e notifica os ouvintes registrados. */
public class DifusorDeEventos implements EventosDaPartida {

    private final List<OuvinteDaPartida> ouvintes = new ArrayList<>();
    private final ConversorDeVisoes conversor;

    public DifusorDeEventos(ConversorDeVisoes conversor) {
        this.conversor = conversor;
    }

    public void adicionar(OuvinteDaPartida ouvinte) {
        ouvintes.add(ouvinte);
    }

    public void remover(OuvinteDaPartida ouvinte) {
        ouvintes.remove(ouvinte);
    }

    private void notificar(Consumer<OuvinteDaPartida> aviso) {
        for (OuvinteDaPartida ouvinte : new ArrayList<>(ouvintes)) {
            aviso.accept(ouvinte);
        }
    }

    @Override
    public void dadosLancados(Jogador jogador, ResultadoDosDados resultado) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.dadosLancados(visao, resultado.primeiro(), resultado.segundo()));
    }

    @Override
    public void jogadorMovido(Jogador jogador, int origem, int destino) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.jogadorMovido(visao, origem, destino));
    }

    @Override
    public void saldoAlterado(Jogador jogador) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.saldoAlterado(visao));
    }

    @Override
    public void ofertaDeCompra(Jogador jogador, Propriedade propriedade) {
        JogadorVisao visao = conversor.jogador(jogador);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.ofertaDeCompra(visao, casa));
    }

    @Override
    public void propriedadeComprada(Jogador jogador, Propriedade propriedade) {
        JogadorVisao visao = conversor.jogador(jogador);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.propriedadeComprada(visao, casa));
    }

    @Override
    public void compraRecusada(Jogador jogador, Propriedade propriedade) {
        JogadorVisao visao = conversor.jogador(jogador);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.compraRecusada(visao, casa));
    }

    @Override
    public void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
        JogadorVisao visaoPagador = conversor.jogador(pagador);
        JogadorVisao visaoDono = conversor.jogador(dono);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.aluguelPago(visaoPagador, visaoDono, casa, valor));
    }

    @Override
    public void impostoPago(Jogador jogador, int valor) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.impostoPago(visao, valor));
    }

    @Override
    public void voltaCompleta(Jogador jogador, int bonus) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.voltaCompleta(visao, bonus));
    }

    @Override
    public void mudancaDeVez(Jogador novoJogadorDaVez) {
        JogadorVisao visao = conversor.jogador(novoJogadorDaVez);
        notificar(o -> o.mudancaDeVez(visao));
    }

    @Override
    public void jogadorPreso(Jogador jogador, String motivo) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.jogadorPreso(visao, motivo));
    }

    @Override
    public void jogadorLiberto(Jogador jogador, String motivo) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.jogadorLiberto(visao, motivo));
    }

    @Override
    public void cartaSacada(Jogador jogador, String texto) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.cartaSacada(visao, texto));
    }

    @Override
    public void jogadaExtra(Jogador jogador) {
        JogadorVisao visao = conversor.jogador(jogador);
        notificar(o -> o.jogadaExtra(visao));
    }

    @Override
    public void melhoriaConstruida(Jogador jogador, Propriedade propriedade, int nivel) {
        JogadorVisao visao = conversor.jogador(jogador);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.melhoriaConstruida(visao, casa, nivel));
    }

    @Override
    public void melhoriaVendida(Jogador jogador, Propriedade propriedade, int nivel) {
        JogadorVisao visao = conversor.jogador(jogador);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.melhoriaVendida(visao, casa, nivel));
    }

    @Override
    public void propriedadeVendidaAoBanco(Jogador jogador, Propriedade propriedade, int valor) {
        JogadorVisao visao = conversor.jogador(jogador);
        CasaVisao casa = conversor.casa(propriedade);
        notificar(o -> o.propriedadeVendidaAoBanco(visao, casa, valor));
    }

    @Override
    public void dividaPendente(Jogador devedor, Optional<Jogador> credor, int valor) {
        JogadorVisao visao = conversor.jogador(devedor);
        String nomeDoCredor = conversor.nomeDoCredor(credor);
        notificar(o -> o.dividaPendente(visao, nomeDoCredor, valor));
    }

    @Override
    public void dividaQuitada(Jogador devedor, int valor) {
        JogadorVisao visao = conversor.jogador(devedor);
        notificar(o -> o.dividaQuitada(visao, valor));
    }

    @Override
    public void jogadorFalido(Jogador jogador, Optional<Jogador> credor) {
        JogadorVisao visao = conversor.jogador(jogador);
        String nomeDoCredor = conversor.nomeDoCredor(credor);
        notificar(o -> o.jogadorFalido(visao, nomeDoCredor));
    }

    @Override
    public void propostaFeita(Proposta proposta) {
        PropostaVisao visao = conversor.proposta(proposta);
        notificar(o -> o.propostaFeita(visao));
    }

    @Override
    public void propostaAceita(Proposta proposta) {
        PropostaVisao visao = conversor.proposta(proposta);
        notificar(o -> o.propostaAceita(visao));
    }

    @Override
    public void propostaRecusada(Proposta proposta) {
        PropostaVisao visao = conversor.proposta(proposta);
        notificar(o -> o.propostaRecusada(visao));
    }

    @Override
    public void propostaCancelada(Proposta proposta, String motivo) {
        PropostaVisao visao = conversor.proposta(proposta);
        notificar(o -> o.propostaCancelada(visao, motivo));
    }

    @Override
    public void fimDePartida(DesfechoDaPartida desfecho) {
        List<JogadorVisao> vencedores = desfecho.vencedores().stream().map(conversor::jogador).toList();
        ResultadoDaPartida resultado = conversor.resultado(desfecho);
        notificar(o -> {
            o.fimDePartida(vencedores);
            o.fimDePartida(resultado);
        });
    }
}
