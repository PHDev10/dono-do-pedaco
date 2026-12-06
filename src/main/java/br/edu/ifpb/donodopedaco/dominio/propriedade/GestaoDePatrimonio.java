package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.partida.EventosDaPartida;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Tabuleiro;
import java.util.Optional;
import java.util.function.Function;

/** Construir, vender melhorias e vender ao banco. As regras ficam nas propriedades; aqui so se coordena. */
public class GestaoDePatrimonio {

    private final Tabuleiro tabuleiro;
    private final EventosDaPartida eventos;

    public GestaoDePatrimonio(Tabuleiro tabuleiro, EventosDaPartida eventos) {
        this.tabuleiro = tabuleiro;
        this.eventos = eventos;
    }

    public void construir(Jogador jogador, int indice) {
        Propriedade propriedade = exigir(indice, p -> p.impedimentoParaConstruir(jogador));
        jogador.pagar(propriedade.custoDeMelhoria());
        propriedade.adicionarMelhoria();
        eventos.melhoriaConstruida(jogador, propriedade, propriedade.nivelDeMelhoria());
        eventos.saldoAlterado(jogador);
    }

    public void venderMelhoria(Jogador jogador, int indice) {
        Propriedade propriedade = exigir(indice, p -> p.impedimentoParaVenderMelhoria(jogador));
        propriedade.removerMelhoria();
        jogador.receber(propriedade.custoDeMelhoria() / 2);
        eventos.melhoriaVendida(jogador, propriedade, propriedade.nivelDeMelhoria());
        eventos.saldoAlterado(jogador);
    }

    public void venderAoBanco(Jogador jogador, int indice) {
        Propriedade propriedade = exigir(indice, p -> p.impedimentoParaVenderAoBanco(jogador));
        int valor = propriedade.valorDeVendaAoBanco();
        propriedade.devolverAoBanco();
        jogador.receber(valor);
        eventos.propriedadeVendidaAoBanco(jogador, propriedade, valor);
        eventos.saldoAlterado(jogador);
    }

    public boolean podeConstruir(Jogador jogador, int indice) {
        return permitido(indice, p -> p.impedimentoParaConstruir(jogador));
    }

    public boolean podeVenderMelhoria(Jogador jogador, int indice) {
        return permitido(indice, p -> p.impedimentoParaVenderMelhoria(jogador));
    }

    public boolean podeVenderAoBanco(Jogador jogador, int indice) {
        return permitido(indice, p -> p.impedimentoParaVenderAoBanco(jogador));
    }

    /** Quanto o banco paga pela propriedade do jogador; 0 se a casa nao for dele. */
    public int valorDeVendaAoBanco(Jogador jogador, int indice) {
        return tabuleiro.propriedadeEm(indice)
                .filter(p -> p.dono().filter(d -> d == jogador).isPresent())
                .map(Propriedade::valorDeVendaAoBanco)
                .orElse(0);
    }

    private Propriedade exigir(int indice, Function<Propriedade, Optional<String>> regra) {
        Propriedade propriedade = tabuleiro.propriedadeEm(indice).orElseThrow(
                () -> new AcaoNaoPermitidaException("A casa " + indice + " nao e uma propriedade"));
        regra.apply(propriedade).ifPresent(motivo -> {
            throw new AcaoNaoPermitidaException(motivo);
        });
        return propriedade;
    }

    private boolean permitido(int indice, Function<Propriedade, Optional<String>> regra) {
        return tabuleiro.propriedadeEm(indice).map(regra).map(Optional::isEmpty).orElse(false);
    }
}
