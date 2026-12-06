# Dono do Pedaço

Jogo de tabuleiro digital inspirado no clássico Monopoly (Banco Imobiliário). Os jogadores percorrem o tabuleiro, compram propriedades, cobram aluguéis, negociam entre si e tentam levar os adversários à falência.

Projeto acadêmico da disciplina Padrões de Projeto de Software, do curso de Tecnologia em Sistemas para Internet (IFPB, Campus Guarabira). Não tem fins comerciais nem vínculo com os detentores das marcas Monopoly ou Banco Imobiliário.

> **Status:** em desenvolvimento. O domínio já cobre dívidas, falência, negociação entre jogadores e fim de partida; a interface completa está em construção.

## Funcionalidades planejadas

- Partidas locais de 2 a 6 jogadores, em interface gráfica, em um tabuleiro de 28 casas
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

O código busca baixo acoplamento, alta coesão, polimorfismo e abertura para extensão sem modificação, aplicando padrões GRASP e GoF onde resolvem um problema real. A justificativa de cada padrão será documentada junto com a implementação.

## Instalação e execução

Requisitos: JDK 21 e Maven.

```
mvn test                # executa os testes
mvn compile exec:java   # abre a janela de exemplo
```

### Executando os testes

- **Terminal:** `mvn clean test` (o `clean` evita o aviso "Nothing to compile" do Maven).
- **VS Code:**
  1. Instale a extensão recomendada (o VS Code sugere o pacote *Extension Pack for Java*, `vscjava.vscode-java-pack`, ao abrir a pasta).
  2. Abra a pasta do projeto (a que contém o `pom.xml`) como raiz do workspace, não uma pasta acima dela.
  3. Aguarde o status "Java: Ready" na barra inferior.
  4. Abra o painel *Testing* (ícone de frasco) e execute os testes.
  5. Se os testes não aparecerem: `Ctrl+Shift+P` → "Java: Clean Java Language Server Workspace" → Restart and delete.

O contrato entre a lógica e a interface está em [docs/CONTRATO.md](docs/CONTRATO.md).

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
