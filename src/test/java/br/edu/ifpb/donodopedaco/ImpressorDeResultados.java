package br.edu.ifpb.donodopedaco;

import java.io.PrintStream;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.platform.engine.TestExecutionResult;
import org.junit.platform.engine.support.descriptor.ClassSource;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestIdentifier;

/** Escreve no terminal cada classe de teste e cada teste, com [OK] ou [FALHOU] (ASCII, sem depender do console). */
class ImpressorDeResultados implements TestExecutionListener {

    private static final int LINHAS_DO_STACK_TRACE = 6;

    private final PrintStream saida;

    ImpressorDeResultados(PrintStream saida) {
        this.saida = saida;
    }

    @Override
    public void executionStarted(TestIdentifier teste) {
        if (teste.isContainer() && teste.getSource().filter(ClassSource.class::isInstance).isPresent()) {
            saida.println();
            saida.println(teste.getLegacyReportingName());
        }
    }

    @Override
    public void executionSkipped(TestIdentifier teste, String motivo) {
        if (teste.isTest()) {
            saida.println("  [IGNORADO] " + teste.getDisplayName() + " - " + motivo);
        }
    }

    @Override
    public void executionFinished(TestIdentifier teste, TestExecutionResult resultado) {
        boolean falhou = resultado.getStatus() != TestExecutionResult.Status.SUCCESSFUL;
        if (teste.isTest()) {
            saida.println("  " + (falhou ? "[FALHOU] " : "[OK]     ") + teste.getDisplayName());
        } else if (falhou) {
            saida.println("  [FALHOU] (preparacao de " + teste.getDisplayName() + ")");
        }
        if (falhou) {
            resultado.getThrowable().ifPresent(this::imprimirErro);
        }
    }

    private void imprimirErro(Throwable erro) {
        saida.println("      Mensagem: " + erro.getMessage());
        saida.println(Arrays.stream(erro.getStackTrace()).limit(LINHAS_DO_STACK_TRACE)
                .map(linha -> "        em " + linha)
                .collect(Collectors.joining("\n")));
    }
}
