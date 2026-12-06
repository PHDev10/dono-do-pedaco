package br.edu.ifpb.donodopedaco.controle;

import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.DividaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaPropriedade;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.AcaoNaoPermitidaException;
import br.edu.ifpb.donodopedaco.dominio.tabuleiro.TipoDeCasa;
import java.util.List;
import java.util.Random;

/**
 * Bot simples para a simulacao: decide uma acao por passo usando somente a API publica do controlador.
 * As unicas excecoes toleradas sao as de regra (AcaoNaoPermitidaException) em propostas e respostas.
 */
class JogadorAutomatico {

    private static final int TOTAL_DE_CASAS = 28;
    private static final int SALDO_DE_RICO = 3000;

    private final ControladorDaPartida c;
    private final Random sorteio;

    JogadorAutomatico(ControladorDaPartida controlador, Random sorteio) {
        this.c = controlador;
        this.sorteio = sorteio;
    }

    /** Executa uma acao; devolve false quando a partida ja terminou. */
    boolean passo() {
        switch (c.faseAtual()) {
            case AGUARDANDO_DADOS -> antesDeLancar();
            case AGUARDANDO_DECISAO_DE_COMPRA -> decidirCompra();
            case AGUARDANDO_FIM_DO_TURNO -> depoisDaJogada();
            case AGUARDANDO_QUITACAO -> resolverDivida();
            case AGUARDANDO_RESPOSTA_DE_PROPOSTA -> responderProposta();
            case FIM_DE_PARTIDA -> {
                return false;
            }
        }
        return true;
    }

    private void antesDeLancar() {
        JogadorVisao vez = c.jogadorDaVez();
        boolean negociou = sorteio.nextInt(6) == 0 && c.podeNegociar()
                && (tentarCompletarGrupo(vez) || (vez.saldo() > SALDO_DE_RICO && tentarEsvaziarOAdversario(vez)));
        if (negociou) {
            return; // a proposta mudou a fase; o proximo passo responde
        }
        construirTudo();
        vez = c.jogadorDaVez(); // a visao e um retrato: o saldo mudou ao construir
        if (vez.preso()) {
            if (vez.cartasDeSaida() > 0) {
                c.usarCartaDeSaida();
            } else if (sorteio.nextInt(100) < 30 && vez.saldo() >= 50) {
                c.pagarFianca();
            }
        }
        c.lancarDados();
    }

    private void decidirCompra() {
        if (sorteio.nextInt(100) < 85) {
            c.comprarPropriedade();
        } else {
            c.recusarCompra();
        }
    }

    private void depoisDaJogada() {
        construirTudo();
        c.encerrarTurno();
    }

    private void construirTudo() {
        for (int casa = 0; casa < TOTAL_DE_CASAS; casa++) {
            while (c.podeConstruir(casa)) {
                c.construir(casa);
            }
        }
    }

    /** Em divida: vende melhorias, depois propriedades, e declara falencia se nada mais ajuda. */
    private void resolverDivida() {
        DividaVisao divida = c.dividaPendente().orElseThrow();
        if (c.jogadorDaVez().saldo() >= divida.valor()) {
            c.quitarDivida();
            return;
        }
        for (int casa = 0; casa < TOTAL_DE_CASAS; casa++) {
            if (c.podeVenderMelhoria(casa)) {
                c.venderMelhoria(casa);
                return;
            }
        }
        for (int casa = 0; casa < TOTAL_DE_CASAS; casa++) {
            if (c.podeVenderAoBanco(casa)) {
                c.venderAoBanco(casa);
                return;
            }
        }
        c.declararFalencia();
    }

    private void responderProposta() {
        PropostaVisao proposta = c.propostaPendente().orElseThrow();
        try {
            if (sorteio.nextInt(100) < 60) {
                c.aceitarProposta(proposta.destinatario());
            } else {
                c.recusarProposta(proposta.destinatario());
            }
        } catch (AcaoNaoPermitidaException revalidacaoFalhou) {
            // esperado: o estado mudou e a proposta foi cancelada pelo dominio
        }
    }

    /** Tenta comprar de outro jogador um terreno de um grupo em que ja tem terreno, pagando o dobro. */
    private boolean tentarCompletarGrupo(JogadorVisao vez) {
        List<CasaVisao> casas = c.casas();
        for (CasaVisao minha : casas) {
            if (minha.tipo() != TipoDeCasa.TERRENO || !vez.nome().equals(minha.dono())) {
                continue;
            }
            for (CasaVisao alvo : casas) {
                boolean mesmoGrupo = alvo.tipo() == TipoDeCasa.TERRENO && alvo.grupo().equals(minha.grupo());
                if (mesmoGrupo && alvo.dono() != null && !alvo.dono().equals(vez.nome())
                        && alvo.nivelDeMelhoria() == 0 && vez.saldo() > alvo.preco() * 2) {
                    return proporCompra(alvo);
                }
            }
        }
        return false;
    }

    /**
     * Jogador rico vende uma propriedade barata por quase todo o dinheiro do adversario mais rico,
     * o que evita partidas eternas entre dois jogadores milionarios no modo sem limite.
     */
    private boolean tentarEsvaziarOAdversario(JogadorVisao vez) {
        JogadorVisao alvo = c.jogadores().stream()
                .filter(j -> !j.falido() && !j.nome().equals(vez.nome()))
                .max((a, b) -> Integer.compare(a.saldo(), b.saldo()))
                .orElse(null);
        CasaVisao minha = c.casas().stream()
                .filter(k -> vez.nome().equals(k.dono()) && k.nivelDeMelhoria() == 0)
                .findFirst().orElse(null);
        if (alvo == null || minha == null || alvo.saldo() < 2) {
            return false;
        }
        try {
            c.proporTroca(alvo.nome(), List.of(new OfertaPropriedade(minha.indice())),
                    List.of(new OfertaDinheiro(alvo.saldo() * 9 / 10)));
            return true;
        } catch (AcaoNaoPermitidaException regraRecusou) {
            return false;
        }
    }

    private boolean proporCompra(CasaVisao alvo) {
        try {
            c.proporTroca(alvo.dono(), List.of(new OfertaDinheiro(alvo.preco() * 2)),
                    List.of(new OfertaPropriedade(alvo.indice())));
            return true;
        } catch (AcaoNaoPermitidaException regraRecusou) {
            return false; // esperado: por exemplo grupo com melhorias ou destinatario sem a propriedade
        }
    }
}
