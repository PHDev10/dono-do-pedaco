package br.edu.ifpb.donodopedaco.controle.visao;

import br.edu.ifpb.donodopedaco.dominio.divida.Divida;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemDeNegociacao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.Proposta;
import br.edu.ifpb.donodopedaco.dominio.partida.DesfechoDaPartida;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Casa;

/** Transforma objetos mutaveis do dominio em visoes imutaveis para a interface. */
public class ConversorDeVisoes {

    public static final String BANCO = "Banco";

    public JogadorVisao jogador(Jogador jogador) {
        return new JogadorVisao(jogador.nome(), jogador.personagem(), jogador.saldo(),
                jogador.posicao(), jogador.falido(), jogador.preso(),
                jogador.quantidadeDeCartasDeSaida());
    }

    public CasaVisao casa(Casa casa) {
        return new CasaVisao(casa.indice(), casa.nome(), casa.tipo(), casa.preco(),
                casa.dono().map(Jogador::nome).orElse(null), casa.grupo(),
                casa.nivelDeMelhoria(), casa.custoDeMelhoria());
    }

    /** Nome do credor, ou "Banco" quando nao ha jogador credor. */
    public String nomeDoCredor(Optional<Jogador> credor) {
        return credor.map(Jogador::nome).orElse(BANCO);
    }

    public DividaVisao divida(Divida divida) {
        return new DividaVisao(divida.devedor().nome(), nomeDoCredor(divida.credor()), divida.valor());
    }

    public PropostaVisao proposta(Proposta proposta) {
        return new PropostaVisao(proposta.proponente().nome(), proposta.destinatario().nome(),
                proposta.oferece().stream().map(ItemDeNegociacao::descrever).toList(),
                proposta.pede().stream().map(ItemDeNegociacao::descrever).toList());
    }

    public ResultadoDaPartida resultado(DesfechoDaPartida desfecho) {
        List<ResumoDoJogador> resumos = desfecho.jogadores().stream()
                .sorted(Comparator.comparing(Jogador::falido).thenComparing(Jogador::patrimonio,
                        Comparator.reverseOrder()))
                .map(j -> new ResumoDoJogador(j.nome(), j.personagem(), j.saldo(), j.patrimonio(),
                        j.propriedades().size(), j.falido(), j.rodadaDaFalencia()))
                .toList();
        return new ResultadoDaPartida(desfecho.motivo(),
                desfecho.vencedores().stream().map(Jogador::nome).toList(),
                desfecho.rodadasJogadas(), resumos);
    }
}
