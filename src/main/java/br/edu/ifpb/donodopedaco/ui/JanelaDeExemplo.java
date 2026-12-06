package br.edu.ifpb.donodopedaco.ui;

import br.edu.ifpb.donodopedaco.controle.CasaVisao;
import br.edu.ifpb.donodopedaco.controle.ControladorDaPartida;
import br.edu.ifpb.donodopedaco.controle.JogadorVisao;
import br.edu.ifpb.donodopedaco.controle.OuvinteDaPartida;
import br.edu.ifpb.donodopedaco.dominio.FaseDoTurno;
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
        JPanel botoes = new JPanel(new GridLayout(1, 4, 4, 4));
        botoes.add(lancar);
        botoes.add(comprar);
        botoes.add(recusar);
        botoes.add(encerrar);

        JPanel direita = new JPanel(new BorderLayout());
        direita.add(rotuloDaVez, BorderLayout.NORTH);
        direita.add(new JScrollPane(new JList<>(modeloDeJogadores)), BorderLayout.CENTER);
        direita.add(botoes, BorderLayout.SOUTH);

        registro.setEditable(false);
        add(new JScrollPane(new JList<>(modeloDeCasas)), BorderLayout.WEST);
        add(direita, BorderLayout.CENTER);
        add(new JScrollPane(registro), BorderLayout.SOUTH);
    }

    private void ligarBotoes() {
        lancar.addActionListener(e -> executar(controlador::lancarDados));
        comprar.addActionListener(e -> executar(controlador::comprarPropriedade));
        recusar.addActionListener(e -> executar(controlador::recusarCompra));
        encerrar.addActionListener(e -> executar(controlador::encerrarTurno));
    }

    private void executar(Runnable comando) {
        try {
            comando.run();
        } catch (RuntimeException erro) {
            registrar("ERRO: " + erro.getMessage());
        }
        atualizar();
    }

    private void atualizar() {
        modeloDeCasas.clear();
        for (CasaVisao casa : controlador.casas()) {
            String dono = casa.dono() == null ? "" : " (dono: " + casa.dono() + ")";
            String preco = casa.preco() > 0 ? " R$ " + casa.preco() : "";
            modeloDeCasas.addElement(casa.indice() + " - " + casa.nome() + " [" + casa.tipo() + "]" + preco + dono);
        }
        modeloDeJogadores.clear();
        for (JogadorVisao j : controlador.jogadores()) {
            modeloDeJogadores.addElement(j.nome() + " (" + j.personagem() + ") R$ " + j.saldo()
                    + " - casa " + j.posicao());
        }
        FaseDoTurno fase = controlador.faseAtual();
        rotuloDaVez.setText("Vez de " + controlador.jogadorDaVez().nome() + " - fase " + fase);
        lancar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DADOS);
        comprar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        recusar.setEnabled(fase == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA);
        encerrar.setEnabled(fase == FaseDoTurno.AGUARDANDO_FIM_DO_TURNO);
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
    public void mudancaDeVez(JogadorVisao novoJogadorDaVez) {
        registrar("--- Vez de " + novoJogadorDaVez.nome() + " ---");
    }
}
