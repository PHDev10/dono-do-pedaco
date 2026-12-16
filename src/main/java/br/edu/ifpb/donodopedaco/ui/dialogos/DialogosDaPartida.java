package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;

/** Perguntas e avisos ao usuário. Separado da janela para a lógica da interface ser testável sem tela. */
public interface DialogosDaPartida {

    boolean confirmarFalencia(String nomeDoJogador);

    /** Fechar a janela com a partida em andamento: true para encerrar, false para continuar. */
    boolean confirmarEncerramento();

    boolean confirmarVendaAoBanco(String nomeDaCasa, int valor);

    /** Cria o formulário de uma nova proposta; perguntar de novo nele mantém o que foi preenchido. */
    FormularioDeTroca abrirTroca(OpcoesDeTroca opcoes);

    RespostaDaProposta perguntarResposta(PropostaVisao proposta);

    void mostrarResultado(ResultadoDaPartida resultado);

    /** Um comando foi recusado; o motivo vem pronto para mostrar. */
    void avisarAcaoNaoRealizada(String motivo);
}
