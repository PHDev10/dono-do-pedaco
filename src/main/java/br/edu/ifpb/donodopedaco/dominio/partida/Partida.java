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

/** Maquina de estados do turno: aplica a jogada, encadeia as casas e emite eventos. */
public class Partida {

    private final List<Jogador> jogadores;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final Regras regras;
    private final ModoDeFim modoDeFim;
    private final EventosDaPartida eventos;
    private final OrdemDosTurnos ordem;
    private final DuplasDoTurno duplas = new DuplasDoTurno();
    private final GestaoDeDividas dividas;
    private final RegrasDaPrisao prisao;
    private final GestaoDePatrimonio patrimonio;
    private final ProcessoDeFalencia falencia;
    private final GerenteDeNegociacao negociacao;

    private FaseDoTurno fase = FaseDoTurno.AGUARDANDO_DADOS;
    private Propriedade ofertaPendente;
    private boolean jogadaExtraPendente;
    private DesfechoDaPartida desfecho;
    private FaseDoTurno faseAntesDaProposta;

    public Partida(List<Jogador> jogadores, Tabuleiro tabuleiro, Dados dados, Regras regras,
                   ModoDeFim modoDeFim, EventosDaPartida eventos) {
        this.jogadores = List.copyOf(jogadores);
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.regras = regras;
        this.modoDeFim = modoDeFim;
        this.eventos = eventos;
        this.ordem = new OrdemDosTurnos(this.jogadores);
        this.dividas = new GestaoDeDividas(eventos);
        this.prisao = new RegrasDaPrisao(tabuleiro, eventos, dividas);
        this.patrimonio = new GestaoDePatrimonio(tabuleiro, eventos);
        this.falencia = new ProcessoDeFalencia(dividas, tabuleiro.baralho(), eventos);
        this.negociacao = new GerenteDeNegociacao(eventos);
    }

    public void lancarDados() {
        exigirFase("lancarDados", FaseDoTurno.AGUARDANDO_DADOS);
        Jogador jogador = jogadorDaVez();
        ResultadoDosDados resultado = dados.lancar();
        eventos.dadosLancados(jogador, resultado);

        boolean estavaPreso = jogador.preso();
        ofertaPendente = null;
        if (!estavaPreso && duplas.registrar(resultado) >= 3) {
            prisao.enviar(jogador, "Terceira dupla seguida");
            duplas.zerar();
        } else if (jogador.podeAndarCom(resultado, prisao)) {
            JogadaEmAndamento jogada = new JogadaEmAndamento(resultado.soma());
            int origem = jogador.posicao();
            boolean voltaCompleta = jogador.mover(resultado.soma(), tabuleiro.tamanho());
            chegarEm(jogador, origem, voltaCompleta, jogada);
        }
        // Quem saiu da prisao por dupla nao joga de novo; quem foi preso nesta jogada tambem nao.
        jogadaExtraPendente = !estavaPreso && resultado.dupla() && !jogador.preso();
        definirFaseAposResolucao();
    }

    public void pagarFianca() {
        exigirFase("pagarFianca", FaseDoTurno.AGUARDANDO_DADOS);
        jogadorDaVez().pagarFianca(prisao);
    }

