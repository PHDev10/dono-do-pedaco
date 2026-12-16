# Contrato lógica ↔ interface

A interface (pacote `ui`) conversa **somente** com `br.edu.ifpb.donodopedaco.controle.ControladorDaPartida`.
Ela nunca recebe `Jogador` nem `Casa` mutáveis: só `JogadorVisao` e `CasaVisao` (records imutáveis).
Dinheiro é sempre `int`, em reais. Os enums `FaseDoTurno` (`dominio.partida`) e `TipoDeCasa` (`dominio.tabuleiro`) são apenas valores. Os pacotes de cada tipo estão em "Tipos que a interface importa".

## Mapa de pacotes

Base: `br.edu.ifpb.donodopedaco`.

| Pacote | Conteúdo |
|---|---|
| `controle` | `ControladorDaPartida` (única porta de entrada) e `JogadorInicial` |
| `controle.visao` | Visões imutáveis (`JogadorVisao`, `CasaVisao`, `DividaVisao`, `ResumoDoJogador`, `ResultadoDaPartida`, `PropostaVisao`), os itens de troca (`ItemOferecido` e suas três implementações) e o conversor domínio → visão |
| `controle.observador` | `OuvinteDaPartida` (Observer) e o difusor que traduz eventos do domínio |
| `dominio.dados` | `Dados` e `DadosAleatorios`, `ResultadoDosDados`, `DuplasDoTurno` |
| `dominio.jogador` | `Jogador`, estados livre/preso (State) e regras de prisão |
| `dominio.tabuleiro` | `Tabuleiro`, `Casa` e suas subclasses, `TipoDeCasa` |
| `dominio.propriedade` | `Propriedade`, `Terreno`, `EstabelecimentoComercial`, `Empresa`, `GrupoDeTerrenos`, `GestaoDePatrimonio` |
| `dominio.aluguel` | `PoliticaDeAluguel` (Strategy) e suas implementações |
| `dominio.carta` | Cartas de Sorte ou Revés, `Baralho` e embaralhadores |
| `dominio.divida` | Dívidas pendentes, fila de dívidas, `GestaoDeDividas` e `ProcessoDeFalencia` |
| `dominio.negociacao` | Proposta de troca, itens de negociação (dinheiro, propriedade, carta de Saída livre) e `GerenteDeNegociacao` |
| `dominio.partida` | `Partida` (turnos), fases, modos de fim, desfecho, regras, eventos do domínio e exceções |
| `ui` | Interface Swing: janela, painéis (`ui.components`), diálogos (`ui.dialogos`) e apresentação sem Swing (`ui.apresentacao`: textos, cores e geometria do tabuleiro); só em `ui` existe Swing |

## Tipos que a interface importa

A UI não deve importar nada além disto.

| Tipo | Pacote completo |
|---|---|
| `ControladorDaPartida` | `br.edu.ifpb.donodopedaco.controle` |
| `JogadorInicial` | `br.edu.ifpb.donodopedaco.controle` |
| `JogadorVisao` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `CasaVisao` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `DividaVisao` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `ResultadoDaPartida` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `ResumoDoJogador` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `PropostaVisao` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `ItemOferecido`, `OfertaDinheiro`, `OfertaPropriedade`, `OfertaCartaDeSaida` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `OuvinteDaPartida` | `br.edu.ifpb.donodopedaco.controle.observador` |
| `FaseDoTurno` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `ModoDeFim`, `ModoSemLimite`, `ModoComLimite` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `ComandoForaDeFaseException` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `AcaoNaoPermitidaException` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `TipoDeCasa` | `br.edu.ifpb.donodopedaco.dominio.tabuleiro` |

## Comandos

