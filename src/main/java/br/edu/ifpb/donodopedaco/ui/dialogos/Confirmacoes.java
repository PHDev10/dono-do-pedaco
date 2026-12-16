package br.edu.ifpb.donodopedaco.ui.dialogos;

/** Os textos das confirmações da partida (sem Swing, fácil de testar). */
public class Confirmacoes {

    public Confirmacao falencia(String nomeDoJogador) {
        return new Confirmacao("Declarar falência",
                nomeDoJogador + " quer mesmo declarar falência? Não dá para desfazer.", "Sim", "Não");
    }

    public Confirmacao encerramento() {
        return new Confirmacao("Encerrar a partida",
                "Encerrar a partida? O andamento será perdido.", "Encerrar", "Continuar jogando");
    }

    public Confirmacao vendaAoBanco(String nomeDaCasa, int valor) {
        return new Confirmacao("Vender ao banco",
                "Vender " + nomeDaCasa + " ao Banco por R$ " + valor + "?", "Sim", "Não");
    }
}
