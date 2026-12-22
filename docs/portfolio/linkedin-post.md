# Post para o LinkedIn — Rift Tracker

Material de portfólio com prints reais do app rodando no emulador (sem vídeo/GIF).
As imagens ficam em [`docs/screenshots/`](../screenshots) e devem ser publicadas
nesta ordem:

1. `01-busca.png` — busca por Riot ID, região e card do invocador
2. `02-perfil.png` — perfil com elo, win rate e últimas partidas
3. `03-perfil-refresh.png` — pull-to-refresh no perfil
4. `04-detalhe-partida.png` — detalhe da partida com placar

Textos alternativos (alt text) para acessibilidade:

- **01-busca:** Tela de busca do Rift Tracker com o Riot ID Mieruko#bmth preenchido, a região BR selecionada, o botão "Ir para perfil" e um card com ícone e elo Diamante IV.
- **02-perfil:** Perfil de Mieruko no Rift Tracker: nível 724, Diamante IV, 92 PDL, 114 vitórias e 115 derrotas, 49% de taxa de vitória e a lista de últimas partidas com campeão, KDA, itens e horário.
- **03-perfil-refresh:** Perfil durante o gesto de puxar para atualizar, com o indicador de carregamento visível e o conteúdo ainda na tela.
- **04-detalhe-partida:** Detalhe da partida no Rift Tracker com o placar de jogadores aliados e inimigos, mostrando campeão, KDA e itens.

---

## Versão PT-BR

Mais um projeto de estudo para o portfólio: **Rift Tracker**, um app Android
nativo de estatísticas para League of Legends.

Escolhi fazer tudo com **Kotlin + XML/Android Views**, sem Compose e sem Hilt,
de propósito: queria sentir na mão o ciclo de vida, o ViewBinding, a injeção de
dependência manual com um `AppContainer` e a arquitetura em camadas (UI →
domain ← data + core). O fluxo vai da busca por Riot ID ao perfil e ao detalhe
da partida.

O que pratiquei pelo caminho:

- **ViewModel + StateFlow**, Coroutines, Retrofit/OkHttp e Kotlinx Serialization
- **Room** para salvar buscas recentes
- cache da versão do Data Dragon com fallback
- **Material 3** e um design system separado, criado por Veronezzi e consumido via Gradle
- **Pull-to-refresh** no perfil — e um bug de spinner infinito que só apareceu
  porque o `StateFlow` não emite quando o valor não muda; a correção foi separar
  o estado de carregamento em um flow próprio e encerrar no `finally`
- **CI** com ktlint, detekt, build e testes unitários

Os prints são do app rodando no emulador: busca, perfil, o pull-to-refresh e o
detalhe da partida.

Projeto de estudo, sem vínculo com a Riot Games.
Código: https://github.com/PedroAmaralMartins/Rift-Tracker

#Android #Kotlin #AndroidDev #MobileDevelopment #Portfolio #XMLViews

---

## English version

Another study project for my portfolio: **Rift Tracker**, a native Android app
for League of Legends stats.

I built it with **Kotlin + XML/Android Views**, no Compose and no Hilt, on
purpose: I wanted to get hands-on with the Android lifecycle, ViewBinding,
manual dependency injection through an `AppContainer`, and a layered
architecture (UI → domain ← data + core). The flow goes from a Riot ID search
to the summoner profile and match details.

What I practiced along the way:

- **ViewModel + StateFlow**, Coroutines, Retrofit/OkHttp and Kotlinx Serialization
- **Room** for recent searches
- Data Dragon version caching with a fallback
- **Material 3** and a separate design-system library by Veronezzi, consumed via Gradle
- **Swipe-to-refresh** on the profile — and a stuck-spinner bug that only
  showed up because `StateFlow` doesn't emit when the value stays the same. The
  fix was a dedicated refreshing flow plus `try/finally`
- **CI** with ktlint, detekt, build and unit tests

Screenshots are from the app running on the emulator: search, profile,
pull-to-refresh, and match details.

Study project, not affiliated with Riot Games.
Code: https://github.com/PedroAmaralMartins/Rift-Tracker

#Android #Kotlin #AndroidDev #MobileDevelopment #Portfolio #XMLViews

---

## Dicas de publicação

- Publique as 4 imagens como carrossel (a primeira é a capa; a ordem acima
  conta a história busca → perfil → atualização → detalhe).
- Inclua os textos alternativos nas imagens ao anexá-las no LinkedIn.
- Se quiser, deixe o link do repositório no primeiro comentário em vez do corpo
  do post — o LinkedIn costuma distribuir melhor posts sem link externo.
- Nos prints não aparece nenhuma chave da Riot nem configuração local da IDE.
