package br.edu.ifpb.donodopedaco.dominio.partida;

/**
 * Comando chamado na fase errada. A mensagem e para o usuario; o nome do comando e a fase ficam nos campos.
 */
public class ComandoForaDeFaseException extends IllegalStateException {

    private final String comando;
    private final FaseDoTurno faseAtual;

    ComandoForaDeFaseException(String comando, FaseDoTurno faseAtual) {
        super(faseAtual == FaseDoTurno.FIM_DE_PARTIDA
                ? "Esta ação não é permitida: a partida já terminou."
                : "Esta ação não é permitida nesta etapa do turno.");
        this.comando = comando;
        this.faseAtual = faseAtual;
    }

    public String comando() {
        return comando;
    }

    public FaseDoTurno faseAtual() {
        return faseAtual;
    }
}
