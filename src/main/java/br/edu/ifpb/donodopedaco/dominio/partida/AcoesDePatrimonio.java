package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.propriedade.GestaoDePatrimonio;

/** Construir, vender melhorias e vender ao banco para o jogador da vez, respeitando a fase do turno. */
class AcoesDePatrimonio {

    private final GestaoDePatrimonio patrimonio;
    private final ControleDeFase fase;
    private final OrdemDosTurnos ordem;

    AcoesDePatrimonio(GestaoDePatrimonio patrimonio, ControleDeFase fase, OrdemDosTurnos ordem) {
        this.patrimonio = patrimonio;
        this.fase = fase;
        this.ordem = ordem;
    }

    void construir(int indiceDaCasa) {
        fase.exigirGestao("construir", false);
        patrimonio.construir(ordem.atual(), indiceDaCasa);
    }

    void venderMelhoria(int indiceDaCasa) {
        fase.exigirGestao("venderMelhoria", true);
        patrimonio.venderMelhoria(ordem.atual(), indiceDaCasa);
    }

    void venderAoBanco(int indiceDaCasa) {
        fase.exigirGestao("venderAoBanco", true);
        patrimonio.venderAoBanco(ordem.atual(), indiceDaCasa);
    }

    boolean podeConstruir(int indiceDaCasa) {
        return fase.emGestao(false) && patrimonio.podeConstruir(ordem.atual(), indiceDaCasa);
    }

    boolean podeVenderMelhoria(int indiceDaCasa) {
        return fase.emGestao(true) && patrimonio.podeVenderMelhoria(ordem.atual(), indiceDaCasa);
    }

    boolean podeVenderAoBanco(int indiceDaCasa) {
        return fase.emGestao(true) && patrimonio.podeVenderAoBanco(ordem.atual(), indiceDaCasa);
    }

    int valorDeVendaAoBanco(int indiceDaCasa) {
        return patrimonio.valorDeVendaAoBanco(ordem.atual(), indiceDaCasa);
    }
}
