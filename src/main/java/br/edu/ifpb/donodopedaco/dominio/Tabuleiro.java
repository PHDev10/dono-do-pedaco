package br.edu.ifpb.donodopedaco.dominio;

import java.util.Collections;
import java.util.List;

/** Cria as 28 casas (Creator) e responde por indice. Veja docs/CONTRATO.md para a tabela. */
public class Tabuleiro {

    private static final int TOTAL_DE_EMPRESAS = 3;

    private final Baralho baralho;
    private final List<Casa> casas;

    public Tabuleiro() {
        this(new Baralho(new CartasPadrao().criar(), new EmbaralhadorAleatorio()));
    }

    public Tabuleiro(Baralho baralho) {
        this.baralho = baralho;
        this.casas = List.of(
                new CasaInicio(0, "Início"),
                new Terreno(1, "Alto do Mateus", "Marrom", 60, 4),
                new Terreno(2, "Mandacaru", "Marrom", 60, 4),
                new CasaSorteOuReves(3, "Sorte ou Revés", baralho),
                empresa(4, "Companhia de Água do Brejo"),
                new EstabelecimentoComercial(5, "Feira Central de Guarabira", 200, 25),
                new Terreno(6, "Cristo Redentor", "Azul-claro", 100, 8),
                new CasaPrisao(7, "Prisão (visita)"),
                new Terreno(8, "Mangabeira", "Azul-claro", 100, 8),
                new CasaImposto(9, "Imposto de Renda", 200),
                new Terreno(10, "Bancários", "Azul-claro", 120, 10),
                empresa(11, "Energia do Sertão"),
                new CasaSorteOuReves(12, "Sorte ou Revés", baralho),
                new Terreno(13, "Manaíra", "Rosa", 160, 12),
                new CasaDescanso(14, "Descanso"),
                new Terreno(15, "Tambaú", "Rosa", 160, 12),
                new EstabelecimentoComercial(16, "Mercado Central de Campina Grande", 200, 25),
                new Terreno(17, "Cabo Branco", "Rosa", 180, 14),
                empresa(18, "Telefonia do Cariri"),
                new CasaSorteOuReves(19, "Sorte ou Revés", baralho),
                new Terreno(20, "Praia do Jacaré", "Laranja", 220, 18),
                new CasaVaParaPrisao(21, "Vá para a Prisão"),
                new Terreno(22, "Praia de Intermares", "Laranja", 220, 18),
                new EstabelecimentoComercial(23, "Mangabeira Shopping", 200, 25),
                new Terreno(24, "Praia de Tambaba", "Laranja", 240, 20),
                new CasaImposto(25, "Taxa de Luxo", 100),
                new EstabelecimentoComercial(26, "Casa do Artesão", 200, 25),
                new Terreno(27, "Valentina", "Marrom", 80, 6));
    }

    private Empresa empresa(int indice, String nome) {
        return new Empresa(indice, nome, 150, new AluguelPorDados(4, 10, TOTAL_DE_EMPRESAS));
    }

    public Casa casaEm(int indice) {
        if (indice < 0 || indice >= casas.size()) {
            throw new IllegalArgumentException("Indice de casa invalido: " + indice);
        }
        return casas.get(indice);
    }

    public int indiceDaPrisao() {
        return casas.stream().filter(c -> c.tipo() == TipoDeCasa.PRISAO).findFirst().orElseThrow().indice();
    }

    public Baralho baralho() {
        return baralho;
    }

    public int tamanho() {
        return casas.size();
    }

    public List<Casa> casas() {
        return Collections.unmodifiableList(casas);
    }
}
