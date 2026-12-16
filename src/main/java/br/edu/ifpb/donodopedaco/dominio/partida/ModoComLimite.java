package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.List;
import java.util.Optional;

/** A partida termina apos N rodadas completas; vence o maior patrimonio (empate = varios vencedores). */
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

    @Override
    public Optional<DesfechoDaPartida> avaliar(SituacaoDaPartida situacao) {
        return porSobrevivente(situacao).or(() -> porLimite(situacao));
    }

    private Optional<DesfechoDaPartida> porLimite(SituacaoDaPartida situacao) {
        if (situacao.rodadasCompletas() < limiteDeRodadas) {
            return Optional.empty();
        }
        List<Jogador> solventes = situacao.solventes();
        int maior = solventes.stream().mapToInt(Jogador::patrimonio).max().orElse(0);
        List<Jogador> vencedores = solventes.stream().filter(j -> j.patrimonio() == maior).toList();
        String motivo = "Limite de " + limiteDeRodadas
                + (limiteDeRodadas == 1 ? " rodada atingido" : " rodadas atingido")
                + (vencedores.size() > 1 ? " (empate no patrimônio)" : "");
        return Optional.of(new DesfechoDaPartida(motivo, vencedores, situacao.jogadores(),
                situacao.rodadasJogadas()));
    }
}
