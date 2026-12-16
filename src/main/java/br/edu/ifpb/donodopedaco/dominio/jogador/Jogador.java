package br.edu.ifpb.donodopedaco.dominio.jogador;

import br.edu.ifpb.donodopedaco.dominio.carta.Carta;
import br.edu.ifpb.donodopedaco.dominio.dados.ResultadoDosDados;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Participante da partida. Concentra o que depende apenas do proprio jogador (Information Expert). */
public class Jogador {

    private final String nome;
    private final String personagem;
    private final List<Propriedade> propriedades = new ArrayList<>();
    private final List<Carta> cartasDeSaida = new ArrayList<>();
    private EstadoDoJogador estado = new EstadoLivre();
    private int saldo;
    private int posicao;
    private boolean falido;
    private int rodadaDaFalencia;

    public Jogador(String nome, String personagem, int saldoInicial) {
        this.nome = nome;
        this.personagem = personagem;
        this.saldo = saldoInicial;
    }

    /** Avanca no tabuleiro circular; devolve true se passou ou caiu no Inicio (volta completa). */
    public boolean mover(int passos, int tamanhoDoTabuleiro) {
        int destino = posicao + passos;
        posicao = destino % tamanhoDoTabuleiro;
        return destino >= tamanhoDoTabuleiro;
    }

    /** So muda a posicao; o bonus de volta, quando vale, e pago por quem chamou (ServicosDaJogada). */
    public void irPara(int novaPosicao) {
        posicao = novaPosicao;
    }

    public void receber(int valor) {
        exigirValorNaoNegativo(valor);
        saldo += valor;
    }

    /** Nunca deixa o saldo negativo: quem nao pode pagar contrai uma divida (GestaoDeDividas). */
    public void pagar(int valor) {
        exigirValorNaoNegativo(valor);
        if (valor > saldo) {
            throw new IllegalStateException(nome + " não tem saldo para pagar R$ " + valor);
        }
        saldo -= valor;
    }

    public void pagarA(Jogador destinatario, int valor) {
        pagar(valor);
        destinatario.receber(valor);
    }

    public boolean podePagar(int valor) {
        return saldo >= valor;
    }

    public void adicionarPropriedade(Propriedade propriedade) {
        propriedades.add(propriedade);
    }

    public void removerPropriedade(Propriedade propriedade) {
        propriedades.remove(propriedade);
    }

    public long quantidadeDe(TipoDeCasa tipo) {
        return propriedades.stream().filter(p -> p.tipo() == tipo).count();
    }

    public List<Propriedade> propriedades() {
        return Collections.unmodifiableList(propriedades);
    }

    // --- prisao (State) ---

    public boolean preso() {
        return estado.preso();
    }

    public void prender() {
        estado = new EstadoPreso();
    }

    void liberar() {
        estado = new EstadoLivre();
    }

    /** Pergunta ao estado atual se o lancamento faz o jogador andar. */
    public boolean podeAndarCom(ResultadoDosDados resultado, SaidaDaPrisao saida) {
        return estado.aoLancar(this, resultado, saida);
    }

    public boolean podePagarFianca() {
        return estado.podePagarFianca(this);
    }

    public boolean podeUsarCartaDeSaida() {
        return estado.podeUsarCartaDeSaida(this);
    }

    public void pagarFianca(SaidaDaPrisao saida) {
        estado.pagarFianca(this, saida);
    }

    public void usarCartaDeSaida(SaidaDaPrisao saida) {
        estado.usarCartaDeSaida(this, saida);
    }

    public void guardarCartaDeSaida(Carta carta) {
        cartasDeSaida.add(carta);
    }

    boolean temCartaDeSaida() {
        return !cartasDeSaida.isEmpty();
    }

    Carta retirarCartaDeSaida() {
        if (!temCartaDeSaida()) {
            throw new IllegalStateException(nome + " não tem carta de saída da Prisão");
        }
        return cartasDeSaida.remove(cartasDeSaida.size() - 1);
    }

    public int quantidadeDeCartasDeSaida() {
        return cartasDeSaida.size();
    }

    public void declararFalido(int rodada) {
        falido = true;
        rodadaDaFalencia = rodada;
    }

    /** Falencia: o saldo sai do jogador (quem recebe e decidido por quem chama). */
    public int entregarSaldo() {
        int entregue = saldo;
        saldo = 0;
        return entregue;
    }

    /** Entrega as ultimas n cartas de Saida livre (negociacao); o chamador valida a quantidade antes. */
    public List<Carta> entregarCartasDeSaida(int quantidade) {
        List<Carta> ultimas = cartasDeSaida.subList(cartasDeSaida.size() - quantidade, cartasDeSaida.size());
        List<Carta> entregues = List.copyOf(ultimas);
        ultimas.clear();
        return entregues;
    }

    public List<Carta> entregarCartasDeSaida() {
        List<Carta> entregues = List.copyOf(cartasDeSaida);
        cartasDeSaida.clear();
        return entregues;
    }

    /** Saldo + preco de compra das propriedades + custo das melhorias construidas. */
    public int patrimonio() {
        return saldo + propriedades.stream().mapToInt(Propriedade::valorPatrimonial).sum();
    }

    public int rodadaDaFalencia() {
        return rodadaDaFalencia;
    }

    public String nome() {
        return nome;
    }

    public String personagem() {
        return personagem;
    }

    public int saldo() {
        return saldo;
    }

    public int posicao() {
        return posicao;
    }

    public boolean falido() {
        return falido;
    }

    private void exigirValorNaoNegativo(int valor) {
        if (valor < 0) {
            throw new IllegalArgumentException("Valor não pode ser negativo: " + valor);
        }
    }
}
