# Padrões de projeto e arquitetura do Dono do Pedaço

Pacote base: `br.edu.ifpb.donodopedaco`. Os caminhos abaixo são relativos a `src/main/java/br/edu/ifpb/donodopedaco/`.

## 1. Visão geral da arquitetura

O projeto tem três camadas. A **interface** (`ui`, Swing) só conversa com o **controle** (`ControladorDaPartida`), além de poucos tipos de valor do domínio (as fases, os modos de fim e as exceções de `dominio.partida` e o `TipoDeCasa` de `dominio.tabuleiro`). O controle recebe comandos, delega ao **domínio** e devolve apenas visões imutáveis (`records`) e eventos (Observer). O domínio não conhece o controle nem a interface, e não usa Swing. Dentro do domínio, cada pacote tem uma responsabilidade: dados, jogador, tabuleiro, propriedade, aluguel, carta, dívida, negociação e partida.

```
   ui (Swing)
     |  comandos / consultas / eventos (so visoes imutaveis)
     v
   controle  --  controle.visao, controle.observador
     |  chama
     v
   dominio.partida  (coordena o turno)
     |-- dominio.jogador      (estado livre/preso)
     |-- dominio.tabuleiro    (casas)  --> dominio.propriedade --> dominio.aluguel
     |-- dominio.carta        (baralho e cartas)
     |-- dominio.divida       (dividas e falencia)
     |-- dominio.negociacao   (propostas de troca)
     '-- dominio.dados        (dados e duplas)
```

Há ciclos entre os pacotes do domínio: contando os `import`, 11 pares de pacotes dependem um do outro nos dois sentidos, e 8 dos 9 pacotes (todos menos `dados`) formam um único grupo cíclico. Um exemplo: `partida` usa `jogador`, e `jogador`, em `RegrasDaPrisao`, usa `EventosDaPartida`, que fica em `partida`. Isso foi aceito conscientemente: separar tudo exigiria interfaces extras sem ganho real em um projeto deste tamanho. O que **não** existe é dependência do domínio para `controle` ou `ui`.

## 2. Padrões aplicados

