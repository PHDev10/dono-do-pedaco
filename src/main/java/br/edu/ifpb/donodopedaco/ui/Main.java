package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.JogadorInicial;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoDeFim;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import java.util.List;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ControladorDaPartida controlador = new ControladorDaPartida();
            controlador.iniciarPartida(List.of(
                    new JogadorInicial("Ana", "Chapéu"),
                    new JogadorInicial("Bruno", "Carro"),
                    new JogadorInicial("Carla", "Cachorro")), new Main().perguntarModoDeFim());
            new JanelaPrincipal(controlador).setVisible(true);
        });
    }

    /** Campo simples: vazio = sem limite; um numero = limite de rodadas. */
    private ModoDeFim perguntarModoDeFim() {
        String resposta = JOptionPane.showInputDialog(null,
                "Limite de rodadas (deixe vazio para jogar sem limite):", "Dono do Pedaço",
                JOptionPane.QUESTION_MESSAGE);
        try {
            int rodadas = Integer.parseInt(resposta.trim());
            return rodadas > 0 ? new ModoComLimite(rodadas) : new ModoSemLimite();
        } catch (NumberFormatException | NullPointerException semNumero) {
            return new ModoSemLimite();
        }
    }
}
