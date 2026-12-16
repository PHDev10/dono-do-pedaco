package br.edu.ifpb.donodopedaco.dominio.divida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import java.util.Optional;

/**
 * Cobrancas: paga na hora quando ha saldo; senao cria uma divida pendente sem transferir nada.
 * Enquanto houver divida pendente, novas cobrancas entram na fila para respeitar a ordem.
 */
public class GestaoDeDividas {

    private final FilaDeDividas fila = new FilaDeDividas();
    private final EventosDaPartida eventos;

    public GestaoDeDividas(EventosDaPartida eventos) {
        this.eventos = eventos;
    }

    /** O Runnable avisa o motivo da cobranca (aluguel, imposto...) quando ela e efetivamente paga. */
    public void pagarAoJogador(Jogador devedor, Jogador credor, int valor, Runnable aoPagar) {
        cobrar(devedor, Optional.of(credor), valor, aoPagar);
    }

    public void pagarAoBanco(Jogador devedor, int valor, Runnable aoPagar) {
        cobrar(devedor, Optional.empty(), valor, aoPagar);
    }

    /** Quita a divida atual (exige saldo); devolve true se ainda restam dividas na fila. */
    public boolean quitarAtual() {
        Divida divida = fila.atual().orElseThrow(() -> new AcaoNaoPermitidaException("Não há dívida pendente"));
        if (!temSaldoPara(divida)) {
            throw new AcaoNaoPermitidaException("Saldo insuficiente (R$ " + divida.devedor().saldo()
                    + ") para quitar a dívida de R$ " + divida.valor()
                    + ": venda melhorias ou propriedades, ou declare falência");
        }
        fila.removerAtual();
        transferir(divida.devedor(), divida.credor(), divida.valor());
        divida.quitada();
        eventos.dividaQuitada(divida.devedor(), divida.valor());
        avisarSaldos(divida.devedor(), divida.credor());
        return !fila.vazia();
    }

    /** True se quitarAtual() funcionaria: ha divida e o saldo do devedor a cobre. */
    public boolean podeQuitarAtual() {
        return fila.atual().map(this::temSaldoPara).orElse(false);
    }

    public Optional<Divida> pendente() {
        return fila.atual();
    }

    public boolean haPendencia() {
        return !fila.vazia();
    }

    public void cancelarDe(Jogador devedor) {
        fila.cancelarDe(devedor);
    }

    private void cobrar(Jogador devedor, Optional<Jogador> credor, int valor, Runnable aoPagar) {
        if (fila.vazia() && devedor.podePagar(valor)) {
            transferir(devedor, credor, valor);
            aoPagar.run();
            avisarSaldos(devedor, credor);
        } else {
            fila.adicionar(new Divida(devedor, credor, valor, aoPagar));
            eventos.dividaPendente(devedor, credor, valor);
        }
    }

    private boolean temSaldoPara(Divida divida) {
        return divida.devedor().podePagar(divida.valor());
    }

    private void transferir(Jogador devedor, Optional<Jogador> credor, int valor) {
        devedor.pagar(valor);
        credor.ifPresent(c -> c.receber(valor));
    }

    private void avisarSaldos(Jogador devedor, Optional<Jogador> credor) {
        eventos.saldoAlterado(devedor);
        credor.ifPresent(eventos::saldoAlterado);
    }
}
