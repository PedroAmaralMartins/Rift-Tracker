# Rift Tracker

Aplicativo Android nativo (Kotlin + XML/Views) para consulta de jogadores de League of Legends.

## Screenshots

| Busca | Perfil |
| --- | --- |
| <img src="docs/screenshots/01-busca.png" width="300" alt="Tela de busca com Riot ID preenchido, seletor de região e card do invocador"> | <img src="docs/screenshots/02-perfil.png" width="300" alt="Perfil com elo, taxa de vitória e últimas partidas"> |
| Busca por Riot ID, seletor de região e card do invocador | Perfil com elo, win rate e últimas partidas |
| **Pull-to-refresh no perfil** | **Detalhe da partida** |
| <img src="docs/screenshots/03-perfil-refresh.png" width="300" alt="Perfil durante o pull-to-refresh, com o indicador de carregamento visível"> | <img src="docs/screenshots/04-detalhe-partida.png" width="300" alt="Detalhe da partida com placar de aliados e inimigos"> |
| Atualização por gesto de puxar para baixo, sem esconder o conteúdo | Placar de aliados e inimigos com campeão, KDA e itens |

## Funcionalidades

- Busca por Riot ID (`Nome#TAG`)
- Seleção de região (BR, NA, EUW, EUNE, KR, LAN, LAS, JP, OCE)
- Perfil do invocador com ícone, nível, ranque, vitórias/derrotas e win rate
- Histórico de partidas recentes com campeão, KDA e itens
- Pull-to-refresh no perfil, mantendo o conteúdo visível durante a atualização
- Detalhe da partida com placar de aliados e inimigos
- Buscas recentes salvas localmente (Room)
- Estados de loading, erro e vazio nas telas

## Stack

- Kotlin
- XML + Android Views (ViewBinding)
- Material Components (Material 3)
- Navigation Component + Safe Args
- Retrofit + OkHttp + Kotlinx Serialization
- Coroutines + Flow + ViewModel
- Room (buscas recentes)
- Coil (imagens)
- JUnit + Turbine + MockK

## Design system

Este projeto usa uma biblioteca Android de design system criada por **Veronezzi**:

```kotlin
implementation("com.github.veronezzi:rift-tracker-design-system:v1.1.0")
```

- Repositório da biblioteca: https://github.com/veronezzi/rift-tracker-design-system
- A dependência é resolvida via JitPack (configurado em `settings.gradle.kts`)

## Configuração

### 1. Riot API Key

1. Acesse https://developer.riotgames.com/ e gere uma **Development API Key**.
2. A chave expira a cada 24 horas (erros 401/403 geralmente indicam chave expirada).
3. Crie/edite o arquivo `local.properties` na raiz do projeto (não versionado):

```properties
sdk.dir=/caminho/para/seu/Android/Sdk
RIOT_API_KEY=sua-chave-aqui
```

A chave é exposta ao código via `BuildConfig.RIOT_API_KEY`.

### 2. Executar

```bash
./gradlew assembleDebug
```

Ou abra o projeto no Android Studio e execute o app.

## Testes e qualidade

```bash
./gradlew ktlintCheck
./gradlew detekt
./gradlew testDebugUnitTest
./gradlew assembleDebug
```

## Observações

- O Data Dragon (`ddragon.leagueoflegends.com`) é público e não requer chave.
- `local.properties` e chaves de API não devem ser commitados.
- Projeto de estudo, não oficial e sem vínculo com a Riot Games. League of Legends e Riot Games são marcas registradas da Riot Games, Inc.
- Os prints em `docs/screenshots/` são do app rodando no emulador; posts para LinkedIn (PT/EN) e roteiro de slides ficam em [`docs/portfolio/`](docs/portfolio/).

