package br.edu.ifpb.donodopedaco.ui.components;

import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;

/** O que os botões precisam saber para se habilitar; calculado pela janela a partir do controlador. */
public record EstadoDosComandos(FaseDoTurno fase, boolean podePagarFianca, boolean podeUsarCarta,
                                boolean podeConstruir, boolean podeVenderMelhoria, boolean podeVenderAoBanco,
                                boolean podeQuitar, boolean podeNegociar) {
}