| Método | Quando |
|---|---|
| `iniciarPartida(List<JogadorInicial>, ModoDeFim)` | 2 a 6 jogadores (`ControladorDaPartida.MINIMO_DE_JOGADORES` e `MAXIMO_DE_JOGADORES`), nomes únicos e não vazios. `new ModoSemLimite()` ou `new ModoComLimite(rodadas)` (ambos implementam `ModoDeFim`) |
| `lancarDados()` | fase `AGUARDANDO_DADOS` |
| `comprarPropriedade()` / `recusarCompra()` | fase `AGUARDANDO_DECISAO_DE_COMPRA` |
| `construir(indice)` / `venderMelhoria(indice)` / `venderAoBanco(indice)` | só o jogador da vez. `construir` vale em `AGUARDANDO_DADOS` e `AGUARDANDO_FIM_DO_TURNO`; `venderMelhoria` e `venderAoBanco` valem também em `AGUARDANDO_QUITACAO`. Recusa lança `AcaoNaoPermitidaException` com o motivo na mensagem |
| `encerrarTurno()` | fase `AGUARDANDO_FIM_DO_TURNO`. Se o jogador tirou dupla, ele volta a `AGUARDANDO_DADOS` (evento `jogadaExtra`) em vez de passar a vez |
| `quitarDivida()` | fase `AGUARDANDO_QUITACAO`: tenta pagar a dívida mais antiga; sem saldo lança `AcaoNaoPermitidaException` |
| `declararFalencia()` | fase `AGUARDANDO_QUITACAO` (só o jogador da vez): entrega tudo ao credor (ou ao banco), sai da partida e passa a vez |
| `proporTroca(destinatario, oferece, pede)` | só o jogador da vez, nas fases `AGUARDANDO_DADOS`, `AGUARDANDO_FIM_DO_TURNO` e `AGUARDANDO_QUITACAO`. `destinatario` é o nome do jogador; `oferece` e `pede` são `List<ItemOferecido>`. Recusa lança `AcaoNaoPermitidaException` com o motivo. Em `FIM_DE_PARTIDA` lança `ComandoForaDeFaseException` |
| `aceitarProposta(nome)` / `recusarProposta(nome)` | fase `AGUARDANDO_RESPOSTA_DE_PROPOSTA`; `nome` é o destinatário (outro nome lança `AcaoNaoPermitidaException`) |
| `cancelarProposta()` | fase `AGUARDANDO_RESPOSTA_DE_PROPOSTA`; desistência do proponente (o jogador da vez) |
| `pagarFianca()` / `usarCartaDeSaida()` | fase `AGUARDANDO_DADOS` e jogador da vez preso; senão `IllegalStateException` (ou `ComandoForaDeFaseException` se a fase estiver errada) |

Comando fora da fase lança `ComandoForaDeFaseException` (a mensagem é para o usuário; `comando()` e `faseAtual()` dizem o detalhe).
Qualquer comando ou consulta antes de `iniciarPartida` lança `IllegalStateException`.

Consultas de negociação: `propostaPendente()` (`Optional<PropostaVisao>`) e `podeNegociar()` (`true` nas três fases em que `proporTroca` vale).

Consultas: `jogadores()`, `casas()`, `jogadorDaVez()`, `faseAtual()`, `dividaPendente()` (`Optional<DividaVisao>`, a dívida que `quitarDivida()` tentaria pagar), `rodadaAtual()` (começa em 1), `resultado()` (`Optional<ResultadoDaPartida>`, vazio até o fim) e `patrimonioDe(nome)` (saldo + preço das propriedades + custo das melhorias; `IllegalArgumentException` para nome desconhecido).

Consultas de patrimônio (nunca lançam por regra; devolvem `false`/`0`): `podeConstruir(indice)`, `podeVenderMelhoria(indice)`, `podeVenderAoBanco(indice)` e `valorDeVendaAoBanco(indice)` (0 se a casa não é do jogador da vez). Todas valem para o jogador da vez e retornam `false` fora das fases `AGUARDANDO_DADOS` e `AGUARDANDO_FIM_DO_TURNO`; `podeVenderMelhoria` e `podeVenderAoBanco` também valem em `AGUARDANDO_QUITACAO`.

Consultas de prisão e dívida (valem para o jogador da vez, usam a mesma checagem do comando e devolvem `false` fora da fase, sem lançar exceção por regra): `podePagarFianca()` (preso, em `AGUARDANDO_DADOS` e com saldo de pelo menos R$ 50), `podeUsarCartaDeSaida()` (preso, em `AGUARDANDO_DADOS` e com carta) e `podeQuitarDivida()` (em `AGUARDANDO_QUITACAO` e com saldo que cobre a dívida atual). A interface habilita os botões só por elas, sem recalcular regras.

## Fases do turno

