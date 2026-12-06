package br.edu.ifpb.donodopedaco.dominio.partida;

/** Guarda a fase do turno e valida se um comando pode rodar nela. */
class ControleDeFase {

    private FaseDoTurno fase = FaseDoTurno.AGUARDANDO_DADOS;

    FaseDoTurno atual() {
        return fase;
    }

    void definir(FaseDoTurno nova) {
        fase = nova;
    }

    void exigir(String comando, FaseDoTurno esperada) {
        if (fase != esperada) {
            throw new ComandoForaDeFaseException(comando, fase, esperada);
        }
    }

    /** Gestao de patrimonio: antes dos dados e depois da jogada; vender tambem vale com divida pendente. */
    boolean emGestao(boolean permiteQuitacao) {
        return fase == FaseDoTurno.AGUARDANDO_DADOS || fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO
                || (permiteQuitacao && fase == FaseDoTurno.AGUARDANDO_QUITACAO);
    }

    void exigirGestao(String acao, boolean permiteQuitacao) {
        if (fase == FaseDoTurno.FIM_DE_PARTIDA) {
            throw new ComandoForaDeFaseException(acao, fase);
        }
        if (!emGestao(permiteQuitacao)) {
            throw new AcaoNaoPermitidaException("A acao '" + acao + "' nao e permitida na fase " + fase
                    + " (so em " + FaseDoTurno.AGUARDANDO_DADOS + ", " + FaseDoTurno.AGUARDANDO_FIM_DO_TURNO
                    + (permiteQuitacao ? " e " + FaseDoTurno.AGUARDANDO_QUITACAO : "") + ")");
        }
    }

    /** Negociar vale nas mesmas fases em que se pode vender, inclusive com divida pendente. */
    boolean podeNegociar() {
        return emGestao(true);
    }
}
