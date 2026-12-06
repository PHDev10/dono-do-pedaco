package br.edu.ifpb.donodopedaco.dominio.carta;

import java.util.List;

/** Abstracao do embaralhamento, para o baralho ser deterministico nos testes. */
@FunctionalInterface
public interface Embaralhador {

    void embaralhar(List<Carta> cartas);
}
