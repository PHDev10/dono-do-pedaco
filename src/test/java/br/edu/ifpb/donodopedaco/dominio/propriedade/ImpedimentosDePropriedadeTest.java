package br.edu.ifpb.donodopedaco.dominio.propriedade;

import static org.junit.jupiter.api.Assertions.assertEquals;

import br.edu.ifpb.donodopedaco.dominio.aluguel.AluguelPorDados;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/** Fixa o que cada tipo de propriedade responde nas quatro operações que podem ser impedidas. */
public class ImpedimentosDePropriedadeTest {

    private static final Optional<String> PERMITIDO = Optional.empty();

    private final Jogador ana = new Jogador("Ana", "x", 1500);
    private final Jogador bruno = new Jogador("Bruno", "y", 1500);
    private final GrupoDeTerrenos grupo = new GrupoDeTerrenos("Marrom", 50);
    private final Terreno primeiro = terreno(1, "Primeiro");
    private final Terreno segundo = terreno(2, "Segundo");

    @Test
    void terrenoSemDonoOuDeOutroRecusaAsQuatroOperacoes() {
        segundo.comprarPor(bruno);

        for (Terreno terreno : List.of(primeiro, segundo)) {
            Optional<String> naoPertence = Optional.of(terreno.nome() + " não pertence a Ana");
            assertEquals(naoPertence, terreno.impedimentoParaConstruir(ana));
            assertEquals(naoPertence, terreno.impedimentoParaVenderMelhoria(ana));
            assertEquals(naoPertence, terreno.impedimentoParaNegociar(ana));
            assertEquals(naoPertence, terreno.impedimentoParaVenderAoBanco(ana));
        }
    }

    @Test
    void terrenoDoDonoRespondePelasRegrasDeGrupo() {
        primeiro.comprarPor(ana);
        assertEquals(Optional.of("Você precisa ter todo o grupo Marrom para construir"),
                primeiro.impedimentoParaConstruir(ana));
        segundo.comprarPor(ana);

        assertEquals(PERMITIDO, primeiro.impedimentoParaConstruir(ana));
        assertEquals(Optional.of("Primeiro não tem melhorias"), primeiro.impedimentoParaVenderMelhoria(ana));
        assertEquals(PERMITIDO, primeiro.impedimentoParaNegociar(ana));
        assertEquals(PERMITIDO, primeiro.impedimentoParaVenderAoBanco(ana));

        primeiro.adicionarMelhoria();

        assertEquals(PERMITIDO, primeiro.impedimentoParaVenderMelhoria(ana));
        assertEquals(Optional.of("Venda antes as melhorias do grupo Marrom para negociar Segundo"),
                segundo.impedimentoParaNegociar(ana));
        assertEquals(Optional.of("Venda antes as melhorias do grupo Marrom"),
                segundo.impedimentoParaVenderAoBanco(ana));
    }

    @Test
    void comercialEEmpresaNuncaTemMelhoriasMesmoSemDono() {
        for (Propriedade propriedade : List.of(comercial(), empresa())) {
            assertSemMelhorias(propriedade, ana);
        }
    }

    @Test
    void comercialEEmpresaDeOutroOuSemDonoNaoPodemSerNegociadasNemVendidas() {
        for (Propriedade propriedade : List.of(comercial(), empresa())) {
            Optional<String> naoPertence = Optional.of(propriedade.nome() + " não pertence a Ana");
            assertEquals(naoPertence, propriedade.impedimentoParaNegociar(ana));
            assertEquals(naoPertence, propriedade.impedimentoParaVenderAoBanco(ana));
            propriedade.comprarPor(bruno);
            assertEquals(naoPertence, propriedade.impedimentoParaNegociar(ana));
            assertEquals(naoPertence, propriedade.impedimentoParaVenderAoBanco(ana));
            assertSemMelhorias(propriedade, ana);
        }
    }

    @Test
    void comercialEEmpresaDoDonoPodemSerNegociadasEVendidas() {
        for (Propriedade propriedade : List.of(comercial(), empresa())) {
            propriedade.comprarPor(ana);

            assertEquals(PERMITIDO, propriedade.impedimentoParaNegociar(ana));
            assertEquals(PERMITIDO, propriedade.impedimentoParaVenderAoBanco(ana));
            assertSemMelhorias(propriedade, ana);
        }
    }

    private void assertSemMelhorias(Propriedade propriedade, Jogador jogador) {
        assertEquals(Optional.of("Somente terrenos aceitam melhorias"),
                propriedade.impedimentoParaConstruir(jogador));
        assertEquals(Optional.of("Somente terrenos têm melhorias"),
                propriedade.impedimentoParaVenderMelhoria(jogador));
    }

    private Terreno terreno(int indice, String nome) {
        Terreno terreno = new Terreno(indice, nome, grupo, 60, 4, 10, 30, 90, 160, 250);
        grupo.adicionar(terreno);
        return terreno;
    }

    private Propriedade comercial() {
        return new EstabelecimentoComercial(5, "Feira", 200, 25);
    }

    private Propriedade empresa() {
        return new Empresa(4, "Companhia", 150, new AluguelPorDados(4, 10, 3));
    }
}