    public void usarCartaDeSaida() {
        exigirFase("usarCartaDeSaida", FaseDoTurno.AGUARDANDO_DADOS);
        jogadorDaVez().usarCartaDeSaida(prisao);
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

    public void quitarDivida() {
        exigirFase("quitarDivida", FaseDoTurno.AGUARDANDO_QUITACAO);
        dividas.quitarAtual();
        definirFaseAposResolucao();
    }

    /** Unica forma de falir: com uma divida que o jogador nao consegue pagar. O turno acaba na hora. */
    public void declararFalencia() {
        exigirFase("declararFalencia", FaseDoTurno.AGUARDANDO_QUITACAO);
        falencia.declarar(jogadorDaVez(), ordem.rodadaAtual());
        negociacao.cancelarSeEnvolve(jogadorDaVez(), "Jogador faliu");
        ofertaPendente = null;
        jogadaExtraPendente = false;
        if (!partidaTerminou(true)) {
            passarAVez();
        }
    }

    public void encerrarTurno() {
        exigirFase("encerrarTurno", FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        if (jogadaExtraPendente) {
            jogadaExtraPendente = false;
            fase = FaseDoTurno.AGUARDANDO_DADOS;
            eventos.jogadaExtra(jogadorDaVez());
            return;
        }
        passarAVez();
    }

    /** Negociar vale antes dos dados, depois da jogada e tambem com divida pendente (para vender a outro jogador). */
    public void proporTroca(Jogador destinatario, List<ItemDeNegociacao> oferece, List<ItemDeNegociacao> pede) {
        if (fase == FaseDoTurno.FIM_DE_PARTIDA) {
            throw new ComandoForaDeFaseException("proporTroca", fase);
        }
        if (!podeNegociar()) {
            throw new AcaoNaoPermitidaException("A acao 'proporTroca' nao e permitida na fase " + fase);
        }
        negociacao.propor(jogadorDaVez(), destinatario, oferece, pede);
        faseAntesDaProposta = fase;
        fase = FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA;
    }

    public void aceitarProposta(String nomeDoDestinatario) {
        responder("aceitarProposta", nomeDoDestinatario, negociacao::aceitar);
    }

    public void recusarProposta(String nomeDoDestinatario) {
        responder("recusarProposta", nomeDoDestinatario, negociacao::recusar);
    }

    /** Quem cancela e o proponente, que e sempre o jogador da vez. */
    public void cancelarProposta() {
        exigirFase("cancelarProposta", FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);
        try {
            negociacao.cancelar("Cancelada por " + jogadorDaVez().nome());
        } finally {
            fase = faseAntesDaProposta;
        }
    }

    public boolean podeNegociar() {
        return fase == FaseDoTurno.AGUARDANDO_DADOS || fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO
                || fase == FaseDoTurno.AGUARDANDO_QUITACAO;
    }

    public Optional<Proposta> propostaPendente() {
        return negociacao.pendente();
    }

    public void construir(int indiceDaCasa) {
        exigirFaseDeGestao("construir", false);
        patrimonio.construir(jogadorDaVez(), indiceDaCasa);
    }

    public void venderMelhoria(int indiceDaCasa) {
        exigirFaseDeGestao("venderMelhoria", true);
        patrimonio.venderMelhoria(jogadorDaVez(), indiceDaCasa);
    }

    public void venderAoBanco(int indiceDaCasa) {
        exigirFaseDeGestao("venderAoBanco", true);
        patrimonio.venderAoBanco(jogadorDaVez(), indiceDaCasa);
    }

    public boolean podeConstruir(int indiceDaCasa) {
        return emFaseDeGestao(false) && patrimonio.podeConstruir(jogadorDaVez(), indiceDaCasa);
    }

    public boolean podeVenderMelhoria(int indiceDaCasa) {
        return emFaseDeGestao(true) && patrimonio.podeVenderMelhoria(jogadorDaVez(), indiceDaCasa);
    }

    public boolean podeVenderAoBanco(int indiceDaCasa) {
        return emFaseDeGestao(true) && patrimonio.podeVenderAoBanco(jogadorDaVez(), indiceDaCasa);
    }

    public int valorDeVendaAoBanco(int indiceDaCasa) {
        return patrimonio.valorDeVendaAoBanco(jogadorDaVez(), indiceDaCasa);
    }

    public Jogador jogadorDaVez() {
        return ordem.atual();
    }

    public FaseDoTurno fase() {
        return fase;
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
            fase = FaseDoTurno.AGUARDANDO_QUITACAO;
        } else if (ofertaPendente != null) {
            fase = FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA;
            eventos.ofertaDeCompra(jogadorDaVez(), ofertaPendente);
        } else {
            fase = FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;
        }
    }

    private void passarAVez() {
        duplas.zerar();
        boolean rodadaFechada = ordem.avancar();
        if (partidaTerminou(!rodadaFechada)) {
            return;
        }
        fase = FaseDoTurno.AGUARDANDO_DADOS;
        eventos.mudancaDeVez(jogadorDaVez());
    }

    /** O modo de fim decide (polimorfismo); a Partida so aplica o resultado. */
    private boolean partidaTerminou(boolean rodadaEmAndamento) {
        Optional<DesfechoDaPartida> fim = modoDeFim.avaliar(
                new SituacaoDaPartida(jogadores, ordem.rodadasCompletas(), rodadaEmAndamento));
        fim.ifPresent(d -> {
            desfecho = d;
            fase = FaseDoTurno.FIM_DE_PARTIDA;
            ofertaPendente = null;
            eventos.fimDePartida(d);
        });
        return fim.isPresent();
    }

    /** Depois de qualquer deslocamento: avisa, paga o bonus de volta e aplica a casa de chegada. */
    private void chegarEm(Jogador jogador, int origem, boolean voltaCompleta, ContextoDaJogada contexto) {
        eventos.jogadorMovido(jogador, origem, jogador.posicao());
        if (voltaCompleta) {
            jogador.receber(regras.bonusDeVolta());
            eventos.voltaCompleta(jogador, regras.bonusDeVolta());
            eventos.saldoAlterado(jogador);
        }
        tabuleiro.casaEm(jogador.posicao()).aoParar(jogador, contexto);
    }

    private boolean emFaseDeGestao(boolean permiteQuitacao) {
        return fase == FaseDoTurno.AGUARDANDO_DADOS || fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO
                || (permiteQuitacao && fase == FaseDoTurno.AGUARDANDO_QUITACAO);
    }

    private void exigirFaseDeGestao(String acao, boolean permiteQuitacao) {
        if (fase == FaseDoTurno.FIM_DE_PARTIDA) {
            throw new ComandoForaDeFaseException(acao, fase);
        }
        if (!emFaseDeGestao(permiteQuitacao)) {
            throw new AcaoNaoPermitidaException("A acao '" + acao + "' nao e permitida na fase " + fase
                    + " (so em " + FaseDoTurno.AGUARDANDO_DADOS + ", " + FaseDoTurno.AGUARDANDO_FIM_DO_TURNO
                    + (permiteQuitacao ? " e " + FaseDoTurno.AGUARDANDO_QUITACAO : "") + ")");
        }
    }

    private void responder(String comando, String nomeDoDestinatario, Runnable resposta) {
        exigirFase(comando, FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);
        Jogador destinatario = negociacao.pendente().orElseThrow().destinatario();
        if (!destinatario.nome().equals(nomeDoDestinatario)) {
            throw new AcaoNaoPermitidaException("Somente " + destinatario.nome() + " pode responder a proposta");
        }
        try {
            resposta.run();
        } finally {
            fase = faseAntesDaProposta;
        }
    }

    private void exigirFase(String comando, FaseDoTurno esperada) {
        if (fase != esperada) {
            throw new ComandoForaDeFaseException(comando, fase, esperada);
        }
    }

    /** Contexto entregue as casas e cartas, valido apenas para uma jogada. */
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
        }

