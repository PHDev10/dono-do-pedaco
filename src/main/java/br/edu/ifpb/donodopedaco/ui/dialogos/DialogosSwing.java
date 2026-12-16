package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import java.awt.Component;
import javax.swing.JOptionPane;

/** Implementação dos diálogos com JOptionPane. */
public class DialogosSwing implements DialogosDaPartida {

    private final Component pai;

    public DialogosSwing(Component pai) {
        this.pai = pai;
        new RotulosDosDialogos().aplicar();
    }

    @Override
    public boolean confirmarFalencia(String nomeDoJogador) {
        return JOptionPane.showConfirmDialog(pai,
                nomeDoJogador + " quer mesmo declarar falência? Não dá para desfazer.",
                "Declarar falência", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE)
                == JOptionPane.YES_OPTION;
    }

    @Override
    public FormularioDeTroca abrirTroca(OpcoesDeTroca opcoes) {
        DialogoDeTroca dialogo = new DialogoDeTroca(opcoes);
        return () -> dialogo.mostrar(pai);
    }

    @Override
    public RespostaDaProposta perguntarResposta(PropostaVisao proposta) {
        String texto = proposta.proponente() + " oferece: " + String.join(" + ", proposta.oferece())
                + "\nPede em troca: " + String.join(" + ", proposta.pede())
                + "\n\n" + proposta.destinatario() + ", você aceita?";
        Object[] opcoes = {"Aceitar", "Recusar", "Decidir depois"};
        int escolha = JOptionPane.showOptionDialog(pai, texto, "Proposta para " + proposta.destinatario(),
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
