package br.edu.ifpb.donodopedaco.dominio.divida;

import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.List;
import java.util.Optional;

/**
 * Falencia: tudo que o jogador tem vai para o credor da divida pendente (outro jogador) ou volta ao
 * banco. Melhorias somem sem pagamento.
 */
public class ProcessoDeFalencia {

    private final GestaoDeDividas dividas;
    private final Baralho baralho;
    private final EventosDaPartida eventos;

    public ProcessoDeFalencia(GestaoDeDividas dividas, Baralho baralho, EventosDaPartida eventos) {
        this.dividas = dividas;
        this.baralho = baralho;
        this.eventos = eventos;
    }

    public void declarar(Jogador falido, int rodada) {
        Optional<Jogador> credor = dividas.pendente().orElseThrow().credor();
        int dinheiro = falido.entregarSaldo();
        credor.ifPresent(c -> c.receber(dinheiro));
        for (Propriedade propriedade : List.copyOf(falido.propriedades())) {
            propriedade.zerarMelhorias();
            credor.ifPresentOrElse(propriedade::transferirPara, propriedade::devolverAoBanco);
        }
        for (var carta : falido.entregarCartasDeSaida()) {
            credor.ifPresentOrElse(c -> c.guardarCartaDeSaida(carta), () -> baralho.devolver(carta));
        }
        dividas.cancelarDe(falido);
        falido.declararFalido(rodada);
        eventos.saldoAlterado(falido);
        credor.ifPresent(eventos::saldoAlterado);
        eventos.jogadorFalido(falido, credor);
    }
}
