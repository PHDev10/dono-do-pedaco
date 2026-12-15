package br.edu.ifpb.donodopedaco.ui.components;

import javax.swing.BorderFactory;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

public class PainelHistorico {
    private JTextArea areaLog;

    public PainelHistorico(JTextArea areaLog) {
        this.areaLog = areaLog;
    }

    public JScrollPane criarPainelHistorico() {
        areaLog.setEditable(false);
        areaLog.setLineWrap(true);
        areaLog.setWrapStyleWord(true);
        areaLog.setRows(5);
        JScrollPane scrollLog = new JScrollPane(areaLog);
        scrollLog.setBorder(BorderFactory.createTitledBorder("Histórico da partida"));

        return scrollLog;
    }
}
