package br.edu.ifpb.donodopedaco.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.JogadorInicial;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;
import br.edu.ifpb.donodopedaco.ui.dialogos.PedidoDeTroca;
import br.edu.ifpb.donodopedaco.ui.dialogos.RespostaDaProposta;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;

/** Fumaça da janela real, sem exibi-la: clica nos botões e usa diálogos falsos. */
public class InterfaceFumacaTest {

    private ControladorDaPartida controlador;
    private JanelaPrincipal janela;
    private final DialogosFalsos dialogos = new DialogosFalsos();

    @Test
    void quitacaoFalenciaNegociacaoEFimPelosBotoes() throws Exception {
        abrirJanela(1, 3, 1, 3);
        assertTrue(botao("Lançar dados").isEnabled());
        assertFalse(botao("Declarar falência").isEnabled());

        clicar("Lançar dados"); // Ana cai na casa 4
        clicar("Comprar");

        // Proposta deixada pendente e cancelada pelo proponente.
        dialogos.resposta = RespostaDaProposta.DEPOIS;
        dialogos.pedido = new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(1)), List.of(new OfertaDinheiro(1495)));
        clicar("Propor troca");
        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, controlador.faseAtual());
        assertEquals(1, dialogos.perguntasDeResposta);
        assertTrue(botao("Cancelar proposta").isEnabled());
        clicar("Cancelar proposta");
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, controlador.faseAtual());

        // Agora aceita: Bruno fica quase sem dinheiro.
        dialogos.resposta = RespostaDaProposta.ACEITAR;
        clicar("Propor troca");
        assertEquals(2, dialogos.perguntasDeResposta);
        assertEquals(6, controlador.jogadores().get(1).saldo());

        clicar("Encerrar turno");
        clicar("Lançar dados"); // Bruno cai na propriedade de Ana e não pode pagar
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, controlador.faseAtual());
        assertFalse(botao("Quitar dívida").isEnabled());
        assertTrue(botao("Declarar falência").isEnabled());
        assertTrue(textoDosRotulos().stream().anyMatch(t -> t.startsWith("Dívida: Bruno deve R$ 16")));

        dialogos.confirmarFalencia = false;
        clicar("Declarar falência");
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, controlador.faseAtual());

        dialogos.confirmarFalencia = true;
        clicar("Declarar falência");
        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, controlador.faseAtual());
        assertEquals(1, dialogos.resultados.size());
        assertEquals(List.of("Ana"), dialogos.resultados.get(0).vencedores());
        assertTrue(botoes().stream().noneMatch(Component::isEnabled));
        noEdt(janela::atualizarTela);
        esvaziarFila();
        assertEquals(1, dialogos.resultados.size(), "o resultado aparece uma unica vez");
        noEdt(janela::dispose);
    }

    @Test
    void tabuleiroTemAsVinteEOitoCasas() throws Exception {
        abrirJanela(1, 3);
        long casas = textoDosRotulos().stream().filter(t -> t.startsWith("<html>")).count();
        assertEquals(28, casas);
        noEdt(janela::dispose);
    }

    private void abrirJanela(int... dados) throws Exception {
        assumeFalse(GraphicsEnvironment.isHeadless(), "sem ambiente grafico");
        controlador = new ControladorDaPartida(new DadosDeterministicos(dados), new SemEmbaralhar());
        controlador.iniciarPartida(
                List.of(new JogadorInicial("Ana", "Chapeu"), new JogadorInicial("Bruno", "Carro")),
                new ModoSemLimite());
        noEdt(() -> janela = new JanelaPrincipal(controlador, pai -> dialogos));
        esvaziarFila();
    }

    private void clicar(String texto) throws Exception {
        JButton botao = botao(texto);
        assertTrue(botao.isEnabled(), "botao desabilitado: " + texto);
        noEdt(botao::doClick);
        esvaziarFila();
    }

    private void noEdt(Runnable acao) throws Exception {
        SwingUtilities.invokeAndWait(acao);
    }

    private void esvaziarFila() throws Exception {
        for (int i = 0; i < 5; i++) {
            noEdt(() -> { });
        }
    }

    private JButton botao(String texto) {
        return botoes().stream().filter(b -> texto.equals(b.getText())).findFirst().orElseThrow();
    }

    private List<JButton> botoes() {
        List<JButton> encontrados = new ArrayList<>();
        percorrer(janela.getContentPane(), JButton.class, encontrados);
        encontrados.removeIf(b -> b.getText() == null || b.getText().isEmpty()); // botoes das barras de rolagem
        return encontrados;
    }

    private List<String> textoDosRotulos() {
        List<JLabel> rotulos = new ArrayList<>();
        percorrer(janela.getContentPane(), JLabel.class, rotulos);
        return rotulos.stream().map(JLabel::getText).filter(t -> t != null).toList();
    }

    private <T> void percorrer(Container raiz, Class<T> tipo, List<T> destino) {
        for (Component filho : raiz.getComponents()) {
            if (tipo.isInstance(filho)) {
                destino.add(tipo.cast(filho));
            }
            if (filho instanceof Container container) {
                percorrer(container, tipo, destino);
            }
        }
    }

    private class DialogosFalsos implements DialogosDaPartida {

        private boolean confirmarFalencia = true;
        private PedidoDeTroca pedido;
        private RespostaDaProposta resposta = RespostaDaProposta.DEPOIS;
        private int perguntasDeResposta;
        private final List<ResultadoDaPartida> resultados = new ArrayList<>();

        @Override
        public boolean confirmarFalencia(String nomeDoJogador) {
            return confirmarFalencia;
        }

        @Override
        public Optional<PedidoDeTroca> perguntarTroca(String proponente, List<String> destinatarios,
                                                      List<CasaVisao> casas) {
            return Optional.ofNullable(pedido);
        }

        @Override
        public RespostaDaProposta perguntarResposta(PropostaVisao proposta) {
            perguntasDeResposta++;
            return resposta;
        }

        @Override
        public void mostrarResultado(ResultadoDaPartida resultado) {
            resultados.add(resultado);
        }
    }
}
