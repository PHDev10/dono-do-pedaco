package br.edu.ifpb.donodopedaco.ui.dialogos;

import java.util.Optional;

/**
 * Formulário de uma proposta. O mesmo objeto é perguntado de novo quando o domínio recusa o pedido,
 * e por isso o que foi preenchido continua lá.
 */
public interface FormularioDeTroca {

    /** Vazio se o usuário desistiu. */
    Optional<PedidoDeTroca> perguntar();
}
