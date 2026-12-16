package br.edu.ifpb.donodopedaco.ui.dialogos;

import javax.swing.UIManager;

/** Botões padrão do JOptionPane em português (o JDK não traz essa tradução). */
public class RotulosDosDialogos {

    public void aplicar() {
        UIManager.put("OptionPane.yesButtonText", "Sim");
        UIManager.put("OptionPane.noButtonText", "Não");
        UIManager.put("OptionPane.cancelButtonText", "Cancelar");
        UIManager.put("OptionPane.okButtonText", "OK");
    }
}
