package br.edu.ifpb.donodopedaco.dominio.negociacao;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.Optional;

public class ItemPropriedade implements ItemDeNegociacao {

    private final Propriedade propriedade;

    public ItemPropriedade(Propriedade propriedade) {
        this.propriedade = propriedade;
    }

    @Override
    public Optional<String> validar(Jogador dono) {
        return propriedade.impedimentoParaNegociar(dono);
    }

    @Override
    public void transferir(Jogador de, Jogador para) {
        propriedade.transferirPara(para);
    }

    @Override
    public String descrever() {
        return propriedade.nome() + " (casa " + propriedade.indice() + ")";
    }

    @Override
    public String chave() {
        return "propriedade:" + propriedade.indice();
    }
}
