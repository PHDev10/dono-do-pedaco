package br.edu.ifpb.donodopedaco.controle;

import br.edu.ifpb.donodopedaco.controle.observador.DifusorDeEventos;
import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ConversorDeVisoes;
import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ItemOferecido;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.carta.CartasPadrao;
import br.edu.ifpb.donodopedaco.dominio.carta.Embaralhador;
import br.edu.ifpb.donodopedaco.dominio.carta.EmbaralhadorAleatorio;
import br.edu.ifpb.donodopedaco.dominio.dados.Dados;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosAleatorios;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoDeFim;
import br.edu.ifpb.donodopedaco.dominio.partida.Partida;
import br.edu.ifpb.donodopedaco.dominio.partida.Regras;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * GRASP Controller: unica porta de entrada da interface. Recebe comandos, delega ao dominio
 * e so devolve visoes imutaveis.
 */
public class ControladorDaPartida {

    public static final int MINIMO_DE_JOGADORES = 2;
    public static final int MAXIMO_DE_JOGADORES = 6;
    private static final int SALDO_INICIAL = 1500;
    private static final int BONUS_DE_VOLTA = 200;

    private final Dados dados;
    private final Embaralhador embaralhador;
    private final Regras regras;
    private final ConversorDeVisoes conversor = new ConversorDeVisoes();
    private final DifusorDeEventos difusor = new DifusorDeEventos(conversor);
    private Partida partida;

    public ControladorDaPartida() {
        this(new DadosAleatorios());
    }

    public ControladorDaPartida(Dados dados) {
        this(dados, new EmbaralhadorAleatorio());
    }

    public ControladorDaPartida(Dados dados, Embaralhador embaralhador) {
        this.dados = dados;
        this.embaralhador = embaralhador;
        this.regras = new Regras(SALDO_INICIAL, BONUS_DE_VOLTA);
    }

    public void adicionarOuvinte(OuvinteDaPartida ouvinte) {
        difusor.adicionar(ouvinte);
    }

    public void removerOuvinte(OuvinteDaPartida ouvinte) {
        difusor.remover(ouvinte);
    }

    public void iniciarPartida(List<JogadorInicial> participantes, ModoDeFim modoDeFim) {
        validar(participantes);
        List<Jogador> jogadores = participantes.stream()
                .map(p -> new Jogador(p.nome().trim(), p.personagem(), regras.saldoInicial()))
                .toList();
        Tabuleiro tabuleiro = new Tabuleiro(new Baralho(new CartasPadrao().criar(), embaralhador));
        partida = new Partida(jogadores, tabuleiro, dados, regras, modoDeFim, difusor);
    }

    public void lancarDados() {
        partidaIniciada().lancarDados();
    }

    public void pagarFianca() {
        partidaIniciada().pagarFianca();
    }

    public void usarCartaDeSaida() {
        partidaIniciada().usarCartaDeSaida();
    }

    /** So na fase AGUARDANDO_QUITACAO e se o saldo ja cobre a divida atual. */
    public void quitarDivida() {
        partidaIniciada().quitarDivida();
    }

    /** So na fase AGUARDANDO_QUITACAO: o jogador da vez perde tudo para o credor e sai da partida. */
    public void declararFalencia() {
        partidaIniciada().declararFalencia();
    }

    /**
     * Proposta do jogador da vez. Recusa (AcaoNaoPermitidaException) traz o motivo na mensagem.
     * Depois dela a fase vira AGUARDANDO_RESPOSTA_DE_PROPOSTA.
     */
    public void proporTroca(String destinatario, List<ItemOferecido> oferece, List<ItemOferecido> pede) {
        Partida atual = partidaIniciada();
        Jogador alvo = atual.jogadores().stream()
                .filter(j -> j.nome().equals(destinatario))
                .findFirst()
                .orElseThrow(() -> new AcaoNaoPermitidaException("Jogador desconhecido: " + destinatario));
        ConversorDeItens itens = new ConversorDeItens(atual.tabuleiro());
        atual.proporTroca(alvo, itens.converter(oferece), itens.converter(pede));
    }

    /** So o destinatario pode aceitar; o nome informado e conferido. */
    public void aceitarProposta(String nomeDoDestinatario) {
        partidaIniciada().aceitarProposta(nomeDoDestinatario);
    }

    public void recusarProposta(String nomeDoDestinatario) {
        partidaIniciada().recusarProposta(nomeDoDestinatario);
    }

    /** O proponente (jogador da vez) desiste da proposta pendente. */
    public void cancelarProposta() {
        partidaIniciada().cancelarProposta();
    }

