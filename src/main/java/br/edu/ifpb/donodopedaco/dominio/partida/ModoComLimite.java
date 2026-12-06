package br.edu.ifpb.donodopedaco.dominio.partida;

/** A partida termina apos N rodadas; vence o maior patrimonio. */
public record ModoComLimite(int limiteDeRodadas) implements ModoDeFim {

    public ModoComLimite {
        if (limiteDeRodadas < 1) {
            throw new IllegalArgumentException("Limite de rodadas deve ser de pelo menos 1");
        }
    }

    @Override
    public boolean temLimite() {
        return true;
    }
}
