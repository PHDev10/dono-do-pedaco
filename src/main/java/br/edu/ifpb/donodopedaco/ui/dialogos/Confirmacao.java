package br.edu.ifpb.donodopedaco.ui.dialogos;

/** Pergunta antes de uma ação sem volta. Começa selecionada a resposta que não faz nada. */
public record Confirmacao(String titulo, String pergunta, String confirmar, String recusar) {

    Object[] opcoes() {
        return new Object[] {confirmar, recusar};
    }

    String opcaoInicial() {
        return recusar;
    }
}
