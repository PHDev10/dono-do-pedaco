package br.edu.ifpb.donodopedaco.controle;

import br.edu.ifpb.donodopedaco.dominio.Casa;
import br.edu.ifpb.donodopedaco.dominio.Jogador;

/** Transforma objetos mutaveis do dominio em visoes imutaveis para a interface. */
public class ConversorDeVisoes {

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
}
