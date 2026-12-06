# Dono do Pedaço

Jogo de tabuleiro digital inspirado no clássico Monopoly (Banco Imobiliário). Os jogadores percorrem o tabuleiro, compram propriedades, cobram aluguéis, negociam entre si e tentam levar os adversários à falência.

Projeto acadêmico da disciplina Padrões de Projeto de Software, do curso de Tecnologia em Sistemas para Internet (IFPB, Campus Guarabira). Não tem fins comerciais nem vínculo com os detentores das marcas Monopoly ou Banco Imobiliário.

> **Status:** em desenvolvimento. As funcionalidades abaixo são o planejado para a primeira versão.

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

O contrato entre a lógica e a interface está em [docs/CONTRATO.md](docs/CONTRATO.md).

## Autores

- Pedro Henrique: lógica do jogo
- Mateus de Souza Roseno: interface gráfica
