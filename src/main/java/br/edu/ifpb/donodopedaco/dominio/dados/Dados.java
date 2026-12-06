package br.edu.ifpb.donodopedaco.dominio.dados;

/** Fonte de lancamentos de dados. Abstracao para permitir dados deterministicos nos testes (DIP). */
public interface Dados {

    ResultadoDosDados lancar();
}
