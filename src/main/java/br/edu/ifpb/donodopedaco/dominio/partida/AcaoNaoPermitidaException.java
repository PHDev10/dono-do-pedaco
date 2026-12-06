package br.edu.ifpb.donodopedaco.dominio.partida;

/** Acao de patrimonio (construir, vender) recusada por regra; a mensagem explica o motivo. */
public class AcaoNaoPermitidaException extends IllegalStateException {

    public AcaoNaoPermitidaException(String motivo) {
        super(motivo);
    }
}
