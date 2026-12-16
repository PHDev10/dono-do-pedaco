# Dono do Pedaço

Jogo de tabuleiro digital inspirado no clássico Monopoly (Banco Imobiliário). Os jogadores percorrem o tabuleiro, compram propriedades, cobram aluguéis, negociam entre si e tentam levar os adversários à falência.

Projeto acadêmico da disciplina Padrões de Projeto de Software, do curso de Tecnologia em Sistemas para Internet (IFPB, Campus Guarabira). Não tem fins comerciais nem vínculo com os detentores das marcas Monopoly ou Banco Imobiliário.

> **Status:** versão funcional. A lógica do jogo está completa e testada; a interface Swing permite jogar partidas completas.

## Funcionalidades

- Partidas locais de 2 a 6 jogadores, em interface gráfica, em um tabuleiro de 28 casas
- Tabuleiro que mostra nome, grupo de cor, dono e melhorias de cada casa e as fichas dos jogadores (preso e jogador da vez marcados); clicar numa casa a seleciona na lista
- Saldo inicial de R$ 1.500 e R$ 200 a cada volta completa
- Movimentação com dois dados
- Compra de propriedades, melhorias e cobrança de aluguel
- Casas especiais: Início, Sorte ou Revés, Impostos, Prisão e Descanso
- Negociação entre jogadores e venda de propriedades ao banco
- Falência, vencedor e resumo da partida
- Partida sem limite, encerrada quando resta um jogador solvente
- Partida opcional com limite, em que vence o maior patrimônio (valores iguais resultam em empate)

## Tecnologias

- Java 21
- Swing
- Maven
- JUnit 5

## Objetivos de projeto

O código busca baixo acoplamento, alta coesão, polimorfismo e abertura para extensão sem modificação, aplicando padrões GRASP e GoF onde resolvem um problema real. A justificativa de cada padrão está em [docs/PADROES.md](docs/PADROES.md).

## Instalação e execução

Requisitos: JDK 21 e Maven.

```
mvn test                # executa os testes (veja "Executando os testes")
mvn compile exec:java   # abre o jogo
```

Ao abrir o jogo, um diálogo inicial pede de 2 a 6 jogadores (nomes e personagens já vêm preenchidos) e o modo de fim: sem limite ou com um limite de rodadas (o campo de rodadas só fica editável com o limite marcado). Nome e personagem têm até 18 caracteres. O botão "Encerrar" fecha o programa sem abrir a partida. Durante o jogo, fechar a janela, declarar falência e vender ao banco pedem confirmação.

### Executando os testes

Há três formas, todas com o mesmo resultado (hoje, 230 testes):

1. **Maven:** `mvn test`. Se aparecer "Nothing to compile", use `mvn clean test`.
2. **Executor de testes** (não depende do painel do VS Code; imprime cada teste com `[OK]` ou `[FALHOU]` e um resumo):
   ```
   mvn test-compile exec:java -Dexec.mainClass=br.edu.ifpb.donodopedaco.ExecutorDeTestes -Dexec.classpathScope=test
   ```
   Para rodar só uma parte: `-Dexec.args="dominio.negociacao"`. No VS Code, o botão *Run* acima do `main` de `ExecutorDeTestes` faz o mesmo.
3. **Painel Testing do VS Code:**
   1. Instale a extensão recomendada (*Extension Pack for Java*, `vscjava.vscode-java-pack`).
   2. Abra a pasta do projeto (a que contém o `pom.xml`) como raiz.
   3. Aguarde "Java: Ready" e abra o painel *Testing*.

Se os testes sumirem do painel depois de um `mvn clean`, use `Ctrl+Shift+P` > "Java: Rebuild Projects" (ou "Java: Clean Java Language Server Workspace" > Restart and delete), ou rode o executor. Para rodar tudo por uma classe só: `mvn test -Dtest=TodosOsTestesSuite`.

## Regras do jogo (resumo)

- **Tabuleiro:** 28 casas (Início, terrenos em 4 grupos de cor, empresas, estabelecimentos comerciais, Sorte ou Revés, impostos, Prisão, Descanso, Vá para a Prisão). Saldo inicial de R$ 1.500 e R$ 200 a cada volta.
- **Turno:** lança dois dados, anda, resolve a casa e pode comprar a propriedade livre. Tirar dupla dá nova jogada; a terceira dupla seguida leva à Prisão.
- **Prisão:** sai com dupla, pagando fiança de R$ 50 ou usando a carta de Saída livre; na terceira tentativa paga a fiança e anda.
- **Melhorias:** com o grupo de cor completo é possível construir de forma uniforme até 4 casas e 1 hotel; o aluguel sobe. É possível vender melhorias (metade do custo) e propriedades ao banco (metade do preço).
- **Dívidas e falência:** o saldo nunca fica negativo. Quem não consegue pagar fica com uma dívida pendente e pode vender melhorias e propriedades para quitá-la ou declarar falência, entregando seus bens ao credor (ou ao banco).
- **Negociação:** o jogador da vez propõe uma troca de dinheiro, propriedades (sem melhorias, uma ou várias) e cartas de Saída livre; o destinatário aceita ou recusa. Se a proposta não for válida, o formulário reabre com o que foi preenchido. Se escolher "Decidir depois", pode responder mais tarde pelo botão "Responder proposta".
- **Fim de partida:** sem limite, termina quando resta um jogador solvente; com limite de rodadas, vence o maior patrimônio (empates resultam em mais de um vencedor).

## Documentação

- [docs/CONTRATO.md](docs/CONTRATO.md): contrato entre a lógica e a interface (comandos, consultas, eventos e visões).
- [docs/PADROES.md](docs/PADROES.md): arquitetura, padrões de projeto aplicados, padrões descartados e princípios SOLID.

## Estrutura do projeto

Pacote base `br.edu.ifpb.donodopedaco`:

| Pacote | Conteúdo |
|---|---|
| `controle` | `ControladorDaPartida` (única porta de entrada da interface) e `JogadorInicial` |
| `controle.visao` | Visões imutáveis de jogadores, casas, dívidas, propostas e resultado da partida |
| `controle.observador` | Ouvintes (Observer) e difusão de eventos |
| `dominio.dados` | Dados, resultado do lançamento e controle de duplas |
| `dominio.jogador` | Jogador, estados livre/preso e regras de prisão |
| `dominio.tabuleiro` | Tabuleiro e casas (início, imposto, prisão, sorte ou revés...) |
| `dominio.propriedade` | Terrenos, comerciais, empresas, grupos de cor e gestão de patrimônio |
| `dominio.aluguel` | Políticas de aluguel (Strategy) |
| `dominio.carta` | Cartas de Sorte ou Revés e baralho |
| `dominio.divida` | Dívidas pendentes, fila de dívidas e falência |
| `dominio.negociacao` | Propostas de troca e itens negociáveis (dinheiro, propriedade, carta de Saída livre) |
| `dominio.partida` | Partida, fases do turno, modos de fim, desfecho, eventos do domínio e exceções |
| `ui` | Interface Swing (única parte que usa Swing) |

O domínio não depende de `controle` nem de `ui`, e `controle` não depende de `ui`.

## Autores

- Pedro Henrique: lógica do jogo
- Mateus de Souza Roseno: interface gráfica
