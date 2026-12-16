package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import java.util.function.Consumer;

/**
 * Decide, depois que um comando terminou, qual diálogo mostrar: a resposta de uma proposta (uma vez por
 * proposta) e o resultado final (uma única vez). Nunca é chamado de dentro de um evento do Observer.
 * Quem deixou para depois responde quando quiser por {@link #perguntarNovamente()}.
 */
public class CoordenadorDeDialogos {

    private final ControladorDaPartida controlador;
    private final DialogosDaPartida dialogos;
    private final Consumer<Runnable> executorDeAcoes;
    private boolean propostaJaPerguntada;
    private boolean resultadoJaMostrado;

    public CoordenadorDeDialogos(ControladorDaPartida controlador, DialogosDaPartida dialogos,
                                 Consumer<Runnable> executorDeAcoes) {
        this.controlador = controlador;
        this.dialogos = dialogos;
        this.executorDeAcoes = executorDeAcoes;
    }

    public void verificar() {
        if (controlador.faseAtual() != FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA) {
            propostaJaPerguntada = false;
        } else if (!propostaJaPerguntada) {
            propostaJaPerguntada = true;
            controlador.propostaPendente().ifPresent(this::perguntar);
        }
        if (!resultadoJaMostrado && controlador.resultado().isPresent()) {
            resultadoJaMostrado = true;
            dialogos.mostrarResultado(controlador.resultado().get());
        }
    }

    /** Reabre a pergunta da proposta pendente, a pedido do usuário; sem proposta, não faz nada. */
    public void perguntarNovamente() {
        controlador.propostaPendente().ifPresent(proposta -> {
            propostaJaPerguntada = true;
            perguntar(proposta);
        });
    }

    private void perguntar(PropostaVisao proposta) {
        switch (dialogos.perguntarResposta(proposta)) {
            case ACEITAR -> executorDeAcoes.accept(() -> controlador.aceitarProposta(proposta.destinatario()));
            case RECUSAR -> executorDeAcoes.accept(() -> controlador.recusarProposta(proposta.destinatario()));
            case DEPOIS -> {
                // continua pendente: dá para responder depois ou o proponente cancelar
            }
        }
    }
}
