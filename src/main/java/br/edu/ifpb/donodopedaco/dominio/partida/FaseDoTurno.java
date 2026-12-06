package br.edu.ifpb.donodopedaco.dominio.partida;

/** Etapa em que o turno atual se encontra; define quais comandos sao aceitos. */
public enum FaseDoTurno {
    AGUARDANDO_DADOS,
    AGUARDANDO_DECISAO_DE_COMPRA,
    AGUARDANDO_FIM_DO_TURNO,
    FIM_DE_PARTIDA
}
