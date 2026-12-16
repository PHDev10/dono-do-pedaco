package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import java.awt.Component;
import javax.swing.JOptionPane;

/** Implementação dos diálogos com JOptionPane. */
public class DialogosSwing implements DialogosDaPartida {

    private final Component pai;
    private final Confirmacoes confirmacoes = new Confirmacoes();

    public DialogosSwing(Component pai) {
        this.pai = pai;
        new RotulosDosDialogos().aplicar();
    }

    @Override
    public boolean confirmarFalencia(String nomeDoJogador) {
        return confirmar(confirmacoes.falencia(nomeDoJogador));
    }

    @Override
    public boolean confirmarEncerramento() {
        return confirmar(confirmacoes.encerramento());
    }

    @Override
    public boolean confirmarVendaAoBanco(String nomeDaCasa, int valor) {
        return confirmar(confirmacoes.vendaAoBanco(nomeDaCasa, valor));
    }

    /** True só se o usuário escolher confirmar; Enter, Esc e o X não fazem nada de irreversível. */
    private boolean confirmar(Confirmacao confirmacao) {
        return JOptionPane.showOptionDialog(pai, confirmacao.pergunta(), confirmacao.titulo(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, confirmacao.opcoes(),
                confirmacao.opcaoInicial()) == 0;
    }

    @Override
    public FormularioDeTroca abrirTroca(OpcoesDeTroca opcoes) {
        DialogoDeTroca dialogo = new DialogoDeTroca(opcoes);
        return () -> dialogo.mostrar(pai);
    }

    @Override
    public RespostaDaProposta perguntarResposta(PropostaVisao proposta) {
        Object[] opcoes = {"Aceitar", "Recusar", "Decidir depois"};
        int escolha = JOptionPane.showOptionDialog(pai, new PainelDaProposta(proposta),
                "Proposta para " + proposta.destinatario(),
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, opcoes, opcoes[2]);
        return switch (escolha) {
            case 0 -> RespostaDaProposta.ACEITAR;
            case 1 -> RespostaDaProposta.RECUSAR;
            default -> RespostaDaProposta.DEPOIS;
        };
    }

    @Override
    public void mostrarResultado(ResultadoDaPartida resultado) {
        JOptionPane.showMessageDialog(pai, new PainelDeResultado(resultado), "Fim de partida",
                JOptionPane.INFORMATION_MESSAGE);
    }

    @Override
    public void avisarAcaoNaoRealizada(String motivo) {
        JOptionPane.showMessageDialog(pai, motivo, "Ação não realizada", JOptionPane.WARNING_MESSAGE);
    }
}
