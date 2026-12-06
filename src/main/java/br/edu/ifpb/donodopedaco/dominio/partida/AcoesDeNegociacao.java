package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.negociacao.GerenteDeNegociacao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.ItemDeNegociacao;
import br.edu.ifpb.donodopedaco.dominio.negociacao.Proposta;
import java.util.List;
import java.util.Optional;

/** Liga a negociacao as fases: propor abre a espera por resposta e qualquer desfecho restaura a fase anterior. */
class AcoesDeNegociacao {

    private final GerenteDeNegociacao negociacao;
    private final ControleDeFase fase;
    private final OrdemDosTurnos ordem;
    private FaseDoTurno faseAntesDaProposta;

    AcoesDeNegociacao(GerenteDeNegociacao negociacao, ControleDeFase fase, OrdemDosTurnos ordem) {
        this.negociacao = negociacao;
        this.fase = fase;
        this.ordem = ordem;
    }

    void propor(Jogador destinatario, List<ItemDeNegociacao> oferece, List<ItemDeNegociacao> pede) {
        if (fase.atual() == FaseDoTurno.FIM_DE_PARTIDA) {
            throw new ComandoForaDeFaseException("proporTroca", fase.atual());
        }
        if (!fase.podeNegociar()) {
            throw new AcaoNaoPermitidaException("A acao 'proporTroca' nao e permitida na fase " + fase.atual());
        }
        negociacao.propor(ordem.atual(), destinatario, oferece, pede);
        faseAntesDaProposta = fase.atual();
        fase.definir(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);
    }

    void aceitar(String nomeDoDestinatario) {
        responder("aceitarProposta", nomeDoDestinatario, negociacao::aceitar);
    }

    void recusar(String nomeDoDestinatario) {
        responder("recusarProposta", nomeDoDestinatario, negociacao::recusar);
    }

    /** Quem cancela e o proponente, que e sempre o jogador da vez. */
    void cancelar() {
        fase.exigir("cancelarProposta", FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);
        try {
            negociacao.cancelar("Cancelada por " + ordem.atual().nome());
        } finally {
            fase.definir(faseAntesDaProposta);
        }
    }

    void cancelarSeEnvolve(Jogador jogador, String motivo) {
        negociacao.cancelarSeEnvolve(jogador, motivo);
    }

    Optional<Proposta> pendente() {
        return negociacao.pendente();
    }

    private void responder(String comando, String nomeDoDestinatario, Runnable resposta) {
        fase.exigir(comando, FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA);
        Jogador destinatario = negociacao.pendente().orElseThrow().destinatario();
        if (!destinatario.nome().equals(nomeDoDestinatario)) {
            throw new AcaoNaoPermitidaException("Somente " + destinatario.nome() + " pode responder a proposta");
        }
        try {
            resposta.run();
        } finally {
            fase.definir(faseAntesDaProposta);
        }
    }
}