| Padrão | Tipo | Onde aparece | Problema que resolve | Por que foi escolhido |
|---|---|---|---|---|
| **Polimorfismo** | GRASP | `dominio/tabuleiro/Casa.java` (`aoParar`) e subclasses `CasaImposto`, `CasaPrisao`, `CasaVaParaPrisao`...; `dominio/carta/Carta.java` (`aplicar`) e subclasses `CartaPagar`, `CartaReceber`...; `dominio/negociacao/ItemDeNegociacao.java`; `dominio/partida/ModoDeFim.java` | Evitar `switch`/`if` por tipo: cada tipo de casa, carta, item ou modo de fim sabe o que fazer | O efeito de cair numa casa, sacar uma carta ou avaliar o fim de partida varia por tipo; a `Partida` só chama o método e não conhece os tipos |
| **Template Method** | GoF | `dominio/propriedade/Propriedade.java` (`impedimentoParaConstruir`, `impedimentoParaVenderMelhoria`, `impedimentoParaNegociar`, `impedimentoParaVenderAoBanco`, todos `final`); `Terreno.java` (ganchos `impedimentoEspecificoPara...`) | A mesma conferência de dono se repetia em cada operação de `Terreno` | O esqueleto confere o que vale para toda propriedade e só então chama o gancho; a subclasse não consegue esquecer a conferência de dono |
| **Indirection** | GRASP | `controle/observador/DifusorDeEventos.java`; `dominio/dados/Dados.java` | Ligar duas partes sem que uma conheça a outra | O difusor fica entre os eventos do domínio e os ouvintes da interface; `Dados` fica entre a partida e o sorteio |
| **Protected Variations** | GRASP | `dominio/dados/Dados.java`; `dominio/carta/Embaralhador.java`; `dominio/aluguel/PoliticaDeAluguel.java`; `dominio/partida/ModoDeFim.java` | Proteger o resto do código dos pontos que variam (sorte, ordem das cartas, cálculo de aluguel, regra de fim) | Cada ponto de variação fica atrás de uma interface pequena; trocar a implementação não afeta quem a usa |
| **Strategy** | GoF | `dominio/aluguel/PoliticaDeAluguel.java` e `AluguelDeTerreno`, `AluguelPorDados`, `AluguelPorQuantidade`; usadas por `dominio/propriedade/Propriedade.java` | Calcular o aluguel de formas diferentes (tabela de melhorias, dados, quantidade de comerciais) | O algoritmo muda por tipo de propriedade e é injetado na criação; novas regras não alteram `Propriedade` |
| **State** | GoF | `dominio/jogador/EstadoDoJogador.java`, `EstadoLivre`, `EstadoPreso`; usados por `Jogador` | O jogador reage de forma diferente aos dados, à fiança e à carta conforme esteja livre ou preso | Troca de `if (preso)` espalhado por dois objetos com o comportamento de cada estado, incluindo a contagem de tentativas na prisão |
| **Observer** | GoF | `controle/observador/OuvinteDaPartida.java`, `controle/observador/DifusorDeEventos.java`; no domínio, `dominio/partida/EventosDaPartida.java` | A interface precisa reagir a tudo que acontece (dados, compras, dívidas, propostas) sem o domínio conhecer a interface | O domínio emite eventos; o difusor os converte em visões e avisa os ouvintes. Os métodos `default` vazios deixam a UI implementar só os eventos de que precisa |
| **Controller** | GRASP | `controle/ControladorDaPartida.java` | Quem recebe os comandos da interface e coordena o domínio | Única porta de entrada: a UI não toca em `Partida`, `Jogador` ou `Casa` |
| **Information Expert** | GRASP | `dominio/jogador/Jogador.java` (saldo, patrimônio); `dominio/propriedade/GrupoDeTerrenos.java` (grupo completo, níveis); `dominio/propriedade/Terreno.java` (regras de construção e venda); `dominio/divida/GestaoDeDividas.java`; `dominio/negociacao/Proposta.java` | Decidir quem deve ter cada responsabilidade | Cada regra mora em quem tem os dados: o grupo sabe se está completo, o terreno sabe se pode receber melhoria, a proposta sabe se é válida |
| **Creator** | GRASP | `dominio/tabuleiro/Tabuleiro.java` (cria casas, grupos e empresas); `dominio/carta/CartasPadrao.java` (cria as cartas); `controle/ControladorDaPartida.java` (cria jogadores, tabuleiro e partida) | Quem instancia os objetos | Quem contém ou usa intimamente os objetos os cria; as casas e grupos só existem dentro do `Tabuleiro` |
| **Pure Fabrication** | GRASP | `dominio/carta/Baralho.java`; `dominio/negociacao/GerenteDeNegociacao.java`; `dominio/propriedade/GestaoDePatrimonio.java`; `dominio/divida/ProcessoDeFalencia.java`; `dominio/partida/OrdemDosTurnos.java`; `dominio/partida/ControleDeFase.java` | Conceitos que não existem no jogo de tabuleiro, mas mantêm as classes de domínio coesas | Evitam encher `Partida` e `Jogador` de código; cada classe tem uma responsabilidade clara |
| **Dependency Inversion** | SOLID | `dominio/dados/Dados.java` (`DadosAleatorios`); `dominio/carta/Embaralhador.java` (`EmbaralhadorAleatorio`); `dominio/jogador/SaidaDaPrisao.java`; `dominio/partida/ContextoDaJogada.java` | Código de alto nível dependendo de detalhes (`Random`, `Partida` inteira) | Os testes e a simulação injetam dados e baralho determinísticos; casas, cartas e prisão dependem de uma interface pequena em vez da `Partida` |
| **Baixo acoplamento / Alta coesão** | GRASP | `dominio/partida/ContextoDaJogada.java` e `JogadaEmAndamento`; `controle/visao/*`; `dominio/partida/AcoesDePatrimonio.java` e `AcoesDeNegociacao.java` | Mudar uma parte sem quebrar as outras | Casas e cartas só veem o contexto da jogada; a UI só vê visões imutáveis; a `Partida` compõe classes pequenas em vez de acumular tudo |
| **Adapter e Observer na interface** | GoF | `ui/AcoesDaPartida.java` (Adapter); `ui/ObservadorVisualDaPartida.java` (Observer) | Ligar os botões Swing ao controlador e atualizar a tela quando algo acontece | `PainelComandos` depende só da porta `Acoes`, que o Adapter implementa sobre o `ControladorDaPartida`; o Observer transforma os eventos em histórico e pede a atualização. Os diálogos ficam atrás de `DialogosDaPartida`, o que permite testar a janela sem abrir telas. A apresentação é separada do desenho: `ui/apresentacao/ApresentacaoDoTabuleiro.java` decide, sem Swing, o que cada casa mostra, e `ui/components/CasaPainel.java` só desenha |

### Como o projeto atende ao Aberto/Fechado (OCP), passo a passo

**Uma carta nova** (por exemplo "Receba R$ 50 de cada jogador ou avance"):
1. Criar uma subclasse de `Carta` em `dominio/carta/` implementando `aplicar(Jogador, ContextoDaJogada)`.
2. Incluí-la na lista de `CartasPadrao.criar()`.
`Baralho`, `CasaSorteOuReves`, `Partida` e o controle não mudam. (O único arquivo existente editado é a lista de cartas, que é o ponto de configuração do baralho.)

