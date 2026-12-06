package br.edu.ifpb.donodopedaco;

import org.junit.platform.suite.api.ExcludeClassNamePatterns;
import org.junit.platform.suite.api.SelectPackages;
import org.junit.platform.suite.api.Suite;
import org.junit.platform.suite.api.SuiteDisplayName;

/**
 * Roda todos os testes do projeto por uma unica classe. Testes novos entram sozinhos, pois a selecao
 * e por pacote. O Maven nao a executa sozinho (o pom a exclui); use -Dtest=TodosOsTestesSuite.
 */
@Suite
@SuiteDisplayName("Todos os testes do Dono do Pedaco")
@SelectPackages("br.edu.ifpb.donodopedaco")
@ExcludeClassNamePatterns({".*Suite", ".*ExecutorDeTestes"})
public class TodosOsTestesSuite {
}
