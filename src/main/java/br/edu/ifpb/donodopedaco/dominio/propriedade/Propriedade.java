package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.aluguel.PoliticaDeAluguel;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Casa;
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
            Jogador credor = dono;
            contexto.pagarAoJogador(jogador, credor, valor, () -> contexto.aluguelPago(jogador, credor, this, valor));
        }
    }

    boolean podeSerCompradaPor(Jogador jogador) {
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

    // --- melhorias e venda: por padrao a propriedade nao aceita melhorias; Terreno sobrescreve ---

    public Optional<GrupoDeTerrenos> grupoDeTerrenos() {
        return Optional.empty();
    }

    public int nivelDeMelhoria() {
        return 0;
    }

    public int custoDeMelhoria() {
        return 0;
    }

    void adicionarMelhoria() {
        throw new IllegalStateException("Esta propriedade nao aceita melhorias");
    }

    void removerMelhoria() {
        throw new IllegalStateException("Esta propriedade nao tem melhorias");
    }

    Optional<String> impedimentoParaConstruir(Jogador jogador) {
        return Optional.of("Somente terrenos aceitam melhorias");
    }

    Optional<String> impedimentoParaVenderMelhoria(Jogador jogador) {
        return Optional.of("Somente terrenos tem melhorias");
    }

    Optional<String> impedimentoParaVenderAoBanco(Jogador jogador) {
        return impedimentoDeDono(jogador);
    }

    /** O banco paga metade do preco de compra. */
    public int valorDeVendaAoBanco() {
        return preco / 2;
    }

    /** A propriedade fica sem dono e volta a ser comprável. */
    public void devolverAoBanco() {
        dono.removerPropriedade(this);
        dono = null;
    }

    public void transferirPara(Jogador novoDono) {
        dono.removerPropriedade(this);
        dono = novoDono;
        novoDono.adicionarPropriedade(this);
    }

    /** Remove as melhorias sem pagar nada (falencia). Propriedades sem melhorias nao fazem nada. */
    public void zerarMelhorias() {
    }

    /** Quanto a propriedade vale no patrimonio do dono: preco de compra mais as melhorias construidas. */
    public int valorPatrimonial() {
        return preco + nivelDeMelhoria() * custoDeMelhoria();
    }

    /** Motivo pelo qual o jogador nao pode entregar esta propriedade numa troca, ou vazio. */
    public Optional<String> impedimentoParaNegociar(Jogador jogador) {
        return impedimentoDeDono(jogador);
    }

    protected Optional<String> impedimentoDeDono(Jogador jogador) {
        if (dono != jogador) {
            return Optional.of(nome() + " nao pertence a " + jogador.nome());
        }
        return Optional.empty();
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
