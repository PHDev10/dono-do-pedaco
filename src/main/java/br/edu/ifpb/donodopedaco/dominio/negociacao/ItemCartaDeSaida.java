package br.edu.ifpb.donodopedaco.dominio.negociacao;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.Optional;

public class ItemCartaDeSaida implements ItemDeNegociacao {

    private final int quantidade;

    public ItemCartaDeSaida(int quantidade) {
        this.quantidade = quantidade;
    }

    @Override
    public Optional<String> validar(Jogador dono) {
        if (quantidade <= 0) {
            return Optional.of("A quantidade de cartas precisa ser positiva");
        }
        if (dono.quantidadeDeCartasDeSaida() < quantidade) {
            return Optional.of(dono.nome() + " nao tem " + quantidade + " carta(s) de Saida livre");
        }
        return Optional.empty();
    }

    @Override
    public void transferir(Jogador de, Jogador para) {
        de.entregarCartasDeSaida(quantidade).forEach(para::guardarCartaDeSaida);
    }

    @Override
    public String descrever() {
        return quantidade + (quantidade == 1 ? " carta" : " cartas") + " de Saida livre";
    }

    @Override
    public String chave() {
        return "carta";
    }
}
