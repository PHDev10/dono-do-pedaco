package br.edu.ifpb.donodopedaco.dominio.dados;

/** Conta duplas seguidas do jogador da vez. */
public class DuplasDoTurno {

    private int seguidas;

    /** Registra o lancamento e devolve quantas duplas seguidas existem agora. */
    public int registrar(ResultadoDosDados resultado) {
        seguidas = resultado.dupla() ? seguidas + 1 : 0;
        return seguidas;
    }

    public void zerar() {
        seguidas = 0;
    }
}
