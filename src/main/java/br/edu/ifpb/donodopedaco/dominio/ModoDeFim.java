package br.edu.ifpb.donodopedaco.dominio;

/** Regra de encerramento da partida. Limite 0 significa partida sem limite de rodadas. */
public record ModoDeFim(int limiteDeRodadas) {

    public ModoDeFim {
        if (limiteDeRodadas < 0) {
            throw new IllegalArgumentException("Limite de rodadas nao pode ser negativo");
        }
    }

    public static ModoDeFim semLimite() {
        return new ModoDeFim(0);
    }

    public static ModoDeFim comLimite(int rodadas) {
        if (rodadas < 1) {
            throw new IllegalArgumentException("Limite de rodadas deve ser de pelo menos 1");
        }
        return new ModoDeFim(rodadas);
    }

    public boolean temLimite() {
        return limiteDeRodadas > 0;
    }
}
