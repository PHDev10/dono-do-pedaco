package br.edu.ifpb.donodopedaco.dominio.carta;

import java.util.ArrayList;
import java.util.List;

/** As 14 cartas do jogo (textos originais). Os indices de destino seguem docs/CONTRATO.md. */
public class CartasPadrao {

    public List<Carta> criar() {
        List<Carta> cartas = new ArrayList<>();
        cartas.add(new CartaReceber("Seu primo do sítio mandou uma cesta de macaxeira e queijo coalho. "
                + "Você vendeu tudo na feira e recebe R$ 80.", 80));
        cartas.add(new CartaReceber("Sua quadrilha junina ganhou o concurso do bairro. "
                + "Receba R$ 120 de prêmio e uma sandália nova.", 120));
        cartas.add(new CartaReceber("Sua tapioca com coco virou sensação na orla. Receba R$ 60.", 60));
        cartas.add(new CartaPagar("A chuva de abril entupiu a calha da casa. "
                + "Pague R$ 90 ao encanador.", 90));
        cartas.add(new CartaPagar("Você comprou uma sanfona nova e ainda não sabe tocar. "
                + "Pague R$ 100 e prometa estudar.", 100));
        cartas.add(new CartaPagar("Seu carro atolou na estrada de barro do Brejo. "
                + "Pague R$ 60 ao trator do seu Zé.", 60));
        cartas.add(new CartaAvancarAte("Carona no ônibus da excursão: avance até Tambaú "
                + "e leve o protetor solar.", 15));
        cartas.add(new CartaAvancarAte("A festa da padroeira vai começar! Avance até o Início.", 0));
        cartas.add(new CartaAvancarAte("Convite para o São João de Campina Grande: "
                + "avance até o Mercado Central.", 16));
        cartas.add(new CartaVoltar("Você esqueceu a sanfona em casa. Volte 3 casas para buscar.", 3));
        cartas.add(new CartaIrParaPrisao("Soltou fogos sem licença na véspera de São João. "
                + "Vá direto para a Prisão."));
        cartas.add(new CartaSaidaLivre("Um compadre influente garantiu um jeitinho. "
                + "Guarde esta carta para sair da Prisão."));
        cartas.add(new CartaPagarATodos("Seu aniversário caiu num sábado e a feijoada é por sua conta. "
                + "Pague R$ 30 a cada jogador.", 30));
        cartas.add(new CartaReceberDeTodos("Os vizinhos fizeram vaquinha para a sua banda de forró. "
                + "Receba R$ 25 de cada jogador.", 25));
        return cartas;
    }
}
