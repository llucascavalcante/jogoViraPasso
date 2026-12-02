# Virapasso

Aplicativo Android (Kotlin + Jetpack Compose) de **labirintos de lógica**, pensado para uso em sala de aula.
Uma carta com caminhos, portas, giros e duas faces: o jogador aprende as regras **jogando**, sem tutorial de texto.

> Inspirado no jogo de cartas **One Card Maze** — [onecardmaze.com](https://onecardmaze.com).
> Nome, arte, código e labirintos são próprios; nenhum traçado do original foi copiado.

## Para que serve
Cada mecânica exige um raciocínio: percurso (alcançabilidade), porta (condição), giro (mudança de estado),
virar a face (espaço maior que a tela), combinações (a ordem importa) e saída em sequência (planejamento).
12 labirintos em 3 níveis; cada mecânica nova estreia sozinha num labirinto curto.

| Nível | Labirintos | O que estreia |
|---|---|---|
| 1 Trilha | n1-01 … n1-04 | percurso → porta → giro → virar a face (uma por labirinto) |
| 2 Combinação | n2-01 … n2-04 | porta+giro, giro+virar, dois giros, os três juntos |
| 3 Mestre | n3-01 … n3-04 | saída em sequência; depois combinações e planejamento |

Liberação: o nível seguinte abre ao concluir **3** labirintos do anterior (visível no menu). Sem login, sem rede.

## Como jogar
- Use as setas (direções **na tela**) para andar pelo caminho cinza.
- **Porta** (círculo com seta): só passa quando a seta aponta **para cima** na tela. Vermelha cheia = fechada; branca com borda verde = aberta.
- **↻ Giro**: ao chegar, a carta gira 90° no sentido horário (você continua no mesmo lugar). **⇄ Virar**: passa para a outra face. **★ Saída**.
- **Desfazer** volta o último movimento. O **rastro** mostra por onde passou e qual lado da carta (N/O/S/L) estava para cima.
- Ao bater numa porta fechada o app diz a condição: "esta porta abre quando a seta aponta para cima".

## Como compilar
Requisitos: Android Studio Koala (2024.1) ou mais novo, JDK 17 (embutido no Android Studio).
1. `git clone` e **Open** a pasta no Android Studio (aguarde o Gradle sync).
2. Rode no emulador/aparelho (▶), ou: `./gradlew assembleDebug` → `app/build/outputs/apk/debug/app-debug.apk`.
3. Testes de unidade (sem emulador): `./gradlew test`.

## Arquitetura
- `domain/` — **regra do jogo pura** (`mover(estado, direcao): EstadoJogo`, `desfazer`, `nivelLiberado`). Não conhece Compose nem Android.
- `data/` — leitura/validação dos JSON (`LabirintoParser`), catálogo de assets, progresso em **DataStore**.
- `ui/` — `JogoViewModel` expõe um `StateFlow<EstadoJogo>` imutável; as telas o consomem com `collectAsStateWithLifecycle()`.
- O giro é **estado** (`voltas`), não animação: a porta abre conforme `orientacao`; a tela só rotaciona o desenho como consequência.
- Testes: `RegrasTest` (movimento válido, bloqueio por orientação, giro que destrava porta, desfazer, virar, sequência) e `LabirintosDosAssetsTest` (valida e **resolve por busca em largura** todos os labirintos dos assets).

## Formato dos labirintos (como acrescentar um)
Cada arquivo `app/src/main/assets/niveis/NN-nome.json` é um **nível** (ordem alfabética do nome do arquivo = ordem dos níveis).
Acrescentar labirinto = editar JSON; acrescentar nível = criar um arquivo novo. Nenhuma mudança na interface.
Um labirinto é um **grafo** numa grade 5×5: nós são posições, passagens são arestas retas.

```jsonc
{
  "nome": "Trilha",              // nome do nível
  "exigeDoAnterior": 0,          // quantos labirintos do nível anterior precisam estar concluídos (0 no primeiro)
  "labirintos": [
    {
      "id": "n1-03",             // único no app; usado para salvar o progresso
      "nome": "Gira, gira",
      "ensina": "giro",          // texto curto mostrado no menu
      "inicio": "a",             // id do nó inicial
      "nos": [
        { "id": "a", "face": 0, "x": 0, "y": 2 },                       // nó comum. x,y de 0 a 4 (y cresce para baixo); face 0=A, 1=B
        { "id": "g", "face": 0, "x": 2, "y": 2, "tipo": "giro" },       // ao chegar, gira a carta 1/4 horário ("giro": 2 gira 2/4)
        { "id": "s", "face": 0, "x": 4, "y": 2, "tipo": "saida" }       // saída; opcional "sequencia": [1,2,3]
        // "tipo": "virar" exige "par": id de um nó de OUTRO face (ver n1-04.json); os dois devem apontar um para o outro
      ],
      "passagens": [
        { "de": "a", "para": "g" },                  // passagem livre (reta: mesma linha ou coluna; mesma face)
        { "de": "g", "para": "s", "porta": 3 }       // porta: direção da seta NA CARTA: 0=cima 1=direita 2=baixo 3=esquerda
      ]
    }
  ]
}
```
**Porta:** a seta aparece na tela em `(porta + orientação) mod 4`; a porta abre quando isso dá 0 (cima).
**Orientação** = nº de giros mod 4 (0 = original; 1 = lado O da carta para cima; 2 = S; 3 = L).
**Sequência exigida:** a lista de orientações pelas quais a carta passou começa em `[0]` e ganha um item a cada giro;
a saída só vale se essa lista **terminar** com `sequencia`. O app valida o arquivo ao abrir (erro diz o labirinto e o problema)
e `./gradlew test` confere que todo labirinto tem solução.

## Capturas de tela
_Adicionem em `docs/` e linkem aqui (menu, labirinto com porta fechada, rastro)._

## Autoria
Veja [EQUIPE.md](EQUIPE.md). Licenças: código MIT ([LICENSE](LICENSE)); labirintos CC BY 4.0 ([LICENSE-LABIRINTOS.md](LICENSE-LABIRINTOS.md)).

## Uso de IA
_Preencham com a verdade da equipe._ Modelo de texto: "Usamos o assistente Claude (Anthropic) para gerar a estrutura inicial do projeto,
o código das camadas domain/data/ui e os 12 labirintos. Conferimos: rodamos o app em [aparelho/emulador], jogamos todos os labirintos,
executamos `./gradlew test`, e cada integrante leu e consegue explicar e alterar a parte pela qual responde."

## Release
`./gradlew assembleDebug`, e anexem `app-debug.apk` a um Release no GitHub (Releases → Draft a new release).
