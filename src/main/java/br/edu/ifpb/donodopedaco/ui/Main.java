package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogoDeInicio;
import br.edu.ifpb.donodopedaco.ui.dialogos.RotulosDosDialogos;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new RotulosDosDialogos().aplicar();
            new DialogoDeInicio().mostrar().ifPresent(configuracao -> {
                ControladorDaPartida controlador = new ControladorDaPartida();
                controlador.iniciarPartida(configuracao.jogadores(), configuracao.modoDeFim());
                new JanelaPrincipal(controlador).setVisible(true);
            });
        });
    }
}
