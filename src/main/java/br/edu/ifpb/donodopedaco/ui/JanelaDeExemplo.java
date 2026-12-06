package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.observador.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.controle.visao.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.visao.JogadorVisao;
import br.edu.ifpb.donodopedaco.dominio.partida.FaseDoTurno;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

/** Janela minima so para provar o contrato do controlador. A interface real substitui esta classe. */
public class JanelaDeExemplo extends JFrame implements OuvinteDaPartida {

    private final ControladorDaPartida controlador;
    private final DefaultListModel<String> modeloDeCasas = new DefaultListModel<>();
    private final DefaultListModel<String> modeloDeJogadores = new DefaultListModel<>();
    private final JLabel rotuloDaVez = new JLabel();
    private final JTextArea registro = new JTextArea(10, 40);
    private final JButton lancar = new JButton("Lançar dados");
    private final JButton comprar = new JButton("Comprar");
    private final JButton recusar = new JButton("Recusar");
    private final JButton encerrar = new JButton("Encerrar turno");
    private final JButton fianca = new JButton("Pagar fiança");
    private final JButton cartaDeSaida = new JButton("Usar carta");
    private final JButton construir = new JButton("Construir");
    private final JButton venderMelhoria = new JButton("Vender melhoria");
    private final JButton venderAoBanco = new JButton("Vender ao banco");
    private final JList<String> listaDeCasas = new JList<>(modeloDeCasas);

    public JanelaDeExemplo(ControladorDaPartida controlador) {
        super("Dono do Pedaço - exemplo");
        this.controlador = controlador;
        controlador.adicionarOuvinte(this);
        montarTela();
        ligarBotoes();
        atualizar();
        pack();
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
    }

    private void montarTela() {
        JPanel botoes = new JPanel(new GridLayout(3, 3, 4, 4));
        botoes.add(lancar);
        botoes.add(comprar);
        botoes.add(recusar);
        botoes.add(encerrar);
        botoes.add(fianca);
        botoes.add(cartaDeSaida);
        botoes.add(construir);
        botoes.add(venderMelhoria);
        botoes.add(venderAoBanco);

        JPanel direita = new JPanel(new BorderLayout());
        direita.add(rotuloDaVez, BorderLayout.NORTH);
        direita.add(new JScrollPane(new JList<>(modeloDeJogadores)), BorderLayout.CENTER);
        direita.add(botoes, BorderLayout.SOUTH);

        registro.setEditable(false);
        add(new JScrollPane(listaDeCasas), BorderLayout.WEST);
        add(direita, BorderLayout.CENTER);
        add(new JScrollPane(registro), BorderLayout.SOUTH);
    }

    private void ligarBotoes() {
        lancar.addActionListener(e -> executar(controlador::lancarDados));
        comprar.addActionListener(e -> executar(controlador::comprarPropriedade));
        recusar.addActionListener(e -> executar(controlador::recusarCompra));
        encerrar.addActionListener(e -> executar(controlador::encerrarTurno));
        fianca.addActionListener(e -> executar(controlador::pagarFianca));
        cartaDeSaida.addActionListener(e -> executar(controlador::usarCartaDeSaida));
        construir.addActionListener(e -> executar(() -> controlador.construir(casaSelecionada())));
        venderMelhoria.addActionListener(e -> executar(() -> controlador.venderMelhoria(casaSelecionada())));
        venderAoBanco.addActionListener(e -> executar(() -> controlador.venderAoBanco(casaSelecionada())));
        listaDeCasas.addListSelectionListener(e -> atualizarBotoesDePatrimonio());
    }

    private void executar(Runnable comando) {
        try {
            comando.run();
        } catch (RuntimeException erro) {
            registrar("ERRO: " + erro.getMessage());
        }
        atualizar();
    }

    private int casaSelecionada() {
        return listaDeCasas.getSelectedIndex();
    }

    private void atualizarBotoesDePatrimonio() {
        int casa = casaSelecionada();
        boolean selecionada = casa >= 0;
        construir.setEnabled(selecionada && controlador.podeConstruir(casa));
        venderMelhoria.setEnabled(selecionada && controlador.podeVenderMelhoria(casa));
        venderAoBanco.setEnabled(selecionada && controlador.podeVenderAoBanco(casa));
        venderAoBanco.setText(selecionada && controlador.podeVenderAoBanco(casa)
                ? "Vender ao banco (R$ " + controlador.valorDeVendaAoBanco(casa) + ")" : "Vender ao banco");
    }

