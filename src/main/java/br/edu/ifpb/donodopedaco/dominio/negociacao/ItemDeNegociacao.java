package br.edu.ifpb.donodopedaco.dominio.negociacao;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.Optional;

/** Algo que um jogador entrega numa troca. Cada tipo de item conhece as proprias regras (polimorfismo). */
public interface ItemDeNegociacao {

    /** Motivo da recusa, ou vazio se o dono pode entregar este item agora. */
    Optional<String> validar(Jogador dono);

    /** Passa o item de um jogador para o outro. So chamar depois de validar. */
    void transferir(Jogador de, Jogador para);

    /** Texto para exibir, por exemplo "R$ 100". */
    String descrever();

    /** Itens com a mesma chave nao podem aparecer duas vezes do mesmo lado da proposta. */
    String chave();
}
