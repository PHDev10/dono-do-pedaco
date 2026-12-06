package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.dados.Dados;
import br.edu.ifpb.donodopedaco.dominio.dados.DuplasDoTurno;
import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.jogador.RegrasDaPrisao;
import br.edu.ifpb.donodopedaco.dominio.propriedade.GestaoDePatrimonio;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.List;

/** Maquina de estados do turno: aplica a jogada, encadeia as casas e emite eventos. */
public class Partida {

    private final List<Jogador> jogadores;
    private final Tabuleiro tabuleiro;
    private final Dados dados;
    private final Regras regras;
    private final ModoDeFim modoDeFim;
    private final EventosDaPartida eventos;
    private final RegrasDaPrisao prisao;
    private final DuplasDoTurno duplas = new DuplasDoTurno();
    private final GestaoDePatrimonio patrimonio;

    private int indiceDaVez;
    private FaseDoTurno fase = FaseDoTurno.AGUARDANDO_DADOS;
    private Propriedade ofertaPendente;
    private boolean jogadaExtraPendente;

    public Partida(List<Jogador> jogadores, Tabuleiro tabuleiro, Dados dados, Regras regras,
                   ModoDeFim modoDeFim, EventosDaPartida eventos) {
        this.jogadores = List.copyOf(jogadores);
        this.tabuleiro = tabuleiro;
        this.dados = dados;
        this.regras = regras;
        this.modoDeFim = modoDeFim;
        this.eventos = eventos;
        this.prisao = new RegrasDaPrisao(tabuleiro, eventos);
        this.patrimonio = new GestaoDePatrimonio(tabuleiro, eventos);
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

        if (ofertaPendente == null) {
            fase = FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;
        } else {
            fase = FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA;
            eventos.ofertaDeCompra(jogador, ofertaPendente);
        }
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

    public void encerrarTurno() {
        exigirFase("encerrarTurno", FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        fase = FaseDoTurno.AGUARDANDO_DADOS;
        if (jogadaExtraPendente) {
            jogadaExtraPendente = false;
            eventos.jogadaExtra(jogadorDaVez());
            return;
        }
        duplas.zerar();
        do {
            indiceDaVez = (indiceDaVez + 1) % jogadores.size();
        } while (jogadorDaVez().falido());
        eventos.mudancaDeVez(jogadorDaVez());
    }

    public void construir(int indiceDaCasa) {
        exigirFaseDeGestao("construir");
        patrimonio.construir(jogadorDaVez(), indiceDaCasa);
    }

    public void venderMelhoria(int indiceDaCasa) {
        exigirFaseDeGestao("venderMelhoria");
        patrimonio.venderMelhoria(jogadorDaVez(), indiceDaCasa);
    }

    public void venderAoBanco(int indiceDaCasa) {
        exigirFaseDeGestao("venderAoBanco");
        patrimonio.venderAoBanco(jogadorDaVez(), indiceDaCasa);
    }

    public boolean podeConstruir(int indiceDaCasa) {
        return emFaseDeGestao() && patrimonio.podeConstruir(jogadorDaVez(), indiceDaCasa);
    }

    public boolean podeVenderMelhoria(int indiceDaCasa) {
        return emFaseDeGestao() && patrimonio.podeVenderMelhoria(jogadorDaVez(), indiceDaCasa);
    }

    public boolean podeVenderAoBanco(int indiceDaCasa) {
        return emFaseDeGestao() && patrimonio.podeVenderAoBanco(jogadorDaVez(), indiceDaCasa);
    }

    public int valorDeVendaAoBanco(int indiceDaCasa) {
        return patrimonio.valorDeVendaAoBanco(jogadorDaVez(), indiceDaCasa);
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

    /** Gestao de patrimonio so e permitida antes de lancar os dados ou depois de resolver a jogada. */
    private boolean emFaseDeGestao() {
        return fase == FaseDoTurno.AGUARDANDO_DADOS || fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO;
    }

    private void exigirFaseDeGestao(String acao) {
        if (!emFaseDeGestao()) {
            throw new AcaoNaoPermitidaException("A acao '" + acao + "' so e permitida nas fases "
                    + FaseDoTurno.AGUARDANDO_DADOS + " e " + FaseDoTurno.AGUARDANDO_FIM_DO_TURNO
                    + " (fase atual: " + fase + ")");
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
            eventos.saldoAlterado(pagador);
            eventos.saldoAlterado(dono);
        }

        @Override
        public void impostoPago(Jogador jogador, int valor) {
            eventos.impostoPago(jogador, valor);
            eventos.saldoAlterado(jogador);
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
