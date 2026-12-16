package br.edu.ifpb.donodopedaco.ui.dialogos;

import br.edu.ifpb.donodopedaco.controle.JogadorInicial;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoComLimite;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoDeFim;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Valida o que foi digitado no diálogo inicial e monta a configuração (sem Swing, fácil de testar). */
public class FormularioDeInicio {

    private static final int MAXIMO_DE_CARACTERES = 18;

    public ConfiguracaoDaPartida montar(List<String> nomes, List<String> personagens, boolean comLimite,
                                        String rodadas) {
        List<JogadorInicial> jogadores = new ArrayList<>();
        Set<String> usados = new HashSet<>();
        for (int i = 0; i < nomes.size(); i++) {
            String nome = exigirTexto("nome", nomes.get(i), i + 1);
            if (!usados.add(nome.toLowerCase())) {
                throw new IllegalArgumentException("Nome repetido: " + nome + ".");
            }
            jogadores.add(new JogadorInicial(nome, exigirTexto("personagem", personagens.get(i), i + 1)));
        }
        return new ConfiguracaoDaPartida(jogadores, modo(comLimite, rodadas));
    }

    private String exigirTexto(String campo, String digitado, int jogador) {
        String texto = digitado.trim();
        if (texto.isEmpty()) {
            throw new IllegalArgumentException("Preencha o " + campo + " do jogador " + jogador + ".");
        }
        if (texto.length() > MAXIMO_DE_CARACTERES) {
            throw new IllegalArgumentException("O " + campo + " do jogador " + jogador + " deve ter no máximo "
                    + MAXIMO_DE_CARACTERES + " caracteres.");
        }
        return texto;
    }

    private ModoDeFim modo(boolean comLimite, String rodadas) {
        if (!comLimite) {
            return new ModoSemLimite();
        }
        String erro = "O número de rodadas deve ser um inteiro maior ou igual a 1.";
        int limite;
        try {
            limite = Integer.parseInt(rodadas.trim());
        } catch (NumberFormatException semNumero) {
            throw new IllegalArgumentException(erro);
        }
        if (limite < 1) {
            throw new IllegalArgumentException(erro);
        }
        return new ModoComLimite(limite);
    }
}