    private void atualizar() {
        int selecionada = casaSelecionada();
        modeloDeCasas.clear();
        for (CasaVisao casa : controlador.casas()) {
            String dono = casa.dono() == null ? "" : " (dono: " + casa.dono() + ")";
            String preco = casa.preco() > 0 ? " R$ " + casa.preco() : "";
            modeloDeCasas.addElement(casa.indice() + " - " + casa.nome() + " [" + casa.tipo() + "]" + preco + dono
                    + (casa.nivelDeMelhoria() > 0 ? " [nível " + casa.nivelDeMelhoria() + "]" : ""));
        }
        listaDeCasas.setSelectedIndex(selecionada);
        modeloDeJogadores.clear();
        for (JogadorVisao j : controlador.jogadores()) {
            modeloDeJogadores.addElement(j.nome() + " (" + j.personagem() + ") R$ " + j.saldo()
                    + " - casa " + j.posicao() + (j.preso() ? " [PRESO]" : "")
                    + (j.cartasDeSaida() > 0 ? " [carta de saída x" + j.cartasDeSaida() + "]" : ""));
        }
        FaseDoTurno fase = controlador.faseAtual();
        rotuloDaVez.setText("Vez de " + controlador.jogadorDaVez().nome() + " - fase " + fase);
        lancar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DADOS);
        comprar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        recusar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        encerrar.setEnabled(fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
        JogadorVisao daVez = controlador.jogadorDaVez();
        boolean podeSair = fase == FaseDoTurno.AGUARDANDO_DADOS && daVez.preso();
        fianca.setEnabled(podeSair);
        cartaDeSaida.setEnabled(podeSair && daVez.cartasDeSaida() > 0);
        atualizarBotoesDePatrimonio();
    }

    private void registrar(String texto) {
        registro.append(texto + "\n");
    }

    @Override
    public void dadosLancados(JogadorVisao jogador, int primeiroDado, int segundoDado) {
        registrar(jogador.nome() + " tirou " + primeiroDado + " e " + segundoDado);
    }

    @Override
    public void jogadorMovido(JogadorVisao jogador, int origem, int destino) {
        registrar(jogador.nome() + " foi da casa " + origem + " para a " + destino);
    }

    @Override
    public void ofertaDeCompra(JogadorVisao jogador, CasaVisao casa) {
        registrar(jogador.nome() + " pode comprar " + casa.nome() + " por R$ " + casa.preco());
    }

    @Override
    public void propriedadeComprada(JogadorVisao jogador, CasaVisao casa) {
        registrar(jogador.nome() + " comprou " + casa.nome());
    }

    @Override
    public void compraRecusada(JogadorVisao jogador, CasaVisao casa) {
        registrar(jogador.nome() + " recusou " + casa.nome());
    }

    @Override
    public void aluguelPago(JogadorVisao pagador, JogadorVisao dono, CasaVisao casa, int valor) {
        registrar(pagador.nome() + " pagou R$ " + valor + " de aluguel a " + dono.nome());
    }

    @Override
    public void impostoPago(JogadorVisao jogador, int valor) {
        registrar(jogador.nome() + " pagou R$ " + valor + " de imposto");
    }

    @Override
    public void voltaCompleta(JogadorVisao jogador, int bonus) {
        registrar(jogador.nome() + " completou a volta e recebeu R$ " + bonus);
    }

    @Override
    public void jogadorPreso(JogadorVisao jogador, String motivo) {
        registrar(jogador.nome() + " foi preso: " + motivo);
    }

    @Override
    public void jogadorLiberto(JogadorVisao jogador, String motivo) {
        registrar(jogador.nome() + " saiu da prisão: " + motivo);
    }

    @Override
    public void cartaSacada(JogadorVisao jogador, String texto) {
        registrar(jogador.nome() + " sacou: " + texto);
    }

    @Override
    public void jogadaExtra(JogadorVisao jogador) {
        registrar(jogador.nome() + " tirou dupla e joga de novo");
    }

    @Override
    public void melhoriaConstruida(JogadorVisao jogador, CasaVisao casa, int nivel) {
        registrar(jogador.nome() + " construiu em " + casa.nome() + " (nível " + nivel + ")");
    }

    @Override
    public void melhoriaVendida(JogadorVisao jogador, CasaVisao casa, int nivel) {
        registrar(jogador.nome() + " vendeu melhoria de " + casa.nome() + " (nível " + nivel + ")");
    }

    @Override
    public void propriedadeVendidaAoBanco(JogadorVisao jogador, CasaVisao casa, int valor) {
        registrar(jogador.nome() + " vendeu " + casa.nome() + " ao banco por R$ " + valor);
    }

    @Override
    public void mudancaDeVez(JogadorVisao novoJogadorDaVez) {
        registrar("--- Vez de " + novoJogadorDaVez.nome() + " ---");
    }
}
