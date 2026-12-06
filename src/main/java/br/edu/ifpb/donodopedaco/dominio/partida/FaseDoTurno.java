package br.edu.ifpb.donodopedaco.dominio.partida;

/** Etapa em que o turno atual se encontra; define quais comandos sao aceitos. */
public enum FaseDoTurno {
    AGUARDANDO_DADOS,
    AGUARDANDO_DECISAO_DE_COMPRA,
    AGUARDANDO_FIM_DO_TURNO,
    /** Ha uma divida pendente: so vender, quitar ou declarar falencia. */
    AGUARDANDO_QUITACAO,
    /** Ha uma proposta de troca esperando o destinatario (ou o cancelamento do proponente). */
    AGUARDANDO_RESPOSTA_DE_PROPOSTA,
    FIM_DE_PARTIDA
}
