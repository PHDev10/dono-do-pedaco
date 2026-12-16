package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.ui.components.PainelComandos;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;
import br.edu.ifpb.donodopedaco.ui.dialogos.FormularioDeTroca;
import br.edu.ifpb.donodopedaco.ui.dialogos.OpcoesDeTroca;
import br.edu.ifpb.donodopedaco.ui.dialogos.PedidoDeTroca;
import java.util.List;
import java.util.Optional;

/**
 * Adapter (GoF): traduz o contrato de comandos da interface para as operações
 * oferecidas pelo ControladorDaPartida.
 */
public class AcoesDaPartida implements PainelComandos.Acoes {

    private final ControladorDaPartida controlador;
    private final DialogosDaPartida dialogos;

    public AcoesDaPartida(ControladorDaPartida controlador, DialogosDaPartida dialogos) {
        if (controlador == null || dialogos == null) {
            throw new IllegalArgumentException("As dependências das ações são obrigatórias.");
        }
        this.controlador = controlador;
        this.dialogos = dialogos;
    }

    @Override
    public void lancarDados() {
        controlador.lancarDados();
    }

    @Override
    public void comprarPropriedade() {
        controlador.comprarPropriedade();
    }

    @Override
    public void recusarCompra() {
        controlador.recusarCompra();
    }

    @Override
    public void encerrarTurno() {
        controlador.encerrarTurno();
    }

    @Override
    public void pagarFianca() {
        controlador.pagarFianca();
    }

    @Override
    public void usarCartaDeSaida() {
        controlador.usarCartaDeSaida();
    }

    @Override
    public void construir(int indiceCasa) {
        controlador.construir(indiceCasa);
    }

    @Override
    public void venderMelhoria(int indiceCasa) {
        controlador.venderMelhoria(indiceCasa);
    }

    @Override
    public void venderAoBanco(int indiceCasa) {
        String casa = controlador.casas().get(indiceCasa).nome();
        if (dialogos.confirmarVendaAoBanco(casa, controlador.valorDeVendaAoBanco(indiceCasa))) {
            controlador.venderAoBanco(indiceCasa);
        }
    }

    @Override
    public void quitarDivida() {
        controlador.quitarDivida();
    }

    @Override
    public void declararFalencia() {
        if (dialogos.confirmarFalencia(controlador.jogadorDaVez().nome())) {
            controlador.declararFalencia();
        }
    }

    @Override
    public void proporTroca() {
        JogadorVisao proponente = controlador.jogadorDaVez();
        List<JogadorVisao> destinatarios = controlador.jogadores().stream()
                .filter(j -> !j.falido() && !j.nome().equals(proponente.nome()))
                .toList();
        FormularioDeTroca formulario = dialogos.abrirTroca(
                new OpcoesDeTroca(proponente, destinatarios, controlador.casas()));
        Optional<PedidoDeTroca> pedido = formulario.perguntar();
        while (pedido.isPresent() && !enviar(pedido.get())) {
            pedido = formulario.perguntar();
        }
    }

    /** False se o domínio recusou a proposta: o motivo já foi avisado e o formulário deve reabrir. */
    private boolean enviar(PedidoDeTroca pedido) {
        try {
            controlador.proporTroca(pedido.destinatario(), pedido.oferece(), pedido.pede());
            return true;
        } catch (AcaoNaoPermitidaException recusa) {
            dialogos.avisarAcaoNaoRealizada(recusa.getMessage());
            return false;
        }
    }

    @Override
    public void cancelarProposta() {
        controlador.cancelarProposta();
    }
}
