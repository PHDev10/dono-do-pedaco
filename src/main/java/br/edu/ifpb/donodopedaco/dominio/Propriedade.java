package br.edu.ifpb.donodopedaco.dominio;

import java.util.Optional;

/** Casa que pode ser comprada. O calculo do aluguel e delegado a uma PoliticaDeAluguel. */
public abstract class Propriedade extends Casa {

    private final int preco;
    private final PoliticaDeAluguel politica;
    private Jogador dono;

    protected Propriedade(int indice, String nome, int preco, PoliticaDeAluguel politica) {
        super(indice, nome);
        this.preco = preco;
        this.politica = politica;
    }

    @Override
    public void aoParar(Jogador jogador, ContextoDaJogada contexto) {
        if (dono == null) {
            if (podeSerCompradaPor(jogador)) {
                contexto.ofertarCompra(this);
            }
        } else if (dono != jogador) {
            int valor = aluguel(contexto.somaDosDados());
            jogador.pagarA(dono, valor);
            contexto.aluguelPago(jogador, dono, this, valor);
        }
    }

    public boolean podeSerCompradaPor(Jogador jogador) {
        return dono == null && jogador.podePagar(preco);
    }

    public void comprarPor(Jogador jogador) {
        if (!podeSerCompradaPor(jogador)) {
            throw new IllegalStateException("Propriedade nao pode ser comprada: " + nome());
        }
        jogador.pagar(preco);
        dono = jogador;
        jogador.adicionarPropriedade(this);
    }

    public int aluguel(int somaDosDados) {
        return politica.calcular(this, somaDosDados);
    }

    @Override
    public int preco() {
        return preco;
    }

    @Override
    public Optional<Jogador> dono() {
        return Optional.ofNullable(dono);
    }
}