| Fase | Botões habilitados | Próxima fase |
|---|---|---|
| `AGUARDANDO_DADOS` | Lançar; Pagar fiança e Usar carta, se as consultas permitirem | `AGUARDANDO_DECISAO_DE_COMPRA` se caiu em propriedade livre e tem saldo; senão `AGUARDANDO_FIM_DO_TURNO` |
| `AGUARDANDO_DECISAO_DE_COMPRA` | Comprar, Recusar | `AGUARDANDO_FIM_DO_TURNO` |
| `AGUARDANDO_FIM_DO_TURNO` | Encerrar turno | `AGUARDANDO_DADOS` (próximo jogador, ou o mesmo se tirou dupla) |
| `AGUARDANDO_QUITACAO` | Quitar dívida, Declarar falência, Vender melhoria, Vender ao banco | `AGUARDANDO_DECISAO_DE_COMPRA` ou `AGUARDANDO_FIM_DO_TURNO` quando a fila de dívidas esvazia (a mesma de antes da dívida); passa a vez se declarou falência |
| `AGUARDANDO_RESPOSTA_DE_PROPOSTA` | Responder proposta (destinatário: abre Aceitar, Recusar ou Decidir depois); Cancelar proposta (proponente) | a fase em que estava antes da proposta |
| `FIM_DE_PARTIDA` | nenhum | final; todo comando lança `ComandoForaDeFaseException` |

## Eventos (`OuvinteDaPartida`, todos `default` vazios)

Registre com `adicionarOuvinte(...)`. Os eventos chegam durante o comando que os causou; quando `ofertaDeCompra` chega, `faseAtual()` já é `AGUARDANDO_DECISAO_DE_COMPRA`.

| Evento | Quando |
|---|---|
| `dadosLancados(jogador, d1, d2)` | após lançar |
| `jogadorMovido(jogador, origem, destino)` | após andar |
| `voltaCompleta(jogador, bonus)` | passou ou caiu no Início (R$ 200) |
| `saldoAlterado(jogador)` | qualquer mudança de saldo (visão já atualizada) |
| `ofertaDeCompra(jogador, casa)` | caiu em propriedade livre e pode pagar |
| `propriedadeComprada(jogador, casa)` / `compraRecusada(jogador, casa)` | decisão tomada |
| `aluguelPago(pagador, dono, casa, valor)` | caiu em propriedade de outro |
| `impostoPago(jogador, valor)` | caiu em casa de imposto |
| `mudancaDeVez(novoJogadorDaVez)` | após `encerrarTurno()` |
| `jogadorPreso(jogador, motivo)` | foi para a Prisão (casa, carta ou 3ª dupla) |
| `jogadorLiberto(jogador, motivo)` | saiu da Prisão (dupla, fiança ou carta) |
| `cartaSacada(jogador, texto)` | caiu em Sorte ou Revés; `texto` é a carta |
| `jogadaExtra(jogador)` | tirou dupla e joga de novo |
| `melhoriaConstruida(jogador, casa, nivel)` / `melhoriaVendida(jogador, casa, nivel)` | `nivel` é o novo nível do terreno (0 a 5; 5 = hotel) |
| `propriedadeVendidaAoBanco(jogador, casa, valor)` | venda ao banco concluída |
| `dividaPendente(devedor, credor, valor)` | saldo não cobre uma cobrança; `credor` é o nome do jogador ou `"Banco"`; fase vira `AGUARDANDO_QUITACAO` |
| `dividaQuitada(devedor, valor)` | dívida paga (vem com `saldoAlterado`; `aluguelPago`/`impostoPago` só chegam quando o pagamento ocorre de fato) |
| `jogadorFalido(jogador, credor)` | falência declarada; `credor` é o nome ou `"Banco"` |
| `propostaFeita(proposta)` | proposta registrada; logo depois a fase vira `AGUARDANDO_RESPOSTA_DE_PROPOSTA` (consulte `propostaPendente()` depois do comando, não dentro do evento) |
| `propostaAceita(proposta)` | troca executada (vem com `saldoAlterado` dos dois lados) |
| `propostaRecusada(proposta)` | destinatário recusou |
| `propostaCancelada(proposta, motivo)` | proponente desistiu ou a revalidação no aceite falhou |
| `fimDePartida(ResultadoDaPartida)` | partida acabou; `resultado()` já está disponível. O antigo `fimDePartida(List<JogadorVisao>)` continua existindo e também é disparado |

## Visões

