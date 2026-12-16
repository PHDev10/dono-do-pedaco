package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.JogadorInicial;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoDeFim;
import java.util.List;

/** Jogadores e modo de fim escolhidos no diálogo inicial. */
public record ConfiguracaoDaPartida(List<JogadorInicial> jogadores, ModoDeFim modoDeFim) {
}
