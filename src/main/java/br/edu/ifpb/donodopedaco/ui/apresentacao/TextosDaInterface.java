package br.edu.ifpb.donodopedaco.ui.apresentacao;

import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.Optional;

/**
 * Textos que o usuário vê: nomes legíveis dos enums, plural e concordância. Sem Swing.
 * Os {@code switch} não têm {@code default} para o compilador avisar quando surgir um valor novo.
 */
public class TextosDaInterface {

    private static final String BANCO = "Banco";
    private static final String NOME_DO_JOGO = "Dono do Pedaço";

    public String fase(FaseDoTurno fase) {
        return switch (fase) {
            case AGUARDANDO_DADOS -> "Aguardando lançamento dos dados";
            case AGUARDANDO_DECISAO_DE_COMPRA -> "Decisão de compra";
            case AGUARDANDO_FIM_DO_TURNO -> "Aguardando fim do turno";
            case AGUARDANDO_QUITACAO -> "Aguardando quitação da dívida";
            case AGUARDANDO_RESPOSTA_DE_PROPOSTA -> "Aguardando resposta da proposta";
            case FIM_DE_PARTIDA -> "Fim de partida";
        };
    }

    public String tipo(TipoDeCasa tipo) {
        return switch (tipo) {
            case INICIO -> "Início";
            case PRISAO -> "Prisão";
            case DESCANSO -> "Descanso";
            case VA_PARA_PRISAO -> "Vá para a Prisão";
            case SORTE_OU_REVES -> "Sorte ou Revés";
            case IMPOSTO -> "Imposto";
            case TERRENO -> "Terreno";
            case ESTABELECIMENTO_COMERCIAL -> "Estabelecimento";
            case EMPRESA -> "Empresa";
        };
    }

    public String cabecalho(int rodada, String jogadorDaVez, FaseDoTurno fase) {
        if (fase == FaseDoTurno.FIM_DE_PARTIDA) {
            return "Fim de partida – " + quantidade(rodada, "rodada jogada", "rodadas jogadas");
        }
        return "Rodada " + rodada + " – vez de " + jogadorDaVez + " – " + fase(fase);
    }

    public String tituloDaJanela(FaseDoTurno fase) {
        return fase == FaseDoTurno.FIM_DE_PARTIDA ? NOME_DO_JOGO + " – fim de partida" : NOME_DO_JOGO;
    }

    // --- dicas dos botões: dizem quando cada um funciona, inclusive quando está desabilitado ---

    public String dicaDeConstruir() {
        return "Selecione um terreno seu; é preciso ter o grupo de cor completo e saldo suficiente.";
    }

    public String dicaDeVenderMelhoria() {
        return "Selecione um terreno seu com casas ou hotel; venda primeiro no de maior nível do grupo.";
    }

    public String dicaDeVenderAoBanco() {
        return "Selecione uma propriedade sua, sem melhorias no grupo de cor; o Banco paga metade do preço.";
    }

    public String dicaDeQuitarDivida() {
        return "Funciona quando há uma dívida pendente e o seu saldo cobre o valor.";
    }

    public String dicaDePagarFianca() {
        return "Funciona se você está preso, antes de lançar os dados, com pelo menos R$ 50.";
    }

    public String dicaDeUsarCarta() {
        return "Funciona se você está preso, antes de lançar os dados, e tem uma carta de Saída livre.";
    }

    /** "ao Banco" ou "a Fulano". */
    public String aoCredor(String credor) {
        return BANCO.equals(credor) ? "ao Banco" : "a " + credor;
    }

    /** "para o Banco" ou "para Fulano". */
    public String paraOCredor(String credor) {
        return BANCO.equals(credor) ? "para o Banco" : "para " + credor;
    }

    public String quantidade(int quantidade, String singular, String plural) {
        return quantidade + " " + (quantidade == 1 ? singular : plural);
    }

    /** Nível de melhoria por extenso; 5 é o hotel. Vazio sem melhorias. */
    public String melhoria(int nivel) {
        if (nivel <= 0) {
            return "";
        }
        return nivel >= 5 ? "hotel" : quantidade(nivel, "casa", "casas");
    }

    /** Texto da dívida pendente, com a dica de venda enquanto nada está selecionado. */
    public String situacaoDaDivida(Optional<DividaVisao> divida, FaseDoTurno fase, boolean temSelecao) {
        String texto = divida
                .map(d -> "Dívida: " + d.devedor() + " deve R$ " + d.valor() + " " + aoCredor(d.credor()))
                .orElse("Sem dívidas pendentes");
        if (fase == FaseDoTurno.AGUARDANDO_QUITACAO && !temSelecao) {
            return texto + ". Para vender, selecione uma propriedade na lista ou no tabuleiro.";
        }
        return texto;
    }
}
