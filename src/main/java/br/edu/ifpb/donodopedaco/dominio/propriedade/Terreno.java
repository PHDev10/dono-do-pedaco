package br.edu.ifpb.donodopedaco.dominio.propriedade;

import br.edu.ifpb.donodopedaco.dominio.aluguel.AluguelDeTerreno;
import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.Optional;

public class Terreno extends Propriedade {

    private final GrupoDeTerrenos grupo;
    private int nivel;

    public Terreno(int indice, String nome, GrupoDeTerrenos grupo, int preco, int aluguelBase,
                   int... alugueisComMelhorias) {
        super(indice, nome, preco, new AluguelDeTerreno(aluguelBase, alugueisComMelhorias));
        this.grupo = grupo;
    }

    @Override
    public TipoDeCasa tipo() {
        return TipoDeCasa.TERRENO;
    }

    @Override
    public String grupo() {
        return grupo.nome();
    }

    @Override
    public Optional<GrupoDeTerrenos> grupoDeTerrenos() {
        return Optional.of(grupo);
    }

    @Override
    public int nivelDeMelhoria() {
        return nivel;
    }

    @Override
    public int custoDeMelhoria() {
        return grupo.custoDeMelhoria();
    }

    @Override
    public void zerarMelhorias() {
        nivel = 0;
    }

    @Override
    void adicionarMelhoria() {
        nivel++;
    }

    @Override
    void removerMelhoria() {
        nivel--;
    }

    @Override
    Optional<String> impedimentoParaConstruir(Jogador jogador) {
        Optional<String> dono = impedimentoDeDono(jogador);
        if (dono.isPresent()) {
            return dono;
        }
        if (!grupo.completoPor(jogador)) {
            return Optional.of("Voce precisa ter todo o grupo " + grupo.nome() + " para construir");
        }
        if (nivel >= AluguelDeTerreno.NIVEIS_DE_MELHORIA) {
            return Optional.of(nome() + " ja tem hotel");
        }
        if (nivel > grupo.menorNivel()) {
            return Optional.of("Construcao uniforme: construa antes nos outros terrenos do grupo " + grupo.nome());
        }
        if (!jogador.podePagar(custoDeMelhoria())) {
            return Optional.of("Saldo insuficiente para construir (custo R$ " + custoDeMelhoria() + ")");
        }
        return Optional.empty();
    }

    @Override
    Optional<String> impedimentoParaVenderMelhoria(Jogador jogador) {
        Optional<String> dono = impedimentoDeDono(jogador);
        if (dono.isPresent()) {
            return dono;
        }
        if (nivel == 0) {
            return Optional.of(nome() + " nao tem melhorias");
        }
        if (nivel < grupo.maiorNivel()) {
            return Optional.of("Venda uniforme: venda antes no terreno de maior nivel do grupo " + grupo.nome());
        }
        return Optional.empty();
    }

    @Override
    public Optional<String> impedimentoParaNegociar(Jogador jogador) {
        Optional<String> dono = impedimentoDeDono(jogador);
        if (dono.isPresent()) {
            return dono;
        }
        if (grupo.temMelhorias()) {
            return Optional.of("Venda antes as melhorias do grupo " + grupo.nome() + " para negociar " + nome());
        }
        return Optional.empty();
    }

    @Override
    Optional<String> impedimentoParaVenderAoBanco(Jogador jogador) {
        Optional<String> dono = impedimentoDeDono(jogador);
        if (dono.isPresent()) {
            return dono;
        }
        if (grupo.temMelhorias()) {
            return Optional.of("Venda antes as melhorias do grupo " + grupo.nome());
        }
        return Optional.empty();
    }
}