**Uma casa nova** (por exemplo "Parque de Diversões" que cobra uma taxa):
1. Criar uma subclasse de `Casa` em `dominio/tabuleiro/` implementando `aoParar` e `tipo()`.
2. Acrescentar o valor em `TipoDeCasa` e a casa na montagem do `Tabuleiro`.
`Partida`, o controle e as visões continuam iguais. O ponto de edição é a montagem do tabuleiro, que é onde o layout das 28 casas está definido. Na interface, `TextosDaInterface` ganha o nome do tipo novo (o compilador cobra).

**Um modo de fim novo** (por exemplo "vence quem chegar a R$ 5.000"):
1. Criar uma classe que implemente `ModoDeFim` (`avaliar`), podendo reutilizar `porSobrevivente`.
2. Passá-la a `ControladorDaPartida.iniciarPartida(...)`.
O domínio e o controle não mudam: é o caso mais próximo do OCP puro. Para o modo aparecer no diálogo inicial, porém, `DialogoDeInicio` e `FormularioDeInicio` precisam de uma opção nova.

## 3. Padrões considerados e descartados

- **Singleton**: nada precisa ter instância única global. O controlador e a partida são criados e passados, o que facilita os testes. Um Singleton esconderia a dependência.
- **Facade como classe à parte**: o `ControladorDaPartida` já cumpre o papel de uma fachada simples entre a `ui` e o domínio, por ser a única porta de entrada. Ele é, antes disso, o **Controller** do GRASP (recebe comandos e coordena), e uma segunda classe em cima dele só repassaria chamadas.
- **Mediator**: as classes do domínio já se comunicam por interfaces pequenas (`ContextoDaJogada`, `EventosDaPartida`). Um mediador central viraria uma God class.
- **Command**: os comandos da interface são métodos do controlador. Não há fila, desfazer ou refazer, que são os motivos para objetos-comando.
- **Memento**: não existe "desfazer" nem salvar/restaurar partida no escopo.
- **Factory Method / Abstract Factory**: as famílias de objetos (casas, cartas) são fixas e criadas em um lugar só (`Tabuleiro`, `CartasPadrao`). Uma fábrica abstrata não resolveria nenhum problema real.
- **Proxy**: não há acesso remoto, controle de acesso ou carga preguiçosa a esconder.

## 4. Princípios SOLID

- **S (responsabilidade única)**: `Partida` coordena o turno; `GestaoDeDividas` cuida das cobranças; `ProcessoDeFalencia` da falência; `GerenteDeNegociacao` das propostas; `OrdemDosTurnos` de quem joga e da contagem de rodadas.
- **O (aberto/fechado)**: novas cartas, casas, modos de fim, políticas de aluguel e itens de negociação entram criando classes, como descrito na seção 2. `ModoDeFim` e `ItemDeNegociacao` são os casos mais limpos.
- **L (substituição de Liskov)**: qualquer `Casa`, `Carta`, `PoliticaDeAluguel` ou `ModoDeFim` pode ser usado no lugar do tipo base. A `Partida` chama `aoParar` e `avaliar` sem saber qual subclasse recebeu.
- **I (segregação de interfaces)**: `ContextoDaJogada` expõe só o que uma jogada usa; `SaidaDaPrisao` só o que a prisão precisa; `OuvinteDaPartida` tem métodos `default` para a UI implementar apenas o que quer.
- **D (inversão de dependência)**: `Dados` e `Embaralhador` são interfaces; a simulação de partidas e os testes injetam versões determinísticas.

## 5. Testes

- **Terminal**: `mvn test` (ou `mvn clean test`, se aparecer "Nothing to compile").
- **Executor**: `mvn test-compile exec:java -Dexec.mainClass=br.edu.ifpb.donodopedaco.ExecutorDeTestes -Dexec.classpathScope=test`. Imprime cada teste com `[OK]` ou `[FALHOU]` e um resumo. Aceita filtro, por exemplo `-Dexec.args="dominio.negociacao"`. No VS Code, também dá para usar o botão *Run* acima do `main` de `ExecutorDeTestes`.
- **VS Code**: painel *Testing* (extensão Java Pack, abrindo a pasta com o `pom.xml`).
- **Suíte única**: `mvn test -Dtest=TodosOsTestesSuite` roda todos os testes por uma classe só.
- **Estrutura**: os testes espelham os pacotes do domínio e do controle (`dominio.partida`, `dominio.negociacao`, `dominio.propriedade`, `dominio.carta`, `controle`...). `BasePartidaTest` monta uma partida determinística e é reutilizado.
- **Simulação de partidas** (`controle/SimulacaoDePartidaTest`): 200 partidas sem limite e 200 com limite de 15 rodadas, de 2 a 6 jogadores, com sementes fixas e um bot (`JogadorAutomatico`) que usa só a API pública do controlador. Depois de cada passo verifica invariantes: saldo nunca negativo, donos consistentes, melhorias entre 0 e 5 e uniformes por grupo, uma única proposta pendente, fim dentro do limite de passos, resultado coerente e comandos recusados após o fim.
