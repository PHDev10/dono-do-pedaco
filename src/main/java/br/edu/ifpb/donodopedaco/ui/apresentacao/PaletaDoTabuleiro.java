package br.edu.ifpb.donodopedaco.ui.apresentacao;

import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.awt.Color;
import java.util.List;
import java.util.Map;

/**
 * Tabelas de cores do tabuleiro. Um grupo ou tipo novo é uma linha a mais; sem linha, vale a cor padrão.
 */
public class PaletaDoTabuleiro {

    private final Color grupoDesconhecido = new Color(150, 150, 150);
    private final Color fundoPadrao = new Color(245, 245, 235);

    private final Map<String, Color> grupos = Map.of(
            "Marrom", new Color(139, 90, 43),
            "Azul-claro", new Color(125, 200, 245),
            "Rosa", new Color(230, 90, 165),
            "Laranja", new Color(245, 140, 30));

    private final Map<TipoDeCasa, Color> fundos = Map.of(
            TipoDeCasa.INICIO, new Color(200, 235, 200),
            TipoDeCasa.PRISAO, new Color(210, 210, 210),
            TipoDeCasa.DESCANSO, new Color(205, 225, 245),
            TipoDeCasa.VA_PARA_PRISAO, new Color(245, 200, 180),
            TipoDeCasa.SORTE_OU_REVES, new Color(255, 240, 180),
            TipoDeCasa.IMPOSTO, new Color(245, 205, 205),
            TipoDeCasa.EMPRESA, new Color(205, 240, 235),
            TipoDeCasa.ESTABELECIMENTO_COMERCIAL, new Color(228, 215, 245));

    private final List<Color> jogadores = List.of(
            new Color(220, 60, 60),
            new Color(50, 100, 220),
            new Color(40, 160, 80),
            new Color(180, 100, 210),
            new Color(230, 150, 30),
            new Color(30, 160, 170));

    public Color grupo(String nome) {
        return grupos.getOrDefault(nome, grupoDesconhecido);
    }

    public Color fundo(TipoDeCasa tipo) {
        return fundos.getOrDefault(tipo, fundoPadrao);
    }

    /** Cor pela posição do jogador na ordem de cadastro. */
    public Color jogador(int ordem) {
        return jogadores.get(ordem % jogadores.size());
    }
}
