package br.edu.ifpb.donodopedaco.dominio;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Participante da partida. Concentra o que depende apenas do proprio jogador (Information Expert). */
public class Jogador {

    private final String nome;
    private final String personagem;
    private final List<Propriedade> propriedades = new ArrayList<>();
    private int saldo;
    private int posicao;
    private boolean falido;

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

    public void receber(int valor) {
        exigirValorNaoNegativo(valor);
        saldo += valor;
    }

    /** Debita sem checar saldo: o tratamento de divida/falencia fica para um prompt futuro. */
    public void pagar(int valor) {
        exigirValorNaoNegativo(valor);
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

    public long quantidadeDe(Class<? extends Propriedade> tipo) {
        return propriedades.stream().filter(p -> p.getClass() == tipo).count();
    }

    public List<Propriedade> propriedades() {
        return Collections.unmodifiableList(propriedades);
    }

    public void declararFalido() {
        falido = true;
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
            throw new IllegalArgumentException("Valor nao pode ser negativo: " + valor);
        }
    }
}
