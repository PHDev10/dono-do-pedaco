package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import java.util.List;
import java.util.Optional;

/** Perguntas e avisos ao usuário. Separado da janela para a lógica da interface ser testável sem tela. */
public interface DialogosDaPartida {

    boolean confirmarFalencia(String nomeDoJogador);

    /** Vazio se o jogador desistiu. */
    Optional<PedidoDeTroca> perguntarTroca(String proponente, List<String> destinatarios, List<CasaVisao> casas);

    RespostaDaProposta perguntarResposta(PropostaVisao proposta);

    void mostrarResultado(ResultadoDaPartida resultado);

    /** Um comando foi recusado; o motivo vem pronto para mostrar. */
    void avisarAcaoNaoRealizada(String motivo);
}
