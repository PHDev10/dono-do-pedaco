package br.edu.ifpb.donodopedaco.dominio.negociacao;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.Optional;

public class ItemDinheiro implements ItemDeNegociacao {

    private final int valor;

    public ItemDinheiro(int valor) {
        this.valor = valor;
    }

    @Override
    public Optional<String> validar(Jogador dono) {
        if (valor <= 0) {
            return Optional.of("O valor em dinheiro precisa ser positivo");
        }
        if (!dono.podePagar(valor)) {
            return Optional.of(dono.nome() + " nao tem R$ " + valor + " (saldo R$ " + dono.saldo() + ")");
        }
        return Optional.empty();
    }

    @Override
    public void transferir(Jogador de, Jogador para) {
        de.pagarA(para, valor);
    }

    @Override
    public String descrever() {
        return "R$ " + valor;
    }

    @Override
    public String chave() {
        return "dinheiro";
    }
}
