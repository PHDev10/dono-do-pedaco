package br.edu.ifpb.donodopedaco;

import static org.junit.platform.engine.discovery.DiscoverySelectors.selectPackage;
import static org.junit.platform.engine.discovery.ClassNameFilter.excludeClassNamePatterns;
import static org.junit.platform.engine.discovery.ClassNameFilter.includeClassNamePatterns;
import static org.junit.platform.launcher.EngineFilter.includeEngines;

import java.io.PrintStream;
import java.util.regex.Pattern;
import org.junit.platform.launcher.Launcher;
import org.junit.platform.launcher.TestPlan;
import org.junit.platform.launcher.core.LauncherDiscoveryRequestBuilder;
import org.junit.platform.launcher.core.LauncherFactory;
import org.junit.platform.launcher.listeners.SummaryGeneratingListener;
import org.junit.platform.launcher.listeners.TestExecutionSummary;

/**
 * Dispara todos os testes do projeto sem depender do painel de testes do VS Code.
 * Uso opcional de filtro: ExecutorDeTestes dominio.negociacao   ou   ExecutorDeTestes NegociacaoTest
 */
public class ExecutorDeTestes {

    private static final String PACOTE_RAIZ = "br.edu.ifpb.donodopedaco";

    public static void main(String[] args) {
        int codigo = new ExecutorDeTestes().executar(args, System.out);
        System.exit(codigo);
    }

    /** Devolve 0 se todos os testes passaram e 1 se houve falha (ou se nada foi encontrado). */
    int executar(String[] args, PrintStream saida) {
        var pedido = LauncherDiscoveryRequestBuilder.request()
                .selectors(selectPackage(PACOTE_RAIZ))
                .filters(includeEngines("junit-jupiter"),
                        excludeClassNamePatterns(".*Suite", ".*ExecutorDeTestes"));
        if (args.length > 0) {
            pedido.filters(includeClassNamePatterns(
                    ".*" + Pattern.quote(args[0]) + ".*"));
        }
        Launcher launcher = LauncherFactory.create();
        TestPlan plano = launcher.discover(pedido.build());
        SummaryGeneratingListener resumo = new SummaryGeneratingListener();
        saida.println("Dono do Pedaco - executor de testes"
                + (args.length > 0 ? " (filtro: " + args[0] + ")" : ""));
        launcher.execute(plano, new ImpressorDeResultados(saida), resumo);
        return imprimirResumo(resumo.getSummary(), saida);
    }

    private int imprimirResumo(TestExecutionSummary resumo, PrintStream saida) {
        saida.println();
        saida.println("==================== RESUMO ====================");
        saida.println("Testes encontrados: " + resumo.getTestsFoundCount());
        saida.println("Aprovados:          " + resumo.getTestsSucceededCount());
        saida.println("Falhos:             " + resumo.getTestsFailedCount());
        saida.println("Ignorados:          " + resumo.getTestsSkippedCount());
        saida.println("Tempo:              " + (resumo.getTimeFinished() - resumo.getTimeStarted()) + " ms");
        boolean tudoCerto = resumo.getTestsFailedCount() == 0 && resumo.getContainersFailedCount() == 0
                && resumo.getTestsFoundCount() > 0;
        saida.println(tudoCerto ? "RESULTADO: TUDO PASSOU" : "RESULTADO: HOUVE FALHAS");
        return tudoCerto ? 0 : 1;
    }
}
