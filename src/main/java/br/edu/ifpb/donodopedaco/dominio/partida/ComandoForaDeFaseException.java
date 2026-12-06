package br.edu.ifpb.donodopedaco.dominio.partida;

public class ComandoForaDeFaseException extends IllegalStateException {

    ComandoForaDeFaseException(String comando, FaseDoTurno faseAtual, FaseDoTurno faseEsperada) {
        super("Comando '" + comando + "' nao permitido na fase " + faseAtual
                + " (fase esperada: " + faseEsperada + ")");
    }

    ComandoForaDeFaseException(String comando, FaseDoTurno faseAtual) {
        super("Comando '" + comando + "' nao permitido na fase " + faseAtual);
    }
}