- `JogadorVisao(nome, personagem, saldo, posicao, falido, preso, cartasDeSaida)` (o construtor antigo de 5 campos continua existindo)
- `DividaVisao(devedor, credor, valor)`: `credor` é o nome do jogador ou `"Banco"`.
- `ResumoDoJogador(nome, personagem, saldoFinal, patrimonio, propriedades, falido, rodadaDaFalencia)`: `propriedades` é a quantidade; `rodadaDaFalencia` é 0 se não faliu.
- `ResultadoDaPartida(motivo, vencedores, rodadasJogadas, resumos)`: `vencedores` é a lista de nomes (vários em caso de empate); `resumos` vem ordenado: não falidos primeiro, depois maior patrimônio.
- As listas de `ResultadoDaPartida` e `PropostaVisao` são cópias imutáveis.
- `PropostaVisao(proponente, destinatario, oferece, pede)`: `oferece` e `pede` são listas de textos já prontos ("R$ 100", "Mangabeira (casa 8)", "1 carta de Saída livre").
- `ItemOferecido` (interface selada) com os records públicos `OfertaDinheiro(int valor)`, `OfertaPropriedade(int indiceDaCasa)` e `OfertaCartaDeSaida(int quantidade)`. Crie com `new`, por exemplo `new OfertaDinheiro(100)`.
- `CasaVisao(indice, nome, tipo, preco, dono, grupo, nivelDeMelhoria, custoDeMelhoria)` (o construtor antigo de 6 campos continua existindo; `nivelDeMelhoria` vai de 0 a 5 e `custoDeMelhoria` é 0 fora dos terrenos): `preco` é 0 se a casa não se compra; `dono` é o nome do dono ou `null`; `grupo` é a cor do terreno (`""` nas demais). `grupo` foi acrescentado ao mínimo pedido para a UI poder colorir o tabuleiro.

## Interface (pacote `ui`)

Nada desta seção faz parte do contrato com a lógica; serve para quem mexe na interface.

- **Tabuleiro** (`PainelTabuleiro`): cada casa (`CasaPainel`) mostra o número, o nome em até 2 linhas, a faixa do grupo de cor, o dono (na cor dele), o nível (`C1` a `C4` ou `Hotel`) e as fichas dos jogadores com a inicial. Ficha quadrada com "P" é jogador preso; borda grossa é o jogador da vez; falido não aparece. O nome completo, o tipo, o preço, o dono e o nível ficam no tooltip.
- **Atualização**: `PainelTabuleiro.atualizar(casas, jogadores, jogadorDaVez)` (`jogadorDaVez` é `null` depois do fim), `destacarCasa(indice)` (`-1` para nenhuma) e `aoClicarNaCasa(IntConsumer)`.
- **Seleção**: clicar numa casa chama `PainelInformacoes.selecionarCasa(indice)`; selecionar na lista destaca a casa no tabuleiro. A `JanelaPrincipal` liga os dois painéis, que não se conhecem.
- **Apresentação sem Swing** (`ui.apresentacao`): `ApresentacaoDoTabuleiro` monta uma `DescricaoDaCasa` (com as `FichaDeJogador`) para cada casa; `PaletaDoTabuleiro` tem as cores por grupo (cinza se desconhecido), tipo de casa e jogador; `GradeDoTabuleiro`, `GradeDeFichas` e `QuebraDeTexto` fazem a geometria; `TextosDaInterface` traduz fases e tipos, cuida do plural e do título da janela.
- **Troca**: `DialogosDaPartida.abrirTroca(OpcoesDeTroca)` devolve um `FormularioDeTroca`. Cada lado tem dinheiro, várias propriedades e a quantidade de cartas de Saída livre (`JogadorVisao.cartasDeSaida()`). Se o domínio recusar a proposta, o motivo é avisado e o mesmo formulário reabre com os valores preenchidos, até dar certo ou o usuário cancelar. Proposta recusada assim não vai para o histórico.
- **Diálogos em português**: `RotulosDosDialogos` troca os botões padrão do `JOptionPane` por "Sim", "Não" e "Cancelar".
- **Confirmações** (`Confirmacoes`): falência, venda ao banco (`confirmarVendaAoBanco(nomeDaCasa, valor)`) e fechamento da janela (`confirmarEncerramento()`) começam na opção que não faz nada. A `JanelaPrincipal` fecha sem perguntar depois do fim da partida.
- **Proposta**: a pergunta ao destinatário lista um item por linha (`PainelDaProposta`).
- **Dicas**: os botões que dependem de condição explicam no tooltip quando funcionam.
- **Diálogo inicial**: nome e personagem são obrigatórios, com até 18 caracteres.

