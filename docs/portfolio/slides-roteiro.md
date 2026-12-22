# Roteiro de slides — Rift Tracker

Formato sugerido: **7 slides, ~5 minutos**, usando os prints reais de
[`docs/screenshots/`](../screenshots) como evidência visual. Sem vídeo/GIF.

| # | Slide | Print | Tempo |
|---|-------|-------|-------|
| 1 | Rift Tracker — título e proposta | `01-busca.png` (fundo ou lateral) | 20s |
| 2 | O fluxo do app | `01-busca.png` → `02-perfil.png` → `04-detalhe-partida.png` | 40s |
| 3 | Arquitetura em camadas | diagrama de texto (sem print) | 50s |
| 4 | Busca e buscas recentes | `01-busca.png` | 45s |
| 5 | Perfil e dados do Data Dragon | `02-perfil.png` | 50s |
| 6 | Pull-to-refresh e o bug do spinner | `03-perfil-refresh.png` | 60s |
| 7 | Detalhe da partida, qualidade e próximos passos | `04-detalhe-partida.png` | 55s |

---

## Slide 1 — Título

**Título:** Rift Tracker — um app Android nativo para acompanhar suas partidas
**Subtítulo:** Kotlin + XML/Android Views, sem Compose e sem Hilt (de propósito)

**Fala:** "Este é o Rift Tracker, um projeto de estudo de Android nativo para
consultar jogadores de League of Legends. A ideia foi praticar o framework na
base: XML, Views, ciclo de vida e injeção de dependência manual."

**Observação:** abrir com o print da busca ou do perfil ocupando a lateral do
slide. Incluir um rodapé discreto: "Projeto de estudo, sem vínculo com a Riot
Games."

---

## Slide 2 — O fluxo do app

**Título:** Da busca ao detalhe da partida
**Prints:** `01-busca.png`, `02-perfil.png`, `04-detalhe-partida.png` (três
telas lado a lado, na ordem do fluxo)

**Fala:** "O app tem três passos: o usuário digita o Riot ID e escolhe a
região, abre o perfil com elo e histórico, e toca em uma partida para ver o
placar completo. Cada tela é um Fragment dentro de uma única Activity, com
Navigation Component e Safe Args."

---

## Slide 3 — Arquitetura em camadas

**Título:** UI → domain ← data + core
**Sem print** — usar o diagrama:

```text
UI (Fragments, ViewModels, Adapters)
   │ observa StateFlow, chama repository
   ▼
domain (interfaces + models)
   ▲ implementado por
data (repositories, mappers, Retrofit, Room)
   │ usa
   ▼
core (network, result, util)
```

**Fala:** "A UI só conhece as interfaces do `domain`. Quem busca os dados de
verdade fica em `data`, com Retrofit para a Riot/Data Dragon, mappers para
converter DTO em model de domínio e Room para as buscas recentes. Em `core`
ficam as peças técnicas: cliente HTTP, `ApiResult`, URLs da Riot e Data Dragon."

**Se sobrar tempo:** comentar que a injeção de dependência é manual, com um
`AppContainer` e um `ViewModelFactory`, para entender o problema que Hilt
resolveria depois.

---

## Slide 4 — Busca e buscas recentes

**Título:** Busca por Riot ID com seletor de região
**Print:** `01-busca.png`

**Bullets:**

- Campo de Riot ID com validação de preenchimento
- Seletor de região (BR, NA, EUW, EUNE, KR, LAN, LAS, JP, OCE)
- Card de confirmação e botão "Ir para perfil"
- Buscas recentes persistidas em Room (ícone, Riot ID e elo); ao tocar, a
  região salva é restaurada
- Cancelamento da busca anterior quando uma nova é disparada

**Fala:** "A tela de busca salva o histórico no Room local. Se o usuário digita
outro Riot ID antes da busca anterior terminar, a coroutine antiga é cancelada
para uma resposta atrasada não sobrescrever a atual."

---

## Slide 5 — Perfil e dados do Data Dragon

**Título:** Perfil: elo, win rate e últimas partidas
**Print:** `02-perfil.png`

**Bullets:**

- Ícone, nível e elo Solo/Duo com PDL
- Vitórias, derrotas, total de partidas e taxa de vitória
- Últimas partidas com campeão, KDA, itens e tempo
- Requisições de ícone, elo e histórico em paralelo
- Versão do Data Dragon em cache com fallback

**Fala:** "No perfil, os dados de ícone, elo e histórico são buscados em
paralelo. A versão do Data Dragon fica em cache para não repetir a mesma
consulta a cada partida, e o app limita as requisições simultâneas de
partidas."

---

## Slide 6 — Destaque técnico: pull-to-refresh

**Título:** Pull-to-refresh — e um spinner que não queria parar
**Print:** `03-perfil-refresh.png`

**Bullets:**

- `SwipeRefreshLayout` envolvendo o conteúdo do perfil
- O spinner ficava infinito quando o refresh era disparado de novo
- Causa: `StateFlow` não emite quando o valor é igual ao anterior
- Correção: `isRefreshing` em um `StateFlow` separado + `try/finally`
- `refresh()` devolve `Boolean` para o Fragment saber se a atualização começou

**Fala:** "Esse foi o bug mais interessante do projeto. O spinner dependia de
uma mudança de estado que às vezes não acontecia, então ele nunca era
desligado. Separei o estado de carregamento em um flow próprio e garanti no
`finally` que ele sempre volta para `false`. O refresh também mantém o
conteúdo antigo visível enquanto atualiza."

---

## Slide 7 — Detalhe da partida, qualidade e próximos passos

**Título:** Detalhe da partida e o que vem depois
**Print:** `04-detalhe-partida.png`

**Bullets:**

- Placar de aliados e inimigos com campeão, KDA e itens
- Dois tipos de item na `RecyclerView` (aliado/inimigo) com `ListAdapter` +
  `DiffUtil`
- CI: ktlint → detekt → `assembleDebug` → `testDebugUnitTest`
- Design system separado (criado por Veronezzi), consumido via Gradle
- Próximos passos: cache offline, favoritos e testes de UI

**Fala:** "O detalhe da partida mostra os dez participantes, separando aliados
e inimigos. O projeto tem CI com formatação, análise estática, build e testes
unitários, além de um design system separado publicado como biblioteca por Veronezzi. Para o
futuro, quero persistir partidas para consulta offline e testar mais a camada
de UI."

**Encerramento:** "Código e README com prints e detalhes da arquitetura estão
no GitHub: github.com/PedroAmaralMartins/Rift-Tracker. Obrigado!"

---

## Perguntas prováveis (Q&A)

- **Por que não usar Compose nem Hilt?** Para aprender a base do framework
  Android (Views, XML, ciclo de vida, injeção manual) antes de adotar
  ferramentas que abstraem esses problemas.
- **Como a chave da Riot é protegida?** Fica em `local.properties`, fora do
  git, e chega ao código via `BuildConfig.RIOT_API_KEY`; nunca é commitada.
- **E quando a chave expira?** A Development Key da Riot expira a cada 24h;
  nesse caso o app exibe o estado de erro e o usuário gera uma nova.
- **O que o CI verifica?** ktlint (formatação), detekt (qualidade estática),
  `assembleDebug` e `testDebugUnitTest`.
- **O projeto é oficial da Riot?** Não; é um projeto de estudo, sem vínculo com
  a Riot Games.