        @Override
        public void impostoPago(Jogador jogador, int valor) {
            eventos.impostoPago(jogador, valor);
        }

        @Override
        public void pagarAoJogador(Jogador devedor, Jogador credor, int valor, Runnable aoPagar) {
            dividas.pagarAoJogador(devedor, credor, valor, aoPagar);
        }

        @Override
        public void pagarAoBanco(Jogador devedor, int valor, Runnable aoPagar) {
            dividas.pagarAoBanco(devedor, valor, aoPagar);
        }

        @Override
        public void saldoAlterado(Jogador jogador) {
            eventos.saldoAlterado(jogador);
        }

        @Override
        public void cartaSacada(Jogador jogador, String texto) {
            eventos.cartaSacada(jogador, texto);
        }

        @Override
        public void enviarParaPrisao(Jogador jogador, String motivo) {
            prisao.enviar(jogador, motivo);
        }

        @Override
        public void avancarAte(Jogador jogador, int destino) {
            int origem = jogador.posicao();
            jogador.irPara(destino);
            chegarEm(jogador, origem, destino < origem, this);
        }

        @Override
        public void recuar(Jogador jogador, int casas) {
            int origem = jogador.posicao();
            jogador.irPara(Math.floorMod(origem - casas, tabuleiro.tamanho()));
            chegarEm(jogador, origem, false, this);
        }

        @Override
        public List<Jogador> outrosJogadores(Jogador jogador) {
            return jogadores.stream().filter(j -> j != jogador && !j.falido()).toList();
        }
    }
}
