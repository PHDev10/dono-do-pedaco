# Contrato lógica ↔ interface

A interface (pacote `ui`) conversa **somente** com `br.edu.ifpb.donodopedaco.controle.ControladorDaPartida`.
Ela nunca recebe `Jogador` nem `Casa` mutáveis: só `JogadorVisao` e `CasaVisao` (records imutáveis).
Dinheiro é sempre `int`, em reais. Os enums `FaseDoTurno` (`dominio.partida`) e `TipoDeCasa` (`dominio.tabuleiro`) são apenas valores. Os pacotes de cada tipo estão em "Tipos que a interface importa" (**mudança de pacote** nesta versão).

## Mapa de pacotes

Base: `br.edu.ifpb.donodopedaco`.

| Pacote | Conteúdo |
|---|---|
| `controle` | `ControladorDaPartida` (única porta de entrada) e `JogadorInicial` |
| `controle.visao` | Visões imutáveis (`JogadorVisao`, `CasaVisao`) e o conversor domínio → visão |
| `controle.observador` | `OuvinteDaPartida` (Observer) e o difusor que traduz eventos do domínio |
| `dominio.dados` | `Dados` e `DadosAleatorios`, `ResultadoDosDados`, `DuplasDoTurno` |
| `dominio.jogador` | `Jogador`, estados livre/preso (State) e regras de prisão |
| `dominio.tabuleiro` | `Tabuleiro`, `Casa` e suas subclasses, `TipoDeCasa` |
| `dominio.propriedade` | `Propriedade`, `Terreno`, `EstabelecimentoComercial`, `Empresa`, `GrupoDeTerrenos`, `GestaoDePatrimonio` |
| `dominio.aluguel` | `PoliticaDeAluguel` (Strategy) e suas implementações |
| `dominio.carta` | Cartas de Sorte ou Revés, `Baralho` e embaralhadores |
| `dominio.partida` | `Partida` (turnos), fases, modos de fim, regras, eventos do domínio e exceções |
| `ui` | Janela Swing (só aqui existe Swing) |

## Tipos que a interface importa

**Mudança de pacote**: ajuste os imports da UI para estes endereços. A UI não deve importar nada além disto.

| Tipo | Pacote completo |
|---|---|
| `ControladorDaPartida` | `br.edu.ifpb.donodopedaco.controle` |
| `JogadorInicial` | `br.edu.ifpb.donodopedaco.controle` |
| `JogadorVisao` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `CasaVisao` | `br.edu.ifpb.donodopedaco.controle.visao` |
| `OuvinteDaPartida` | `br.edu.ifpb.donodopedaco.controle.observador` |
| `FaseDoTurno` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `ModoDeFim`, `ModoSemLimite`, `ModoComLimite` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `ComandoForaDeFaseException` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `AcaoNaoPermitidaException` | `br.edu.ifpb.donodopedaco.dominio.partida` |
| `TipoDeCasa` | `br.edu.ifpb.donodopedaco.dominio.tabuleiro` |

## Comandos

| Método | Quando |
|---|---|
| `iniciarPartida(List<JogadorInicial>, ModoDeFim)` | 2 a 6 jogadores, nomes únicos e não vazios. `new ModoSemLimite()` ou `new ModoComLimite(rodadas)` (ambos implementam `ModoDeFim`) |
| `lancarDados()` | fase `AGUARDANDO_DADOS` |
| `comprarPropriedade()` / `recusarCompra()` | fase `AGUARDANDO_DECISAO_DE_COMPRA` |
| `construir(indice)` / `venderMelhoria(indice)` / `venderAoBanco(indice)` | só o jogador da vez, nas fases `AGUARDANDO_DADOS` e `AGUARDANDO_FIM_DO_TURNO`. Recusa lança `AcaoNaoPermitidaException` com o motivo na mensagem |
| `encerrarTurno()` | fase `AGUARDANDO_FIM_DO_TURNO`. Se o jogador tirou dupla, ele volta a `AGUARDANDO_DADOS` (evento `jogadaExtra`) em vez de passar a vez |
| `pagarFianca()` / `usarCartaDeSaida()` | fase `AGUARDANDO_DADOS` e jogador da vez preso; senão `IllegalStateException` (ou `ComandoForaDeFaseException` se a fase estiver errada) |

