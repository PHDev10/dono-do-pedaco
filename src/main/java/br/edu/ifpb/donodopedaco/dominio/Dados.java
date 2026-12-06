package br.edu.ifpb.donodopedaco.dominio;

/** Fonte de lancamentos de dados. Abstracao para permitir dados deterministicos nos testes (DIP). */
public interface Dados {

    ResultadoDosDados lancar();
}