## As 28 casas (índices fixos)

Perímetro de uma grade 8x8, sentido horário a partir do Início. Cantos: 0, 7, 14, 21.

| # | Tipo | Nome | Preço | Aluguel / valor |
|---|---|---|---|---|
| 0 | INICIO | Início | - | - |
| 1 | TERRENO (Marrom) | Alto do Mateus | 60 | 4 |
| 2 | TERRENO (Marrom) | Mandacaru | 60 | 4 |
| 3 | SORTE_OU_REVES | Sorte ou Revés | - | - |
| 4 | EMPRESA | Companhia de Água do Brejo | 150 | dados × 4 (× 10 com as 3) |
| 5 | ESTABELECIMENTO_COMERCIAL | Feira Central de Guarabira | 200 | 25 × comerciais do dono |
| 6 | TERRENO (Azul-claro) | Cristo Redentor | 100 | 8 |
| 7 | PRISAO | Prisão (visita) | - | - |
| 8 | TERRENO (Azul-claro) | Mangabeira | 100 | 8 |
| 9 | IMPOSTO | Imposto de Renda | - | R$ 200 |
| 10 | TERRENO (Azul-claro) | Bancários | 120 | 10 |
| 11 | EMPRESA | Energia do Sertão | 150 | dados × 4 (× 10 com as 3) |
| 12 | SORTE_OU_REVES | Sorte ou Revés | - | - |
| 13 | TERRENO (Rosa) | Manaíra | 160 | 12 |
| 14 | DESCANSO | Descanso | - | - |
| 15 | TERRENO (Rosa) | Tambaú | 160 | 12 |
| 16 | ESTABELECIMENTO_COMERCIAL | Mercado Central de Campina Grande | 200 | 25 × comerciais do dono |
| 17 | TERRENO (Rosa) | Cabo Branco | 180 | 14 |
| 18 | EMPRESA | Telefonia do Cariri | 150 | dados × 4 (× 10 com as 3) |
| 19 | SORTE_OU_REVES | Sorte ou Revés | - | - |
| 20 | TERRENO (Laranja) | Praia do Jacaré | 220 | 18 |
| 21 | VA_PARA_PRISAO | Vá para a Prisão | - | - |
| 22 | TERRENO (Laranja) | Praia de Intermares | 220 | 18 |
| 23 | ESTABELECIMENTO_COMERCIAL | Mangabeira Shopping | 200 | 25 × comerciais do dono |
| 24 | TERRENO (Laranja) | Praia de Tambaba | 240 | 20 |
| 25 | IMPOSTO | Taxa de Luxo | - | R$ 100 |
| 26 | ESTABELECIMENTO_COMERCIAL | Casa do Artesão | 200 | 25 × comerciais do dono |
| 27 | TERRENO (Marrom) | Valentina | 80 | 6 |

A Prisão (7) é só visita para quem passa; quem é preso fica nessa casa.

## Regras de prisão, duplas e cartas

- **Ir para a Prisão** (casa 21, carta ou 3ª dupla seguida): o jogador vai para a casa 7 sem andar casa a casa e sem bônus de volta.
- **Sair da Prisão**: tirar dupla (anda a soma, mas não joga de novo), `pagarFianca()` (R$ 50, antes de lançar) ou `usarCartaDeSaida()`. Na 3ª tentativa sem dupla paga R$ 50 e anda o valor lançado. Preso ainda recebe aluguel e é cobrado por cartas.
- **Dupla**: o jogador joga de novo depois de resolver a casa e clicar em Encerrar turno. A 3ª dupla seguida vai direto para a Prisão, sem andar.
- **Cartas** (14, baralho embaralhado; a usada vai para o fim): receber/pagar valor, avançar até uma casa (com bônus se passar pelo Início), voltar 3 casas, ir para a Prisão, Saída livre da Prisão (fica com o jogador até usar), pagar/receber de todos.

## Dívidas, falência e fim de partida

