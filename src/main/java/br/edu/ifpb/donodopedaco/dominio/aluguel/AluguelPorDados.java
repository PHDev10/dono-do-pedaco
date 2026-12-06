package br.edu.ifpb.donodopedaco.dominio.aluguel;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;

/** Aluguel = soma dos dados x multiplicador (maior se o dono tiver todas as propriedades do tipo). */
public class AluguelPorDados implements PoliticaDeAluguel {

    private final int multiplicador;
    private final int multiplicadorDeTodas;
    private final int totalDoTipo;

    public AluguelPorDados(int multiplicador, int multiplicadorDeTodas, int totalDoTipo) {
        this.multiplicador = multiplicador;
        this.multiplicadorDeTodas = multiplicadorDeTodas;
        this.totalDoTipo = totalDoTipo;
    }

    @Override
    public int calcular(Propriedade propriedade, int somaDosDados) {
        Jogador dono = propriedade.dono().orElseThrow();
        boolean temTodas = dono.quantidadeDe(propriedade.getClass()) == totalDoTipo;
        return somaDosDados * (temTodas ? multiplicadorDeTodas : multiplicador);
    }
}
