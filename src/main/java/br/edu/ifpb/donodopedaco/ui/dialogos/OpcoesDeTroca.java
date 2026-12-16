package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import java.util.List;

/** O que o formulário de troca pode oferecer: quem propõe, a quem pode propor e as casas com seus donos. */
public record OpcoesDeTroca(JogadorVisao proponente, List<JogadorVisao> destinatarios, List<CasaVisao> casas) {

    public OpcoesDeTroca {
        destinatarios = List.copyOf(destinatarios);
        casas = List.copyOf(casas);
    }
}
