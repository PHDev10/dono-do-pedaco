package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.dados.Dados;
import br.edu.ifpb.donodopedaco.dominio.dados.DuplasDoTurno;
import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;
import br.edu.ifpb.donodopedaco.dominio.divida.Divida;
import br.edu.ifpb.donodopedaco.dominio.divida.GestaoDeDividas;
import br.edu.ifpb.donodopedaco.dominio.divida.ProcessoDeFalencia;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.jogador.RegrasDaPrisao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.GerenteDeNegociacao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemDeNegociacao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.Proposta;
import br.edu.ifpb.donodopedaco.dominio.propriedade.GestaoDePatrimonio;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.List;
import java.util.Optional;

/**
 * Coordena o turno: dados, compra, quitacao, falencia e passagem de vez. Patrimonio, negociacao, fases
 * e o contexto da jogada ficam em classes proprias, que a Partida apenas compoe.
 */
public class Partida {

    private final List<Jogador> jogadores;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final ModoDeFim modoDeFim;
    private final EventosDaPartida eventos;
    private final OrdemDosTurnos ordem;
    private final ControleDeFase fase = new ControleDeFase();
    private final DuplasDoTurno duplas = new DuplasDoTurno();
    private final GestaoDeDividas dividas;
    private final RegrasDaPrisao prisao;
    private final ProcessoDeFalencia falencia;
    private final AcoesDePatrimonio acoesDePatrimonio;
    private final AcoesDeNegociacao acoesDeNegociacao;
    private final ServicosDaJogada servicos;

    private Propriedade ofertaPendente;
    private boolean jogadaExtraPendente;
    private DesfechoDaPartida desfecho;

    public Partida(List<Jogador> jogadores, Tabuleiro tabuleiro, Dados dados, Regras regras,
                   ModoDeFim modoDeFim, EventosDaPartida eventos) {
        this.jogadores = List.copyOf(jogadores);
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.modoDeFim = modoDeFim;
        this.eventos = eventos;
        this.ordem = new OrdemDosTurnos(this.jogadores);
        this.dividas = new GestaoDeDividas(eventos);
        this.prisao = new RegrasDaPrisao(tabuleiro, eventos, dividas);
        this.falencia = new ProcessoDeFalencia(dividas, tabuleiro.baralho(), eventos);
        this.acoesDePatrimonio = new AcoesDePatrimonio(new GestaoDePatrimonio(tabuleiro, eventos), fase, ordem);
        this.acoesDeNegociacao = new AcoesDeNegociacao(new GerenteDeNegociacao(eventos), fase, ordem);
        this.servicos = new ServicosDaJogada(tabuleiro, regras, eventos, dividas, prisao, this.jogadores);
    }

    public void lancarDados() {
        fase.exigir("lancarDados", FaseDoTurno.AGUARDANDO_DADOS);
        Jogador jogador = jogadorDaVez();
        ResultadoDosDados resultado = dados.lancar();
        eventos.dadosLancados(jogador, resultado);

        boolean estavaPreso = jogador.preso();
        ofertaPendente = null;
        if (!estavaPreso && duplas.registrar(resultado) >= 3) {
            prisao.enviar(jogador, "Terceira dupla seguida");
            duplas.zerar();
        } else if (jogador.podeAndarCom(resultado, prisao)) {
            JogadaEmAndamento jogada = new JogadaEmAndamento(resultado.soma(), p -> ofertaPendente = p, servicos);
            int origem = jogador.posicao();
            boolean voltaCompleta = jogador.mover(resultado.soma(), tabuleiro.tamanho());
            jogada.chegar(jogador, origem, voltaCompleta);
        }
        // Quem saiu da prisao por dupla nao joga de novo; quem foi preso nesta jogada tambem nao.
        jogadaExtraPendente = !estavaPreso && resultado.dupla() && !jogador.preso();
        definirFaseAposResolucao();
    }

    public void pagarFianca() {
        fase.exigir("pagarFianca", FaseDoTurno.AGUARDANDO_DADOS);
        jogadorDaVez().pagarFianca(prisao);
    }

    public void usarCartaDeSaida() {
        fase.exigir("usarCartaDeSaida", FaseDoTurno.AGUARDANDO_DADOS);
        jogadorDaVez().usarCartaDeSaida(prisao);
    }

    // --- consultas de prisao e divida: mesma regra do comando, sem lancar excecao ---

    public boolean podePagarFianca() {
        return fase.atual() == FaseDoTurno.AGUARDANDO_DADOS && jogadorDaVez().podePagarFianca();
    }

    public boolean podeUsarCartaDeSaida() {
        return fase.atual() == FaseDoTurno.AGUARDANDO_DADOS && jogadorDaVez().podeUsarCartaDeSaida();
    }

    public boolean podeQuitarDivida() {
        return fase.atual() == FaseDoTurno.AGUARDANDO_QUITACAO && dividas.podeQuitarAtual();
    }

