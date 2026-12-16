package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.ui.components.PainelComandos;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;
import java.util.List;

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
        controlador.venderAoBanco(indiceCasa);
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
        String proponente = controlador.jogadorDaVez().nome();
        List<String> destinatarios = controlador.jogadores().stream()
                .filter(j -> !j.falido() && !j.nome().equals(proponente))
                .map(JogadorVisao::nome)
                .toList();
        dialogos.perguntarTroca(proponente, destinatarios, controlador.casas())
                .ifPresent(p -> controlador.proporTroca(p.destinatario(), p.oferece(), p.pede()));
    }

    @Override
    public void cancelarProposta() {
        controlador.cancelarProposta();
    }
}