- **Saldo nunca fica negativo.** Se o saldo cobre a cobrança (aluguel, imposto, carta, fiança obrigatória), ela é paga na hora. Senão nasce uma dívida pendente e a fase vira `AGUARDANDO_QUITACAO`. Com dívida na fila, novas cobranças também entram na fila (ordem de chegada). Cartas "pagar a todos" geram uma dívida por credor.
- **Em `AGUARDANDO_QUITACAO`** só valem `venderMelhoria`, `venderAoBanco`, `quitarDivida` e `declararFalencia`. Dupla com dívida: depois de quitar, a jogada extra é mantida. "Receber de todos" tira de cada um no máximo o que ele tem (não gera dívida).
- **Fiança obrigatória** (3ª tentativa na prisão) sem saldo vira dívida com o banco; o jogador é solto e anda normalmente.
- **Falência**: saldo, propriedades (sem melhorias) e cartas de Saída livre vão para o credor da dívida atual; se o credor é o banco, as propriedades voltam a ficar à venda e as cartas voltam ao baralho. As dívidas pendentes são canceladas, o turno acaba e o jogador sai da rotação (`falido = true` na `JogadorVisao`).
- **`ModoSemLimite`**: termina quando resta um único jogador solvente, que vence.
- **`ModoComLimite(n)`**: termina ao fim da rodada `n`; vence o maior patrimônio (empate gera vários vencedores). Se sobrar um só jogador antes disso, ele vence (motivo "Todos os outros jogadores faliram"). A rodada fecha quando todos os jogadores jogaram; falidos não contam.

## Negociação entre jogadores

- Só o jogador da vez propõe, em `AGUARDANDO_DADOS`, `AGUARDANDO_FIM_DO_TURNO` e `AGUARDANDO_QUITACAO` (o devedor pode vender propriedade a outro jogador; a dívida continua pendente e só sai com `quitarDivida()`). Não vale em `AGUARDANDO_DECISAO_DE_COMPRA`, `AGUARDANDO_RESPOSTA_DE_PROPOSTA` nem `FIM_DE_PARTIDA`. Preso pode negociar.
- Na interface, a pergunta ao destinatário aparece sozinha uma vez por proposta. "Decidir depois" (ou fechar o diálogo) deixa a proposta pendente, e o botão "Responder proposta" abre a pergunta de novo, quantas vezes for preciso. O proponente ainda pode cancelar.
- Uma proposta pendente por vez. O destinatário é outro jogador não falido. É preciso ao menos um item de cada lado, sem item repetido no mesmo lado (um item de dinheiro, um de cartas e propriedades distintas).
- Cada um só entrega o que tem: saldo, propriedade própria, cartas de Saída livre. Valor e quantidade positivos.
- **Propriedade com melhorias não entra na troca**, nem nenhum terreno de um grupo em que algum terreno tenha melhorias: venda as melhorias antes.
- Ao aceitar, tudo é validado de novo. Se o estado mudou e a troca não é mais possível, a proposta é cancelada (`propostaCancelada` com o motivo) e `aceitarProposta` lança `AcaoNaoPermitidaException`. A execução é atômica: tudo ou nada.
- O jogador da vez não muda durante a negociação, e a fase volta à de antes da proposta ao aceitar, recusar ou cancelar. Depois da troca o aluguel de grupo completo e o patrimônio já refletem os novos donos.
- Uma proposta pendente é cancelada se algum dos lados sai da partida.

## Melhorias, aluguel de terreno e venda ao banco

- **Grupo completo**: com os 3 terrenos do grupo, o aluguel base dobra, desde que nenhum terreno do grupo tenha melhorias.
- **Níveis**: 0 (sem melhoria), 1 a 4 casas e 5 = hotel. Com melhoria, vale a tabela do terreno (abaixo); os demais terrenos do grupo, ainda sem melhoria, voltam ao aluguel base.
- **Construir**: só em terreno, com grupo completo, saldo suficiente, abaixo do hotel e de forma uniforme (só no terreno de menor nível do grupo). Paga o custo do grupo.
- **Vender melhoria**: devolve metade do custo, sempre do terreno de maior nível do grupo.
- **Vender ao banco**: qualquer propriedade sua; devolve metade do preço; no caso de terreno, só se nenhum terreno do grupo tem melhorias. A propriedade volta a ficar sem dono e comprável.

Custo de cada melhoria: Marrom e Azul-claro R$ 50; Rosa e Laranja R$ 100. Tabelas por nível (clássicas do Monopoly, escaladas para o nosso preço e arredondadas para múltiplos de 5):

