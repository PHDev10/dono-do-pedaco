package br.edu.ifpb.donodopedaco.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeFalse;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.JogadorInicial;
import br.edu.ifpb.donodopedaco.controle.visao.OfertaDinheiro;
import br.edu.ifpb.donodopedaco.controle.visao.PropostaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.ResultadoDaPartida;
import br.edu.ifpb.donodopedaco.dominio.carta.SemEmbaralhar;
import br.edu.ifpb.donodopedaco.dominio.dados.DadosDeterministicos;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import br.edu.ifpb.donodopedaco.dominio.partida.ModoSemLimite;
import br.edu.ifpb.donodopedaco.ui.dialogos.DialogosDaPartida;
import br.edu.ifpb.donodopedaco.ui.dialogos.FormularioDeTroca;
import br.edu.ifpb.donodopedaco.ui.dialogos.OpcoesDeTroca;
import br.edu.ifpb.donodopedaco.ui.dialogos.PedidoDeTroca;
import br.edu.ifpb.donodopedaco.ui.dialogos.RespostaDaProposta;
import java.awt.Component;
import java.awt.Container;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.Optional;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JScrollPane;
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
        assertEquals("Dono do Pedaço", janela.getTitle());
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
        assertTrue(textoDosRotulos().stream().anyMatch(t -> t.startsWith("Dívida: Bruno deve R$ 16 a Ana")));
        assertTrue(textoDosRotulos().stream().anyMatch(t -> t.contains("selecione uma propriedade")));
        clicarNaCasa(4);
        assertTrue(textoDosRotulos().stream().noneMatch(t -> t.contains("selecione uma propriedade")));

        dialogos.confirmarFalencia = false;
        clicar("Declarar falência");
        assertEquals(FaseDoTurno.AGUARDANDO_QUITACAO, controlador.faseAtual());

        dialogos.confirmarFalencia = true;
        clicar("Declarar falência");
        assertEquals(FaseDoTurno.FIM_DE_PARTIDA, controlador.faseAtual());
        assertEquals(1, dialogos.resultados.size());
        assertEquals(List.of("Ana"), dialogos.resultados.get(0).vencedores());
        assertEquals("Dono do Pedaço – fim de partida", janela.getTitle());
        assertTrue(botoes().stream().noneMatch(Component::isEnabled));
        noEdt(janela::atualizarTela);
        esvaziarFila();
        assertEquals(1, dialogos.resultados.size(), "o resultado aparece uma unica vez");
        assertEquals(List.of(), dialogos.avisos);
        noEdt(janela::dispose);
    }

    @Test
    void depoisDeDecidirDepoisODestinatarioRespondePeloBotao() throws Exception {
        abrirJanela(1, 3);
        clicar("Lançar dados");
        clicar("Comprar"); // Ana fica com 1350
        assertFalse(botao("Responder proposta").isEnabled());
        dialogos.pedido = new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(100)), List.of(new OfertaDinheiro(1)));

        dialogos.resposta = RespostaDaProposta.DEPOIS;
        clicar("Propor troca");
        clicar("Responder proposta"); // deixa para depois mais uma vez
        assertEquals(2, dialogos.perguntasDeResposta, "nao pergunta sozinho de novo");
        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, controlador.faseAtual());

        dialogos.resposta = RespostaDaProposta.RECUSAR;
        clicar("Responder proposta");
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, controlador.faseAtual());
        assertEquals(1350, controlador.jogadores().get(0).saldo());
        assertFalse(botao("Responder proposta").isEnabled());

        dialogos.resposta = RespostaDaProposta.DEPOIS;
        clicar("Propor troca");
        dialogos.resposta = RespostaDaProposta.ACEITAR;
        clicar("Responder proposta");
        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, controlador.faseAtual());
        assertEquals(1251, controlador.jogadores().get(0).saldo());
        assertEquals(5, dialogos.perguntasDeResposta);
        assertEquals(List.of(), dialogos.avisos);
        noEdt(janela::dispose);
    }

    @Test
    void fiancaSoHabilitaComSaldo() throws Exception {
        abrirJanela(1, 1, 2, 2, 3, 3, 1, 2);
        for (int i = 0; i < 2; i++) { // Ana tira duas duplas e recusa as ofertas
            clicar("Lançar dados");
            clicar("Recusar compra");
            clicar("Encerrar turno");
        }
        clicar("Lançar dados"); // terceira dupla: prisao
        clicar("Encerrar turno");
        clicar("Lançar dados"); // Bruno
        clicar("Encerrar turno");
        assertTrue(botao("Pagar fiança").isEnabled());

        dialogos.resposta = RespostaDaProposta.ACEITAR;
        int quaseTudo = controlador.jogadorDaVez().saldo() - 21;
        dialogos.pedido = new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(quaseTudo)),
                List.of(new OfertaDinheiro(1)));
        clicar("Propor troca");

        assertEquals(22, controlador.jogadorDaVez().saldo());
        assertFalse(botao("Pagar fiança").isEnabled());
        assertTrue(botao("Lançar dados").isEnabled());
        noEdt(janela::dispose);
    }

    @Test
    void quitarHabilitaQuandoOSaldoPassaACobrirADivida() throws Exception {
        abrirJanela(1, 3, 1, 3);
        clicar("Lançar dados");
        clicar("Comprar");
        dialogos.resposta = RespostaDaProposta.ACEITAR;
        dialogos.pedido = new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(1)), List.of(new OfertaDinheiro(1495)));
        clicar("Propor troca");
        clicar("Encerrar turno");
        clicar("Lançar dados"); // Bruno deve 16 e tem 6
        assertFalse(botao("Quitar dívida").isEnabled());

        dialogos.pedido = new PedidoDeTroca("Ana", List.of(new OfertaDinheiro(1)), List.of(new OfertaDinheiro(100)));
        clicar("Propor troca");
        clicar("Quitar dívida");

        assertEquals(FaseDoTurno.AGUARDANDO_FIM_DO_TURNO, controlador.faseAtual());
        assertEquals(89, controlador.jogadores().get(1).saldo());
        noEdt(janela::dispose);
    }

    @Test
    void fecharNoMeioDaPartidaSoAconteceSeConfirmarem() throws Exception {
        abrirJanela(1, 3);
        noEdt(janela::pack); // cria a janela nativa sem exibi-la

        fecharPeloX();
        assertEquals(1, dialogos.perguntasDeEncerramento);
        assertTrue(janela.isDisplayable(), "continuar jogando nao fecha");

        dialogos.confirmarEncerramento = true;
        fecharPeloX();
        assertEquals(2, dialogos.perguntasDeEncerramento);
        assertFalse(janela.isDisplayable());
    }

    @Test
    void venderAoBancoPedeConfirmacao() throws Exception {
        abrirJanela(1, 3);
        clicar("Lançar dados");
        clicar("Comprar"); // casa 4, R$ 150
        clicarNaCasa(4);

        dialogos.confirmarVenda = false;
        clicar("Vender ao banco");
        assertEquals("Ana", controlador.casas().get(4).dono());

        dialogos.confirmarVenda = true;
        clicar("Vender ao banco");
        assertEquals(null, controlador.casas().get(4).dono());
        assertEquals(List.of("Companhia de Água do Brejo por 75", "Companhia de Água do Brejo por 75"),
                dialogos.vendasPerguntadas);
        noEdt(janela::dispose);
    }

    private void fecharPeloX() throws Exception {
        noEdt(() -> janela.dispatchEvent(new WindowEvent(janela, WindowEvent.WINDOW_CLOSING)));
        esvaziarFila();
    }

    @Test
    void comandoRecusadoAvisaPelosDialogosDaPartida() throws Exception {
        abrirJanela(1, 3);
        dialogos.pedido = new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(5000)),
                List.of(new OfertaDinheiro(1)));

        clicar("Propor troca");

        assertEquals(1, dialogos.avisos.size());
        assertEquals(2, dialogos.perguntasDeTroca, "o formulario reabre e o usuario desiste");
        assertEquals(FaseDoTurno.AGUARDANDO_DADOS, controlador.faseAtual());
        noEdt(janela::dispose);
    }

    @Test
    void trocaRecusadaReabreOMesmoFormularioAteDarCerto() throws Exception {
        abrirJanela(1, 3);
        dialogos.pedido = new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(5000)),
                List.of(new OfertaDinheiro(1)));
        dialogos.correcoes.add(new PedidoDeTroca("Bruno", List.of(new OfertaDinheiro(50)),
                List.of(new OfertaDinheiro(1))));

        clicar("Propor troca");

        assertEquals(1, dialogos.formulariosAbertos, "um formulario so, para nao perder os valores");
        assertEquals(2, dialogos.perguntasDeTroca);
        assertEquals(1, dialogos.avisos.size());
        assertEquals(FaseDoTurno.AGUARDANDO_RESPOSTA_DE_PROPOSTA, controlador.faseAtual());
        noEdt(janela::dispose);
    }

    @Test
    void clicarNaCasaDoTabuleiroSelecionaNaListaEHabilitaAVenda() throws Exception {
        abrirJanela(1, 3);
        clicar("Lançar dados");
        clicar("Comprar"); // casa 4
        assertFalse(botao("Vender ao banco").isEnabled());

        clicarNaCasa(4);

        assertEquals(4, listaDeCasas().getSelectedIndex());
        assertTrue(botao("Vender ao banco").isEnabled());
        clicarNaCasa(0);
        assertEquals(0, listaDeCasas().getSelectedIndex());
        assertFalse(botao("Vender ao banco").isEnabled());
        noEdt(janela::dispose);
    }

    @Test
    void nosTamanhosPequenosTodosOsComandosContinuamInteiros() throws Exception {
        abrirJanela(1, 3);
        Rectangle areaUtil = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        assertTrue(janela.getWidth() <= areaUtil.width && janela.getHeight() <= areaUtil.height);
        assertTrue(janela.getMinimumSize().width <= areaUtil.width);
        assertTrue(janela.getMinimumSize().height <= Math.min(650, areaUtil.height));

        for (int[] tamanho : new int[][] {{1000, 650}, {1366, 728}}) {
            noEdt(() -> {
                janela.pack(); // calcula o layout sem exibir a janela
                janela.setMinimumSize(null);
                janela.setSize(tamanho[0], tamanho[1]);
                janela.validate();
                conferirLayout(tamanho[0] + "x" + tamanho[1]);
            });
        }
        noEdt(janela::dispose);
    }

    private void conferirLayout(String tamanho) {
        Container conteudo = janela.getContentPane();
        Rectangle visivel = new Rectangle(conteudo.getSize());
        assertEquals(14, botoes().size());
        for (JButton botao : botoes()) {
            Rectangle area = SwingUtilities.convertRectangle(botao.getParent(), botao.getBounds(), conteudo);
            assertTrue(visivel.contains(area), tamanho + " fora da tela: " + botao.getText());
            assertTrue(botao.getHeight() >= botao.getPreferredSize().height
                    && botao.getWidth() >= botao.getPreferredSize().width, tamanho + " cortado: " + botao.getText());
        }
        List<JScrollPane> rolagens = new ArrayList<>();
        percorrer(conteudo, JScrollPane.class, rolagens);
        assertEquals(3, rolagens.size()); // casas, jogadores e historico
        for (JScrollPane rolagem : rolagens) {
            Rectangle area = SwingUtilities.convertRectangle(rolagem.getParent(), rolagem.getBounds(), conteudo);
            assertTrue(visivel.contains(area), tamanho + " painel fora da tela");
            assertTrue(rolagem.getViewport().getHeight() >= 40,
                    tamanho + " painel espremido: " + rolagem.getViewport().getHeight());
        }
    }

    @Test
    void tabuleiroTemAsVinteEOitoCasas() throws Exception {
        abrirJanela(1, 3);
        assertEquals(28, componentes().stream()
                .filter(c -> c.getName() != null && c.getName().startsWith("casa-"))
                .count());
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

    private void clicarNaCasa(int indice) throws Exception {
        Component casa = componentes().stream()
                .filter(c -> ("casa-" + indice).equals(c.getName()))
                .findFirst().orElseThrow();
        noEdt(() -> casa.dispatchEvent(new MouseEvent(casa, MouseEvent.MOUSE_PRESSED, 0L, 0, 5, 5, 1,
                false, MouseEvent.BUTTON1)));
        esvaziarFila();
    }

    private List<Component> componentes() {
        List<Component> todos = new ArrayList<>();
        percorrer(janela.getContentPane(), Component.class, todos);
        return todos;
    }

    private JList<?> listaDeCasas() {
        return componentes().stream()
                .filter(c -> c instanceof JList<?> lista && lista.getModel().getSize() == 28)
                .map(c -> (JList<?>) c)
                .findFirst().orElseThrow();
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
        private boolean confirmarEncerramento;
        private boolean confirmarVenda;
        private int perguntasDeEncerramento;
        private final List<String> vendasPerguntadas = new ArrayList<>();
        private PedidoDeTroca pedido;
        private final Deque<PedidoDeTroca> correcoes = new ArrayDeque<>();
        private int formulariosAbertos;
        private int perguntasDeTroca;
        private RespostaDaProposta resposta = RespostaDaProposta.DEPOIS;
        private int perguntasDeResposta;
        private final List<ResultadoDaPartida> resultados = new ArrayList<>();
        private final List<String> avisos = new ArrayList<>();

        @Override
        public boolean confirmarFalencia(String nomeDoJogador) {
            return confirmarFalencia;
        }

        @Override
        public boolean confirmarEncerramento() {
            perguntasDeEncerramento++;
            return confirmarEncerramento;
        }

        @Override
        public boolean confirmarVendaAoBanco(String nomeDaCasa, int valor) {
            vendasPerguntadas.add(nomeDaCasa + " por " + valor);
            return confirmarVenda;
        }

        /** A primeira resposta é o pedido; depois, as correções; sem correção, o usuário cancela. */
        @Override
        public FormularioDeTroca abrirTroca(OpcoesDeTroca opcoes) {
            formulariosAbertos++;
            Deque<PedidoDeTroca> respostas = new ArrayDeque<>();
            if (pedido != null) {
                respostas.add(pedido);
            }
            respostas.addAll(correcoes);
            return () -> {
                perguntasDeTroca++;
                return Optional.ofNullable(respostas.poll());
            };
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

        @Override
        public void avisarAcaoNaoRealizada(String motivo) {
            avisos.add(motivo);
        }
    }
}
