package br.edu.ifpb.donodopedaco.dominio.partida;

/** Regra de encerramento da partida. Cada modo e um tipo proprio (polimorfismo, sem static). */
public interface ModoDeFim {

    boolean temLimite();

    /** Numero de rodadas ate encerrar; 0 quando nao ha limite. */
    int limiteDeRodadas();
}
