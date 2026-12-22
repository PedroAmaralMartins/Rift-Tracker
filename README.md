# Rift Tracker

Aplicativo Android nativo (Kotlin + XML/Views) para consulta de jogadores de League of Legends.

## Funcionalidades

- Busca por Riot ID (`Nome#TAG`)
- Seleção de região (BR, NA, EUW, EUNE, KR, LAN, LAS, JP, OCE)
- Perfil do invocador com ícone, nível e ranque
- Histórico de partidas recentes
- Tela de detalhes da partida
- Buscas recentes salvas localmente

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
2. A chave expira a cada 24 horas (erro 403 geralmente indica chave expirada).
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

