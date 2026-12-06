package br.edu.ifpb.donodopedaco.dominio.partida;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import java.util.List;
import java.util.function.Consumer;

/** Contexto entregue as casas e cartas, valido apenas para uma jogada. */
class JogadaEmAndamento implements ContextoDaJogada {

    private final int somaDosDados;
    private final Consumer<Propriedade> aoOfertar;
    private final ServicosDaJogada servicos;

    JogadaEmAndamento(int somaDosDados, Consumer<Propriedade> aoOfertar, ServicosDaJogada servicos) {
        this.somaDosDados = somaDosDados;
        this.aoOfertar = aoOfertar;
        this.servicos = servicos;
    }

    /** Aplica o deslocamento ja feito pelo jogador (bonus, evento e efeito da casa de chegada). */
    void chegar(Jogador jogador, int origem, boolean voltaCompleta) {
        servicos.chegarEm(jogador, origem, voltaCompleta, this);
    }

    @Override
    public int somaDosDados() {
        return somaDosDados;
    }

    @Override
    public void ofertarCompra(Propriedade propriedade) {
        aoOfertar.accept(propriedade);
    }

    @Override
    public void aluguelPago(Jogador pagador, Jogador dono, Propriedade propriedade, int valor) {
        servicos.eventos().aluguelPago(pagador, dono, propriedade, valor);
    }

    @Override
    public void impostoPago(Jogador jogador, int valor) {
        servicos.eventos().impostoPago(jogador, valor);
    }

    @Override
    public void pagarAoJogador(Jogador devedor, Jogador credor, int valor, Runnable aoPagar) {
        servicos.dividas().pagarAoJogador(devedor, credor, valor, aoPagar);
    }

    @Override
    public void pagarAoBanco(Jogador devedor, int valor, Runnable aoPagar) {
        servicos.dividas().pagarAoBanco(devedor, valor, aoPagar);
    }

    @Override
    public void saldoAlterado(Jogador jogador) {
        servicos.eventos().saldoAlterado(jogador);
    }

    @Override
    public void cartaSacada(Jogador jogador, String texto) {
        servicos.eventos().cartaSacada(jogador, texto);
    }

    @Override
    public void enviarParaPrisao(Jogador jogador, String motivo) {
        servicos.prisao().enviar(jogador, motivo);
    }

    @Override
    public void avancarAte(Jogador jogador, int destino) {
        int origem = jogador.posicao();
        jogador.irPara(destino);
        chegar(jogador, origem, destino < origem);
    }

    @Override
    public void recuar(Jogador jogador, int casas) {
        int origem = jogador.posicao();
        jogador.irPara(Math.floorMod(origem - casas, servicos.tabuleiro().tamanho()));
        chegar(jogador, origem, false);
    }

    @Override
    public List<Jogador> outrosJogadores(Jogador jogador) {
        return servicos.jogadores().stream().filter(j -> j != jogador && !j.falido()).toList();
    }
}