| # | Terreno | Preço | Base | 1 casa | 2 casas | 3 casas | 4 casas | Hotel |
|---|---|---|---|---|---|---|---|---|
| 1 | Alto do Mateus | 60 | 4 | 10 | 30 | 90 | 160 | 250 |
| 2 | Mandacaru | 60 | 4 | 20 | 60 | 180 | 320 | 450 |
| 27 | Valentina | 80 | 6 | 25 | 80 | 240 | 425 | 600 |
| 6 | Cristo Redentor | 100 | 8 | 30 | 90 | 270 | 400 | 550 |
| 8 | Mangabeira | 100 | 8 | 30 | 90 | 270 | 400 | 550 |
| 10 | Bancários | 120 | 10 | 40 | 100 | 300 | 450 | 600 |
| 13 | Manaíra | 160 | 12 | 55 | 170 | 515 | 715 | 855 |
| 15 | Tambaú | 160 | 12 | 55 | 170 | 515 | 715 | 855 |
| 17 | Cabo Branco | 180 | 14 | 70 | 205 | 565 | 790 | 1015 |
| 20 | Praia do Jacaré | 220 | 18 | 85 | 245 | 670 | 915 | 1160 |
| 22 | Praia de Intermares | 220 | 18 | 85 | 245 | 670 | 915 | 1160 |
| 24 | Praia de Tambaba | 240 | 20 | 95 | 265 | 720 | 960 | 1200 |

Comerciais e empresas não aceitam melhorias e seu aluguel não mudou; podem ser vendidos ao banco (metade do preço).

## Mudanças desta versão

Para a interface, todas aditivas:

1. Novos comandos: `proporTroca(...)`, `aceitarProposta(nome)`, `recusarProposta(nome)`, `cancelarProposta()`.
2. Novas consultas: `propostaPendente()`, `podeNegociar()`, `podePagarFianca()`, `podeUsarCartaDeSaida()` e `podeQuitarDivida()`.
3. Nova fase `AGUARDANDO_RESPOSTA_DE_PROPOSTA`. Quem tem um `switch` sobre `FaseDoTurno` deve tratá-la.
4. Novas visões em `controle.visao`: `PropostaVisao`, `ItemOferecido`, `OfertaDinheiro`, `OfertaPropriedade`, `OfertaCartaDeSaida`.
5. Novos eventos (default): `propostaFeita`, `propostaAceita`, `propostaRecusada`, `propostaCancelada`.
6. Novo pacote interno `dominio.negociacao` (a UI não o importa).
7. `ComandoForaDeFaseException` ganhou `comando()` e `faseAtual()`; as mensagens de fase não citam mais nomes internos.
8. `ControladorDaPartida` publica `MINIMO_DE_JOGADORES` e `MAXIMO_DE_JOGADORES`.
9. Removidos de `ModoDeFim` os métodos de consulta de limite, que ninguém chamava (o record `ModoComLimite` continua expondo o seu).

Histórico: dívidas, falência e fim de partida (`quitarDivida`, `declararFalencia`, `AGUARDANDO_QUITACAO`, `ResultadoDaPartida`); refatoração de pacotes (nenhuma assinatura mudou); melhorias e venda ao banco (`construir`, `venderMelhoria`, `venderAoBanco`, consultas `pode*`, eventos de melhoria); prisão, duplas e cartas (`pagarFianca`, `usarCartaDeSaida`, eventos `jogadorPreso`/`jogadorLiberto`/`cartaSacada`/`jogadaExtra`) e `ModoSemLimite`/`ModoComLimite` no lugar dos antigos métodos estáticos.

## Exemplo de uso

```java
ControladorDaPartida controlador = new ControladorDaPartida();
controlador.adicionarOuvinte(new OuvinteDaPartida() {
    @Override
    public void ofertaDeCompra(JogadorVisao jogador, CasaVisao casa) {
        // habilitar Comprar/Recusar e mostrar casa.nome() e casa.preco()
    }
});
controlador.iniciarPartida(
        List.of(new JogadorInicial("Ana", "Chapéu"), new JogadorInicial("Bruno", "Carro")),
        new ModoSemLimite());

controlador.lancarDados();
if (controlador.faseAtual() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
    controlador.comprarPropriedade();
}
controlador.encerrarTurno();
```

Exemplo completo e executável: `ui/Main` + `ui/JanelaPrincipal`.