    public void comprarPropriedade() {
        fase.exigir("comprarPropriedade", FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        Jogador jogador = jogadorDaVez();
        Propriedade propriedade = ofertaPendente;
        propriedade.comprarPor(jogador);
        ofertaPendente = null;
        fase.definir(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        eventos.propriedadeComprada(jogador, propriedade);
        eventos.saldoAlterado(jogador);
    }

    public void recusarCompra() {
        fase.exigir("recusarCompra", FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        Propriedade propriedade = ofertaPendente;
        ofertaPendente = null;
        fase.definir(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        eventos.compraRecusada(jogadorDaVez(), propriedade);
    }

    public void quitarDivida() {
        fase.exigir("quitarDivida", FaseDoTurno.AGUARDANDO_QUITACAO);
        dividas.quitarAtual();
        definirFaseAposResolucao();
    }

    /** Unica forma de falir: com uma divida que o jogador nao consegue pagar. O turno acaba na hora. */
    public void declararFalencia() {
        fase.exigir("declararFalencia", FaseDoTurno.AGUARDANDO_QUITACAO);
        falencia.declarar(jogadorDaVez(), ordem.rodadaAtual());
        acoesDeNegociacao.cancelarSeEnvolve(jogadorDaVez(), "Jogador faliu");
        ofertaPendente = null;
        jogadaExtraPendente = false;
        if (!partidaTerminou(true)) {
            passarAVez();
        }
    }

    public void encerrarTurno() {
        fase.exigir("encerrarTurno", FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        if (jogadaExtraPendente) {
            jogadaExtraPendente = false;
            fase.definir(FaseDoTurno.AGUARDANDO_DADOS);
            eventos.jogadaExtra(jogadorDaVez());
            return;
        }
        passarAVez();
    }

    // --- negociacao e patrimonio: delegados as acoes, que conhecem a fase e o jogador da vez ---

    public void proporTroca(Jogador destinatario, List<ItemDeNegociacao> oferece, List<ItemDeNegociacao> pede) {
        acoesDeNegociacao.propor(destinatario, oferece, pede);
    }

    public void aceitarProposta(String nomeDoDestinatario) {
        acoesDeNegociacao.aceitar(nomeDoDestinatario);
    }

    public void recusarProposta(String nomeDoDestinatario) {
        acoesDeNegociacao.recusar(nomeDoDestinatario);
    }

    public void cancelarProposta() {
        acoesDeNegociacao.cancelar();
    }

    public boolean podeNegociar() {
        return fase.podeNegociar();
    }

    public Optional<Proposta> propostaPendente() {
        return acoesDeNegociacao.pendente();
    }

    public void construir(int indiceDaCasa) {
        acoesDePatrimonio.construir(indiceDaCasa);
    }

    public void venderMelhoria(int indiceDaCasa) {
        acoesDePatrimonio.venderMelhoria(indiceDaCasa);
    }

    public void venderAoBanco(int indiceDaCasa) {
        acoesDePatrimonio.venderAoBanco(indiceDaCasa);
    }

    public boolean podeConstruir(int indiceDaCasa) {
        return acoesDePatrimonio.podeConstruir(indiceDaCasa);
    }

    public boolean podeVenderMelhoria(int indiceDaCasa) {
        return acoesDePatrimonio.podeVenderMelhoria(indiceDaCasa);
    }

    public boolean podeVenderAoBanco(int indiceDaCasa) {
        return acoesDePatrimonio.podeVenderAoBanco(indiceDaCasa);
    }

    public int valorDeVendaAoBanco(int indiceDaCasa) {
        return acoesDePatrimonio.valorDeVendaAoBanco(indiceDaCasa);
    }

    // --- consultas ---

    public Jogador jogadorDaVez() {
        return ordem.atual();
    }

    public FaseDoTurno fase() {
        return fase.atual();
    }

    public Optional<Divida> dividaPendente() {
        return dividas.pendente();
    }

    /** Rodada em andamento; depois do fim, a quantidade de rodadas jogadas. */
    public int rodadaAtual() {
        return desfecho != null ? desfecho.rodadasJogadas() : ordem.rodadaAtual();
    }

    /** Vazio enquanto a partida nao terminou. */
    public Optional<DesfechoDaPartida> desfecho() {
        return Optional.ofNullable(desfecho);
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

    /** Depois que a casa foi resolvida: ha divida a quitar, compra a decidir ou so resta encerrar o turno. */
    private void definirFaseAposResolucao() {
        if (dividas.haPendencia()) {
            fase.definir(FaseDoTurno.AGUARDANDO_QUITACAO);
        } else if (ofertaPendente != null) {
            fase.definir(FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
            eventos.ofertaDeCompra(jogadorDaVez(), ofertaPendente);
        } else {
            fase.definir(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        }
    }

    private void passarAVez() {
        duplas.zerar();
        boolean rodadaFechada = ordem.avancar();
        if (partidaTerminou(!rodadaFechada)) {
            return;
        }
        fase.definir(FaseDoTurno.AGUARDANDO_DADOS);
        eventos.mudancaDeVez(jogadorDaVez());
    }

    /** O modo de fim decide (polimorfismo); a Partida so aplica o resultado. */
    private boolean partidaTerminou(boolean rodadaEmAndamento) {
        Optional<DesfechoDaPartida> fim = modoDeFim.avaliar(
                new SituacaoDaPartida(jogadores, ordem.rodadasCompletas(), rodadaEmAndamento));
        fim.ifPresent(d -> {
            desfecho = d;
            fase.definir(FaseDoTurno.FIM_DE_PARTIDA);
            ofertaPendente = null;
            eventos.fimDePartida(d);
        });
        return fim.isPresent();
    }
}
