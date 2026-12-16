package br.edu.ifpb.donodopedaco.ui.apresentacao;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Transforma as visões da partida no que cada casa deve mostrar (separa apresentação de desenho). */
public class ApresentacaoDoTabuleiro {

    private final TextosDaInterface textos = new TextosDaInterface();
    private final PaletaDoTabuleiro paleta = new PaletaDoTabuleiro();

    /** {@code jogadorDaVez} pode ser nulo (partida encerrada): ninguém fica destacado. */
    public List<DescricaoDaCasa> descrever(List<CasaVisao> casas, List<JogadorVisao> jogadores,
                                           JogadorVisao jogadorDaVez) {
        return casas.stream().map(casa -> descrever(casa, jogadores, jogadorDaVez)).toList();
    }

    private DescricaoDaCasa descrever(CasaVisao casa, List<JogadorVisao> jogadores, JogadorVisao daVez) {
        List<FichaDeJogador> fichas = fichas(casa.indice(), jogadores, daVez);
        Color faixa = casa.tipo() == TipoDeCasa.TERRENO ? paleta.grupo(casa.grupo()) : null;
        return new DescricaoDaCasa(casa.indice(), casa.nome(), paleta.fundo(casa.tipo()), faixa,
                casa.dono(), corDoDono(casa.dono(), jogadores), marcaDeNivel(casa.nivelDeMelhoria()),
                fichas, dica(casa, fichas));
    }

    /** Fichas na ordem de cadastro; jogador falido não aparece. */
    private List<FichaDeJogador> fichas(int indiceDaCasa, List<JogadorVisao> jogadores, JogadorVisao daVez) {
        List<FichaDeJogador> fichas = new ArrayList<>();
        for (int i = 0; i < jogadores.size(); i++) {
            JogadorVisao jogador = jogadores.get(i);
            if (!jogador.falido() && jogador.posicao() == indiceDaCasa) {
                boolean vez = daVez != null && daVez.nome().equals(jogador.nome());
                fichas.add(new FichaDeJogador(inicial(jogador.nome()), jogador.nome(), paleta.jogador(i),
                        jogador.preso(), vez));
            }
        }
        return List.copyOf(fichas);
    }

    private String inicial(String nome) {
        return nome.substring(0, nome.offsetByCodePoints(0, 1)).toUpperCase();
    }

    private Color corDoDono(String dono, List<JogadorVisao> jogadores) {
        return IntStream.range(0, jogadores.size())
                .filter(i -> jogadores.get(i).nome().equals(dono))
                .mapToObj(paleta::jogador)
                .findFirst()
                .orElse(null);
    }

    private String marcaDeNivel(int nivel) {
        if (nivel <= 0) {
            return "";
        }
        return nivel >= 5 ? "Hotel" : "C" + nivel;
    }

    private String dica(CasaVisao casa, List<FichaDeJogador> fichas) {
        StringBuilder dica = new StringBuilder("<html><b>").append(escapar(casa.nome())).append("</b><br>")
                .append("Casa ").append(casa.indice()).append(" · ").append(textos.tipo(casa.tipo()));
        if (casa.tipo() == TipoDeCasa.TERRENO) {
            dica.append(" (grupo ").append(escapar(casa.grupo())).append(")");
        }
        if (casa.preco() > 0) {
            dica.append("<br>Preço: R$ ").append(casa.preco());
            dica.append("<br>Dono: ").append(casa.dono() == null ? "sem dono" : escapar(casa.dono()));
        }
        if (casa.nivelDeMelhoria() > 0) {
            dica.append("<br>Melhoria: ").append(textos.melhoria(casa.nivelDeMelhoria()));
        }
        if (!fichas.isEmpty()) {
            dica.append("<br>Aqui: ")
                    .append(fichas.stream().map(this::descreverFicha).collect(Collectors.joining(", ")));
        }
        return dica.append("</html>").toString();
    }

    private String descreverFicha(FichaDeJogador ficha) {
        return escapar(ficha.nome()) + (ficha.preso() ? " (preso)" : "") + (ficha.daVez() ? " (da vez)" : "");
    }

    private String escapar(String texto) {
        return texto.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
