package br.edu.ifpb.donodopedaco.dominio.negociacao;

import br.edu.ifpb.donodopedaco.dominio.jogador.Jogador;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/** Troca proposta pelo jogador da vez: o que ele oferece e o que pede ao destinatario. */
public class Proposta {

    private final Jogador proponente;
    private final Jogador destinatario;
    private final List<ItemDeNegociacao> oferece;
    private final List<ItemDeNegociacao> pede;

    public Proposta(Jogador proponente, Jogador destinatario, List<ItemDeNegociacao> oferece,
                    List<ItemDeNegociacao> pede) {
        this.proponente = proponente;
        this.destinatario = destinatario;
        this.oferece = List.copyOf(oferece);
        this.pede = List.copyOf(pede);
    }

    /** Motivo pelo qual a troca nao pode acontecer agora, ou vazio se pode. */
    public Optional<String> validar() {
        if (proponente == destinatario) {
            return Optional.of("Nao e possivel negociar consigo mesmo");
        }
        if (destinatario.falido() || proponente.falido()) {
            return Optional.of("Jogador falido nao participa de negociacoes");
        }
        if (oferece.isEmpty() || pede.isEmpty()) {
            return Optional.of("A troca precisa ter ao menos um item de cada lado");
        }
        Optional<String> ofertas = validarLado(oferece, proponente);
        return ofertas.isPresent() ? ofertas : validarLado(pede, destinatario);
    }

    /** Tudo ou nada: so chamar depois de validar com sucesso. */
    public void executar() {
        oferece.forEach(item -> item.transferir(proponente, destinatario));
        pede.forEach(item -> item.transferir(destinatario, proponente));
    }

    public boolean envolve(Jogador jogador) {
        return jogador == proponente || jogador == destinatario;
    }

    public Jogador proponente() {
        return proponente;
    }

    public Jogador destinatario() {
        return destinatario;
    }

    public List<ItemDeNegociacao> oferece() {
        return oferece;
    }

    public List<ItemDeNegociacao> pede() {
        return pede;
    }

    private Optional<String> validarLado(List<ItemDeNegociacao> itens, Jogador dono) {
        Set<String> chaves = new HashSet<>();
        for (ItemDeNegociacao item : itens) {
            if (!chaves.add(item.chave())) {
                return Optional.of("Item repetido na proposta: " + item.descrever());
            }
            Optional<String> motivo = item.validar(dono);
            if (motivo.isPresent()) {
                return motivo;
            }
        }
        return Optional.empty();
    }
}
