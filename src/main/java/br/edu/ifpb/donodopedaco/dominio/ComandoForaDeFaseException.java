package br.edu.ifpb.donodopedaco.dominio;

public class ComandoForaDeFaseException extends IllegalStateException {

    public ComandoForaDeFaseException(String comando, FaseDoTurno faseAtual, FaseDoTurno faseEsperada) {
        super("Comando '" + comando + "' nao permitido na fase " + faseAtual
                + " (fase esperada: " + faseEsperada + ")");
    }
}
