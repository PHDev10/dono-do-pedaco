package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.JogadorInicial;
import br.edu.ifpb.donodopedaco.dominio.ModoDeFim;
import java.util.List;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        ControladorDaPartida controlador = new ControladorDaPartida();
        controlador.iniciarPartida(List.of(
                new JogadorInicial("Ana", "Chapéu"),
                new JogadorInicial("Bruno", "Carro"),
                new JogadorInicial("Carla", "Cachorro")), ModoDeFim.semLimite());
        SwingUtilities.invokeLater(() -> new JanelaDeExemplo(controlador).setVisible(true));
    }
}
