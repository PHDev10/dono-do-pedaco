package br.edu.ifpb.donodopedaco.dominio.partida;

/** Acao recusada por uma regra do jogo (patrimonio, divida ou negociacao); a mensagem explica o motivo. */
public class AcaoNaoPermitidaException extends IllegalStateException {

    public AcaoNaoPermitidaException(String motivo) {
        super(motivo);
    }
}
