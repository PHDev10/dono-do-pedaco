package br.edu.ifpb.donodopedaco.controle;

import br.edu.ifpb.donodopedaco.controle.visao.ItemOferecido;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaCartaDeSaida;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemCartaDeSaida;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemDeNegociacao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemDinheiro;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemPropriedade;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.List;

/** Traduz os itens que a interface envia para os itens do dominio. */
class ConversorDeItens {

    private final Tabuleiro tabuleiro;

    ConversorDeItens(Tabuleiro tabuleiro) {
        this.tabuleiro = tabuleiro;
    }

    List<ItemDeNegociacao> converter(List<ItemOferecido> itens) {
        return itens.stream().map(this::converter).toList();
    }

    private ItemDeNegociacao converter(ItemOferecido item) {
        return switch (item) {
            case OfertaDinheiro dinheiro -> new ItemDinheiro(dinheiro.valor());
            case OfertaCartaDeSaida cartas -> new ItemCartaDeSaida(cartas.quantidade());
            case OfertaPropriedade casa -> new ItemPropriedade(tabuleiro.propriedadeEm(casa.indiceDaCasa())
                    .orElseThrow(() -> new AcaoNaoPermitidaException(
                            "A casa " + casa.indiceDaCasa() + " nao e uma propriedade")));
        };
    }
}