Comando fora da fase lança `ComandoForaDeFaseException` (a mensagem diz o comando, a fase atual e a esperada).
Qualquer comando ou consulta antes de `iniciarPartida` lança `IllegalStateException`.

Consultas: `jogadores()`, `casas()`, `jogadorDaVez()`, `faseAtual()`.

Consultas de patrimônio (nunca lançam por regra; devolvem `false`/`0`): `podeConstruir(indice)`, `podeVenderMelhoria(indice)`, `podeVenderAoBanco(indice)` e `valorDeVendaAoBanco(indice)` (0 se a casa não é do jogador da vez). Todas valem para o jogador da vez e retornam `false` fora das fases `AGUARDANDO_DADOS` e `AGUARDANDO_FIM_DO_TURNO`.

## Fases do turno

| Fase | Botões habilitados | Próxima fase |
|---|---|---|
| `AGUARDANDO_DADOS` | Lançar | `AGUARDANDO_DECISAO_DE_COMPRA` se caiu em propriedade livre e tem saldo; senão `AGUARDANDO_FIM_DO_TURNO` |
| `AGUARDANDO_DECISAO_DE_COMPRA` | Comprar, Recusar | `AGUARDANDO_FIM_DO_TURNO` |
| `AGUARDANDO_FIM_DO_TURNO` | Encerrar turno | `AGUARDANDO_DADOS` (próximo jogador, ou o mesmo se tirou dupla) |
| `FIM_DE_PARTIDA` | nenhum | ainda não é alcançada (vem em prompt futuro) |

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
| `fimDePartida(vencedores)` | reservado (ainda não é disparado) |

## Visões

- `JogadorVisao(nome, personagem, saldo, posicao, falido, preso, cartasDeSaida)` (o construtor antigo de 5 campos continua existindo)
- `CasaVisao(indice, nome, tipo, preco, dono, grupo, nivelDeMelhoria, custoDeMelhoria)` (o construtor antigo de 6 campos continua existindo; `nivelDeMelhoria` vai de 0 a 5 e `custoDeMelhoria` é 0 fora dos terrenos): `preco` é 0 se a casa não se compra; `dono` é o nome do dono ou `null`; `grupo` é a cor do terreno (`""` nas demais). `grupo` foi acrescentado ao mínimo pedido para a UI poder colorir o tabuleiro.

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

**Mudança de pacote (refatoração pura):** as classes foram reorganizadas em subpacotes; nenhum comportamento ou assinatura mudou. Veja "Mapa de pacotes" e "Tipos que a interface importa".

A versão anterior (melhorias e venda ao banco) era aditiva:

1. Novos comandos: `construir(i)`, `venderMelhoria(i)`, `venderAoBanco(i)`.
2. Novas consultas para habilitar botões: `podeConstruir(i)`, `podeVenderMelhoria(i)`, `podeVenderAoBanco(i)`, `valorDeVendaAoBanco(i)`.
3. `CasaVisao` ganhou `nivelDeMelhoria` e `custoDeMelhoria` no fim; o construtor antigo foi mantido.
4. Novos eventos (default): `melhoriaConstruida`, `melhoriaVendida`, `propriedadeVendidaAoBanco`. Cada um vem acompanhado de `saldoAlterado`.
5. Ações recusadas lançam `AcaoNaoPermitidaException` (mensagem pronta para exibir); fase errada também usa essa exceção.
6. Versões anteriores (resumo): prisão, duplas e cartas (`pagarFianca`, `usarCartaDeSaida`, eventos `jogadorPreso`/`jogadorLiberto`/`cartaSacada`/`jogadaExtra`) e `ModoSemLimite`/`ModoComLimite` no lugar dos antigos métodos estáticos.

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
        ModoDeFim.semLimite());

controlador.lancarDados();
if (controlador.faseAtual() == FaseDoTurno.AGUARDANDO_DECISAO_DE_COMPRA) {
    controlador.comprarPropriedade();
}
controlador.encerrarTurno();
```

Exemplo completo e executável: `ui/Main` + `ui/JanelaDeExemplo`.
