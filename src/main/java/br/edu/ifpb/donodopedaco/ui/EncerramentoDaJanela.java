package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;

/** Decide se a janela do jogo pode fechar: depois do fim, direto; no meio da partida, só se confirmarem. */
class EncerramentoDaJanela {

    private final DialogosDaPartida dialogos;

    EncerramentoDaJanela(DialogosDaPartida dialogos) {
        this.dialogos = dialogos;
    }

    boolean podeFechar(FaseDoTurno fase) {
        return fase == FaseDoTurno.FIM_DE_PARTIDA || dialogos.confirmarEncerramento();
    }
}
