package br.edu.ifpb.donodopedaco.dominio.tabuleiro;

import br.edu.ifpb.donodopedaco.dominio.aluguel.AluguelPorDados;
import br.edu.ifpb.donodopedaco.dominio.carta.Baralho;
import br.edu.ifpb.donodopedaco.dominio.carta.CartasPadrao;
import br.edu.ifpb.donodopedaco.dominio.carta.EmbaralhadorAleatorio;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Empresa;
import br.edu.ifpb.donodopedaco.dominio.propriedade.EstabelecimentoComercial;
import br.edu.ifpb.donodopedaco.dominio.propriedade.GrupoDeTerrenos;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Propriedade;
import br.edu.ifpb.donodopedaco.dominio.propriedade.Terreno;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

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
        GrupoDeTerrenos marrom = new GrupoDeTerrenos("Marrom", 50);
        GrupoDeTerrenos azulClaro = new GrupoDeTerrenos("Azul-claro", 50);
        GrupoDeTerrenos rosa = new GrupoDeTerrenos("Rosa", 100);
        GrupoDeTerrenos laranja = new GrupoDeTerrenos("Laranja", 100);
        this.casas = List.of(
                new CasaInicio(0, "Início"),
                terreno(marrom, 1, "Alto do Mateus", 60, 4, 10, 30, 90, 160, 250),
                terreno(marrom, 2, "Mandacaru", 60, 4, 20, 60, 180, 320, 450),
                new CasaSorteOuReves(3, "Sorte ou Revés", baralho),
                empresa(4, "Companhia de Água do Brejo"),
                new EstabelecimentoComercial(5, "Feira Central de Guarabira", 200, 25),
                terreno(azulClaro, 6, "Cristo Redentor", 100, 8, 30, 90, 270, 400, 550),
                new CasaPrisao(7, "Prisão (visita)"),
                terreno(azulClaro, 8, "Mangabeira", 100, 8, 30, 90, 270, 400, 550),
                new CasaImposto(9, "Imposto de Renda", 200),
                terreno(azulClaro, 10, "Bancários", 120, 10, 40, 100, 300, 450, 600),
                empresa(11, "Energia do Sertão"),
                new CasaSorteOuReves(12, "Sorte ou Revés", baralho),
                terreno(rosa, 13, "Manaíra", 160, 12, 55, 170, 515, 715, 855),
                new CasaDescanso(14, "Descanso"),
                terreno(rosa, 15, "Tambaú", 160, 12, 55, 170, 515, 715, 855),
                new EstabelecimentoComercial(16, "Mercado Central de Campina Grande", 200, 25),
                terreno(rosa, 17, "Cabo Branco", 180, 14, 70, 205, 565, 790, 1015),
                empresa(18, "Telefonia do Cariri"),
                new CasaSorteOuReves(19, "Sorte ou Revés", baralho),
                terreno(laranja, 20, "Praia do Jacaré", 220, 18, 85, 245, 670, 915, 1160),
                new CasaVaParaPrisao(21, "Vá para a Prisão"),
                terreno(laranja, 22, "Praia de Intermares", 220, 18, 85, 245, 670, 915, 1160),
                new EstabelecimentoComercial(23, "Mangabeira Shopping", 200, 25),
                terreno(laranja, 24, "Praia de Tambaba", 240, 20, 95, 265, 720, 960, 1200),
                new CasaImposto(25, "Taxa de Luxo", 100),
                new EstabelecimentoComercial(26, "Casa do Artesão", 200, 25),
                terreno(marrom, 27, "Valentina", 80, 6, 25, 80, 240, 425, 600));
    }

    private Terreno terreno(GrupoDeTerrenos grupo, int indice, String nome, int preco, int aluguelBase,
                            int... alugueisComMelhorias) {
        Terreno terreno = new Terreno(indice, nome, grupo, preco, aluguelBase, alugueisComMelhorias);
        grupo.adicionar(terreno);
        return terreno;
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

    /** A casa como propriedade, ou vazio se a casa nao puder ser comprada. */
    public Optional<Propriedade> propriedadeEm(int indice) {
        return casaEm(indice) instanceof Propriedade propriedade ? Optional.of(propriedade) : Optional.empty();
    }

    public int tamanho() {
        return casas.size();
    }

    public List<Casa> casas() {
        return Collections.unmodifiableList(casas);
    }
}
