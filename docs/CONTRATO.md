# Contrato lógica ↔ interface

A interface (pacote `ui`) conversa **somente** com `br.edu.ifpb.donodopedaco.controle.ControladorDaPartida`.
Ela nunca recebe `Jogador` nem `Casa` mutáveis: só `JogadorVisao` e `CasaVisao` (records imutáveis).
Dinheiro é sempre `int`, em reais. Os enums `FaseDoTurno` e `TipoDeCasa` ficam em `dominio` (são apenas valores).

## Comandos

| Método | Quando |
|---|---|
| `iniciarPartida(List<JogadorInicial>, ModoDeFim)` | 2 a 6 jogadores, nomes únicos e não vazios. `new ModoSemLimite()` ou `new ModoComLimite(rodadas)` (ambos implementam `ModoDeFim`) |
| `lancarDados()` | fase `AGUARDANDO_DADOS` |
| `comprarPropriedade()` / `recusarCompra()` | fase `AGUARDANDO_DECISAO_DE_COMPRA` |
| `encerrarTurno()` | fase `AGUARDANDO_FIM_DO_TURNO`. Se o jogador tirou dupla, ele volta a `AGUARDANDO_DADOS` (evento `jogadaExtra`) em vez de passar a vez |
| `pagarFianca()` / `usarCartaDeSaida()` | fase `AGUARDANDO_DADOS` e jogador da vez preso; senão `IllegalStateException` (ou `ComandoForaDeFaseException` se a fase estiver errada) |

Comando fora da fase lança `ComandoForaDeFaseException` (a mensagem diz o comando, a fase atual e a esperada).
Qualquer comando ou consulta antes de `iniciarPartida` lança `IllegalStateException`.

Consultas: `jogadores()`, `casas()`, `jogadorDaVez()`, `faseAtual()`.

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
| `fimDePartida(vencedores)` | reservado (ainda não é disparado) |

## Visões

- `JogadorVisao(nome, personagem, saldo, posicao, falido, preso, cartasDeSaida)` (o construtor antigo de 5 campos continua existindo)
- `CasaVisao(indice, nome, tipo, preco, dono, grupo)`: `preco` é 0 se a casa não se compra; `dono` é o nome do dono ou `null`; `grupo` é a cor do terreno (`""` nas demais). `grupo` foi acrescentado ao mínimo pedido para a UI poder colorir o tabuleiro.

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

## Mudanças desta versão

1. **Quebra**: `ModoDeFim.semLimite()` e `ModoDeFim.comLimite(n)` foram removidos (eram `static`). Use `new ModoSemLimite()` e `new ModoComLimite(n)`.
2. Novos comandos: `pagarFianca()` e `usarCartaDeSaida()`.
3. `JogadorVisao` ganhou `preso` e `cartasDeSaida` no fim da lista; o construtor de 5 campos foi mantido.
4. Novos eventos (todos `default`): `jogadorPreso`, `jogadorLiberto`, `cartaSacada`, `jogadaExtra`.
5. `jogadorMovido` também é emitido quando alguém vai para a Prisão ou é movido por carta.
6. Habilite "Pagar fiança" quando `faseAtual() == AGUARDANDO_DADOS` e `jogadorDaVez().preso()`; habilite "Usar carta" se além disso `cartasDeSaida() > 0`.
7. Depois de uma dupla, o botão "Encerrar turno" continua sendo o que devolve os dados ao mesmo jogador: ouça `jogadaExtra` para avisar o usuário.
8. `ControladorDaPartida` ganhou um construtor `(Dados, Embaralhador)` para testes; o uso normal não muda.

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
