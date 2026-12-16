package br.edu.ifpb.donodopedaco.ui.apresentacao;

import java.util.ArrayList;
import java.util.List;
import java.util.function.ToIntFunction;

/** Quebra um nome em linhas pela largura medida; o que não couber termina em reticências. */
public class QuebraDeTexto {

    private static final String RETICENCIAS = "…";

    public List<String> quebrar(String texto, int larguraMaxima, int maximoDeLinhas, ToIntFunction<String> medir) {
        List<String> linhas = new ArrayList<>();
        String atual = "";
        for (String palavra : texto.split(" ")) {
            String junto = atual.isEmpty() ? palavra : atual + " " + palavra;
            boolean ultimaLinha = linhas.size() == maximoDeLinhas - 1;
            if (atual.isEmpty() || ultimaLinha || medir.applyAsInt(junto) <= larguraMaxima) {
                atual = junto;
            } else {
                linhas.add(atual);
                atual = palavra;
            }
        }
        linhas.add(atual);
        return linhas.stream().map(linha -> encurtar(linha, larguraMaxima, medir)).toList();
    }

    private String encurtar(String linha, int larguraMaxima, ToIntFunction<String> medir) {
        if (medir.applyAsInt(linha) <= larguraMaxima) {
            return linha;
        }
        String corte = linha;
        while (!corte.isEmpty() && medir.applyAsInt(corte + RETICENCIAS) > larguraMaxima) {
            corte = corte.substring(0, corte.length() - 1);
        }
        return corte.stripTrailing() + RETICENCIAS;
    }
}
