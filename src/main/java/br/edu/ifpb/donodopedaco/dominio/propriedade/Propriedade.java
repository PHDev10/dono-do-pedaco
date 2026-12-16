package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.aluguel.PoliticaDeAluguel;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.partida.ContextoDaJogada;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.Casa;
import java.util.Optional;

/**
 * Casa que pode ser comprada. O calculo do aluguel e delegado a uma PoliticaDeAluguel.
 *
 * <p>Os quatro metodos {@code impedimentoPara...} sao Template Method: o esqueleto, que e {@code final},
 * confere o que vale para toda propriedade (se o tipo aceita melhorias e quem e o dono) e so entao chama o
 * gancho {@code impedimentoEspecificoPara...}, onde a subclasse acrescenta as proprias regras.
 */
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

    @Override
    public Optional<Propriedade> comoPropriedade() {
        return Optional.of(this);
    }

    boolean podeSerCompradaPor(Jogador jogador) {
        return dono == null && jogador.podePagar(preco);
    }

    public void comprarPor(Jogador jogador) {
        if (!podeSerCompradaPor(jogador)) {
            throw new IllegalStateException("Propriedade não pode ser comprada: " + nome());
        }
        jogador.pagar(preco);
        dono = jogador;
        jogador.adicionarPropriedade(this);
    }

    // --- melhorias e venda: por padrao a propriedade não aceita melhorias; Terreno sobrescreve ---

    boolean aceitaMelhorias() {
        return false;
    }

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
        throw new IllegalStateException("Esta propriedade não aceita melhorias");
    }

    void removerMelhoria() {
        throw new IllegalStateException("Esta propriedade não tem melhorias");
    }

    final Optional<String> impedimentoParaConstruir(Jogador jogador) {
        if (!aceitaMelhorias()) {
            return Optional.of("Somente terrenos aceitam melhorias");
        }
        return impedimentoDeDono(jogador).or(() -> impedimentoEspecificoParaConstruir(jogador));
    }

    final Optional<String> impedimentoParaVenderMelhoria(Jogador jogador) {
        if (!aceitaMelhorias()) {
            return Optional.of("Somente terrenos têm melhorias");
        }
        return impedimentoDeDono(jogador).or(this::impedimentoEspecificoParaVenderMelhoria);
    }

    final Optional<String> impedimentoParaVenderAoBanco(Jogador jogador) {
        return impedimentoDeDono(jogador).or(this::impedimentoEspecificoParaVenderAoBanco);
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
    public final Optional<String> impedimentoParaNegociar(Jogador jogador) {
        return impedimentoDeDono(jogador).or(this::impedimentoEspecificoParaNegociar);
    }

    // --- ganchos: so sao chamados depois que o esqueleto conferiu o dono; por padrao nada impede ---

    Optional<String> impedimentoEspecificoParaConstruir(Jogador jogador) {
        return Optional.empty();
    }

    Optional<String> impedimentoEspecificoParaVenderMelhoria() {
        return Optional.empty();
    }

    Optional<String> impedimentoEspecificoParaNegociar() {
        return Optional.empty();
    }

    Optional<String> impedimentoEspecificoParaVenderAoBanco() {
        return Optional.empty();
    }

    private Optional<String> impedimentoDeDono(Jogador jogador) {
        if (dono != jogador) {
            return Optional.of(nome() + " não pertence a " + jogador.nome());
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
