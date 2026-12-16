package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.ItemOferecido;
import java.util.List;

/** O que o jogador preencheu no diálogo de troca. */
public record PedidoDeTroca(String destinatario, List<ItemOferecido> oferece, List<ItemOferecido> pede) {
}
