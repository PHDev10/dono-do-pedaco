package br.edu.ifpb.donodopedaco.dominio.partida;

/** A partida so termina quando resta um jogador solvente. */
public class ModoSemLimite implements ModoDeFim {

    @Override
    public boolean temLimite() {
        return false;
    }

    @Override
    public int limiteDeRodadas() {
        return 0;
    }
}
