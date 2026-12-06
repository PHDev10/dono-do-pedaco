package br.edu.ifpb.donodopedaco.dominio.aluguel;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.GrupoDeTerrenos;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;

/**
 * Aluguel de terreno: base (dobrada com o grupo completo e sem melhorias) ou, com melhorias,
 * a tabela por nivel (1 a 4 casas e hotel).
 */
public class AluguelDeTerreno implements PoliticaDeAluguel {

    public static final int NIVEIS_DE_MELHORIA = 5;

    private final int base;
    private final int[] porNivel;

    public AluguelDeTerreno(int base, int... alugueisComMelhorias) {
        if (alugueisComMelhorias.length != NIVEIS_DE_MELHORIA) {
            throw new IllegalArgumentException("A tabela precisa de " + NIVEIS_DE_MELHORIA + " valores");
        }
        this.base = base;
        this.porNivel = alugueisComMelhorias.clone();
    }

    @Override
    public int calcular(Propriedade propriedade, int somaDosDados) {
        int nivel = propriedade.nivelDeMelhoria();
        if (nivel > 0) {
            return porNivel[nivel - 1];
        }
        Jogador dono = propriedade.dono().orElseThrow();
        GrupoDeTerrenos grupo = propriedade.grupoDeTerrenos().orElseThrow();
        boolean dobra = grupo.completoPor(dono) && !grupo.temMelhorias();
        return dobra ? base * 2 : base;
    }
}
