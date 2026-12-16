package br.edu.ifpb.donodopedaco.controle.visao;

import java.util.List;

/** Proposta de troca para exibir; os itens ja vem descritos em texto ("R$ 100", "Mangabeira (casa 8)"). */
public record PropostaVisao(String proponente, String destinatario, List<String> oferece, List<String> pede) {

    public PropostaVisao {
        oferece = List.copyOf(oferece);
        pede = List.copyOf(pede);
    }
}