    public Optional<PropostaVisao> propostaPendente() {
        return partidaIniciada().propostaPendente().map(conversor::proposta);
    }

    /** True nas fases em que o jogador da vez pode propor uma troca. */
    public boolean podeNegociar() {
        return partidaIniciada().podeNegociar();
    }

    /** True se pagarFianca() funcionaria agora: jogador da vez preso, antes de lancar e com saldo. */
    public boolean podePagarFianca() {
        return partidaIniciada().podePagarFianca();
    }

    /** True se usarCartaDeSaida() funcionaria agora: jogador da vez preso, antes de lancar e com carta. */
    public boolean podeUsarCartaDeSaida() {
        return partidaIniciada().podeUsarCartaDeSaida();
    }

    /** True se quitarDivida() funcionaria agora: ha divida pendente e o saldo a cobre. */
    public boolean podeQuitarDivida() {
        return partidaIniciada().podeQuitarDivida();
    }

    public void construir(int indiceDaCasa) {
        partidaIniciada().construir(indiceDaCasa);
    }

    public void venderMelhoria(int indiceDaCasa) {
        partidaIniciada().venderMelhoria(indiceDaCasa);
    }

    public void venderAoBanco(int indiceDaCasa) {
        partidaIniciada().venderAoBanco(indiceDaCasa);
    }

    public boolean podeConstruir(int indiceDaCasa) {
        return partidaIniciada().podeConstruir(indiceDaCasa);
    }

    public boolean podeVenderMelhoria(int indiceDaCasa) {
        return partidaIniciada().podeVenderMelhoria(indiceDaCasa);
    }

    public boolean podeVenderAoBanco(int indiceDaCasa) {
        return partidaIniciada().podeVenderAoBanco(indiceDaCasa);
    }

    /** Quanto o banco paga pela casa, se ela for do jogador da vez; 0 caso contrario. */
    public int valorDeVendaAoBanco(int indiceDaCasa) {
        return partidaIniciada().valorDeVendaAoBanco(indiceDaCasa);
    }

    public void comprarPropriedade() {
        partidaIniciada().comprarPropriedade();
    }

    public void recusarCompra() {
        partidaIniciada().recusarCompra();
    }

    public void encerrarTurno() {
        partidaIniciada().encerrarTurno();
    }

    public List<JogadorVisao> jogadores() {
        return partidaIniciada().jogadores().stream().map(conversor::jogador).toList();
    }

    public List<CasaVisao> casas() {
        return partidaIniciada().tabuleiro().casas().stream().map(conversor::casa).toList();
    }

    public JogadorVisao jogadorDaVez() {
        return conversor.jogador(partidaIniciada().jogadorDaVez());
    }

    /** Divida atual do jogador da vez; vazio se nao houver. */
    public Optional<DividaVisao> dividaPendente() {
        return partidaIniciada().dividaPendente().map(conversor::divida);
    }

    /** Rodada em andamento (a partir de 1); depois do fim, quantas rodadas foram jogadas. */
    public int rodadaAtual() {
        return partidaIniciada().rodadaAtual();
    }

    /** Preenchido somente depois do fim da partida. */
    public Optional<ResultadoDaPartida> resultado() {
        return partidaIniciada().desfecho().map(conversor::resultado);
    }

    /** Saldo + preco das propriedades + custo das melhorias do jogador com esse nome. */
    public int patrimonioDe(String nome) {
        return partidaIniciada().jogadores().stream()
                .filter(j -> j.nome().equals(nome))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Jogador desconhecido: " + nome))
                .patrimonio();
    }

    public FaseDoTurno faseAtual() {
        return partidaIniciada().fase();
    }

    private Partida partidaIniciada() {
        if (partida == null) {
            throw new IllegalStateException("A partida ainda não foi iniciada");
        }
        return partida;
    }

    private void validar(List<JogadorInicial> participantes) {
        if (participantes == null || participantes.size() < MINIMO_DE_JOGADORES
                || participantes.size() > MAXIMO_DE_JOGADORES) {
            throw new IllegalArgumentException(
                    "A partida precisa de " + MINIMO_DE_JOGADORES + " a " + MAXIMO_DE_JOGADORES + " jogadores");
        }
        Set<String> nomes = new HashSet<>();
        for (JogadorInicial p : participantes) {
            if (p.nome() == null || p.nome().isBlank()) {
                throw new IllegalArgumentException("Todo jogador precisa de nome");
            }
            if (!nomes.add(p.nome().trim().toLowerCase())) {
                throw new IllegalArgumentException("Nome de jogador repetido: " + p.nome());
            }
        }
    }
}
