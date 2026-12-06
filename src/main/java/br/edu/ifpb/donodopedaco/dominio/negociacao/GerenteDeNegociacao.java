package br.edu.ifpb.donodopedaco.dominio.negociacao;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import java.util.List;
import java.util.Optional;

/** Guarda a proposta pendente, valida e executa a troca de forma atomica (Information Expert). */
public class GerenteDeNegociacao {

    private final EventosDaPartida eventos;
    private Proposta pendente;

    public GerenteDeNegociacao(EventosDaPartida eventos) {
        this.eventos = eventos;
    }

    public void propor(Jogador proponente, Jogador destinatario, List<ItemDeNegociacao> oferece,
                       List<ItemDeNegociacao> pede) {
        if (pendente != null) {
            throw new AcaoNaoPermitidaException("Ja existe uma proposta pendente");
        }
        Proposta proposta = new Proposta(proponente, destinatario, oferece, pede);
        proposta.validar().ifPresent(motivo -> {
            throw new AcaoNaoPermitidaException(motivo);
        });
        pendente = proposta;
        eventos.propostaFeita(proposta);
    }

    /** Revalida (o estado pode ter mudado); se a troca nao e mais possivel, cancela e lanca com o motivo. */
    public void aceitar() {
        Proposta proposta = exigirPendente();
        Optional<String> motivo = proposta.validar();
        if (motivo.isPresent()) {
            cancelar(motivo.get());
            throw new AcaoNaoPermitidaException("Proposta cancelada: " + motivo.get());
        }
        pendente = null;
        proposta.executar();
        eventos.propostaAceita(proposta);
        eventos.saldoAlterado(proposta.proponente());
        eventos.saldoAlterado(proposta.destinatario());
    }

    public void recusar() {
        Proposta proposta = exigirPendente();
        pendente = null;
        eventos.propostaRecusada(proposta);
    }

    public void cancelar(String motivo) {
        Proposta proposta = exigirPendente();
        pendente = null;
        eventos.propostaCancelada(proposta, motivo);
    }

    /** Usado quando um jogador sai da partida: a proposta que o envolve deixa de existir. */
    public void cancelarSeEnvolve(Jogador jogador, String motivo) {
        if (pendente != null && pendente.envolve(jogador)) {
            cancelar(motivo);
        }
    }

    public Optional<Proposta> pendente() {
        return Optional.ofNullable(pendente);
    }

    private Proposta exigirPendente() {
        if (pendente == null) {
            throw new AcaoNaoPermitidaException("Nao ha proposta pendente");
        }
        return pendente;
    }
}
