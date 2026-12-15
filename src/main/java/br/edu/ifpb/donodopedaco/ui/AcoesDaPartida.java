package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.ui.components.PainelComandos;

/**
 * Adapter (GoF): traduz o contrato de comandos da interface para as operações
 * oferecidas pelo ControladorDaPartida.
 */
public class AcoesDaPartida implements PainelComandos.Acoes {

    private final ControladorDaPartida controlador;

    public AcoesDaPartida(ControladorDaPartida controlador) {
        if (controlador == null) {
            throw new IllegalArgumentException("O controlador da partida não pode ser nulo.");
        }
        this.controlador = controlador;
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
}
