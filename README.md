# WatchJobs: frontend (Kotlin Multiplatform)

## Sumário

- [1. Nome do projeto](#1-nome-do-projeto)
- [2. Integrante](#2-integrante)
- [3. Tema](#3-tema)
- [4. Problema resolvido](#4-problema-resolvido)
- [5. Entidades implementadas](#5-entidades-implementadas)
- [6. Instruções para execução](#6-instruções-para-execução)
- [7. Variáveis de ambiente](#7-variáveis-de-ambiente)
- [8. Usuário e senha para teste](#8-usuário-e-senha-para-teste)
- [9. Divisão de responsabilidades](#9-divisão-de-responsabilidades)
- [10. Autoria e uso de IA](#10-autoria-e-uso-de-ia)
- [11. Arquitetura, tecnologias e pastas](#11-arquitetura-tecnologias-e-pastas)
- [12. Testes](#12-testes)
- [13. Entrega (zip e vídeo)](#13-entrega-zip-e-vídeo)
- [14. Funcionalidades extras](#14-funcionalidades-extras)

## 1. Nome do projeto

**WatchJobs** (frontend). Trabalho individual.

- Backend (Spring Boot): https://github.com/victor-trindade-santos/watchjobs-backend
- Frontend (este repositório): https://github.com/victor-trindade-santos/watchjobs-frontend

## 2. Integrante

**Victor Trindade dos Santos**

## 3. Tema

Acompanhamento da busca de emprego: vagas de interesse e candidaturas.

## 4. Problema resolvido

Quem procura emprego perde o controle de quais vagas lhe interessaram, onde já se candidatou, em que etapa está cada processo e quando é a próxima entrevista. O WatchJobs centraliza isso: registra as vagas de interesse e as candidaturas, com etapa, status, datas e entrevistas, e tem busca nas duas listas.

O mesmo código roda no **Android**, no **Desktop** e na **Web** (Wasm).

## 5. Entidades implementadas

| Entidade | Arquivo | Resumo |
|---|---|---|
| **SavedJob** (vaga salva) | [`model/SavedJob.kt`](shared/src/commonMain/kotlin/com/watchjobs/model/SavedJob.kt) | Cargo, empresa, URL, local, modo de trabalho, nível, contrato, faixa salarial, status, notas, datas (`LocalDateTime`) e skills (`List`) |
| **Application** (candidatura) | [`model/Application.kt`](shared/src/commonMain/kotlin/com/watchjobs/model/Application.kt) | Vaga, etapa, status, datas de início e término (`LocalDate`), entrevista (`LocalDateTime`), notas e feedback |

Cada entidade tem CRUD completo no app, ligado ao backend por `POST`, `GET` (lista), `GET` (por id), `PUT` e `DELETE`:

| | Repositório remoto (Ktor) | ViewModel | Telas |
|---|---|---|---|
| SavedJob | [`SavedJobRepositorioRemoto`](shared/src/commonMain/kotlin/com/watchjobs/data/repository/SavedJobRepositorioRemoto.kt) | [`SavedJobViewModel`](shared/src/commonMain/kotlin/com/watchjobs/viewmodel/SavedJobViewModel.kt) | `ui/savedjob/` (lista com cards, formulário com **Gravar** e **Limpar Campos**) |
| Application | [`ApplicationRepositorioRemoto`](shared/src/commonMain/kotlin/com/watchjobs/data/repository/ApplicationRepositorioRemoto.kt) | [`ApplicationViewModel`](shared/src/commonMain/kotlin/com/watchjobs/viewmodel/ApplicationViewModel.kt) | `ui/application/` (lista com cards, formulário com **Gravar** e **Limpar Campos**) |

Na lista, cada card mostra pelo menos três campos e tem os ícones **Editar** e **Excluir**. Cada ViewModel tem uma função por ação: `carregar`, `gravar` (`POST` sem id, `PUT` com id, e depois recarrega a lista), `editar`, `apagar` (`DELETE` e depois recarrega) e `limparCampos`.

**Vaga salva × candidatura.** A vaga salva é a oportunidade ("que vaga é essa?"); a candidatura é o processo seletivo daquela vaga ("como está indo?"). Cada vaga tem no máximo uma candidatura. Criar ou editar a candidatura atualiza o status da vaga; excluir a candidatura devolve a vaga ao status "Salva"; excluir a vaga exclui a candidatura junto (o app avisa antes de confirmar).

## 6. Instruções para execução

### 6.1 Pré-requisitos

1. **Java 21.** Confira com `java -version`.
2. **Android SDK**, só para rodar no Android. Informe o caminho pela variável `ANDROID_HOME` ou pelo `sdk.dir` no `local.properties`.
3. **Backend no ar** (seção 6.2), exceto no modo demonstração (seção 6.3).
4. Clonar o repositório:

```powershell
git clone https://github.com/victor-trindade-santos/watchjobs-frontend.git
cd watchjobs-frontend
```

### 6.2 Integrado ao backend (dados reais)

**1º passo: suba o backend.** No repositório [watchjobs-backend](https://github.com/victor-trindade-santos/watchjobs-backend), com o Docker aberto (veja o README do backend para os detalhes):

```powershell
cd watchjobs-backend
.\gradlew.bat bootRun
```

O backend escuta em `http://localhost:8081`. Sem ele no ar, o app mostra "Não foi possível conectar ao servidor".

**2º passo: rode o app** na plataforma desejada:

```powershell
cd watchjobs-frontend

# Desktop
.\gradlew.bat :desktopApp:run

# Web (abre em http://localhost:8080, a origem liberada no CORS do backend)
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun

# Android: gera o APK e instala no emulador já ligado
.\gradlew.bat :androidApp:assembleDebug
adb install -r androidApp\build\outputs\apk\debug\androidApp-debug.apk
```

Endereços padrão da API (podem ser trocados, veja a seção 7):

| Plataforma | URL padrão |
|---|---|
| Desktop e Web | `http://localhost:8081` |
| Android (emulador) | `http://10.0.2.2:8081` (o `localhost` do PC visto de dentro do emulador) |

Num celular de verdade, gere o APK apontando para o IP do PC na mesma rede, por exemplo `$env:WATCHJOBS_API_URL = "http://192.168.0.10:8081"` antes do `assembleDebug`.

### 6.3 Sem o backend (modo demonstração)

O app usa um **backend simulado em memória** (`FakeBackendTransport`, um motor Ktor `MockEngine`), com as mesmas rotas, validações, regras de status e mensagens de erro da API. Uma faixa vermelha no topo indica o modo. Os dados somem ao fechar o app.

```powershell
# Desktop
.\gradlew.bat :desktopApp:run -Pdemo

# Web: rode o comando abaixo e abra http://localhost:8080/?demo no navegador
.\gradlew.bat :webApp:wasmJsBrowserDevelopmentRun
```

Conta pronta no modo demonstração: `demo@watchjobs.com`, senha `demo1234` (já tem vagas e candidaturas de exemplo). O modo demonstração existe no Desktop e na Web; o Android sempre usa o backend.

### 6.4 Rotas de autenticação

Todas as rotas da API ficam em um único lugar: [`ApiRoutes.kt`](shared/src/commonMain/kotlin/com/watchjobs/data/remote/ApiRoutes.kt). O app usa hoje:

| Ação | Constante | Rota |
|---|---|---|
| Entrar | `ApiRoutes.LOGIN` | `POST /login` |
| Cadastrar | `ApiRoutes.REGISTER` | `POST /register` |

O backend receberá essas rotas como aliases. Se for preciso voltar para `/signin` e `/signup`, basta trocar o valor dessas duas constantes em `ApiRoutes.kt` (o `ApiClient` e o modo demonstração usam as mesmas constantes).

## 7. Variáveis de ambiente

Todas são lidas **no build** (não ficam no código). Cada uma pode ser passada como propriedade do Gradle (`-P`) ou como variável de ambiente. Sem valor, vale o padrão.

| Variável de ambiente | Propriedade Gradle | Uso | Padrão |
|---|---|---|---|
| `WATCHJOBS_API_URL` | `-Pwatchjobs.apiUrl` | URL do backend, sem barra no final | Desktop/Web `http://localhost:8081`; Android `http://10.0.2.2:8081` |
| *(sem variável)* | `-Dwatchjobs.baseUrl` (JVM do Desktop) e `?api=` na URL da Web | Troca a URL em tempo de execução, só em Desktop/Web | não definido |
| `WATCHJOBS_GOOGLE_WEB_CLIENT_ID` | `-Pwatchjobs.google.webClientId` | Login com Google (Android e Web) | vazio: botão "não configurado" |
| `WATCHJOBS_GOOGLE_DESKTOP_CLIENT_ID` | `-Pwatchjobs.google.desktopClientId` | Login com Google (Desktop) | vazio |
| `WATCHJOBS_GOOGLE_DESKTOP_CLIENT_SECRET` | `-Pwatchjobs.google.desktopClientSecret` | Login com Google (Desktop) | vazio |
| `WATCHJOBS_FCM_APPID`, `_APIKEY`, `_PROJECTID`, `_SENDERID` | `-Pwatchjobs.fcm.appId` (e equivalentes) | Push no Android (Firebase) | vazio: push desligado |

Exemplo (PowerShell):

```powershell
$env:WATCHJOBS_API_URL = "http://localhost:8081"
.\gradlew.bat :desktopApp:run
# ou
.\gradlew.bat :desktopApp:run -Pwatchjobs.apiUrl=http://localhost:8081
```

Em produção na Web (GitHub Pages), o workflow `web.yml` usa a variável de repositório `API_URL`.

## 8. Usuário e senha para teste

| E-mail | Senha | Onde |
|---|---|---|
| `teste.frontend@example.com` | `Teste1234` | Backend real. Já vem pronta se o backend subir com `SEED_TEST_USERS=true`; senão, crie pela tela **Criar conta** (o backend exige nome, sobrenome e data de nascimento; use, por exemplo, Teste / Frontend / 01/01/1995) ou por `POST /register` |
| `demo@watchjobs.com` | `demo1234` | Modo demonstração (seção 6.3), já existe |

Sem `SEED_TEST_USERS=true`, a conta `teste.frontend@example.com` precisa ser cadastrada uma vez em cada banco de dados do backend.

## 9. Divisão de responsabilidades

Trabalho individual: o integrante **Victor Trindade dos Santos** é o responsável pelo projeto inteiro, ou seja, pelas entidades **SavedJob** e **Application**, pelo CRUD delas (repositórios remotos, ViewModels, telas e navegação), pela autenticação e por este README.

O que cada parte foi produzida e por quem está descrito com transparência na seção 10.

## 10. Autoria e uso de IA

**Declaração.** O código deste repositório relativo à adequação do trabalho (cliente HTTP com Ktor, navegação com Navigation3 em dois níveis, as classes `SavedJobRepositorioRemoto` e `ApplicationRepositorioRemoto`, os ViewModels de cada CRUD, as listas com cards e ícones, a configuração `WATCHJOBS_API_URL`, os testes novos e este README) foi **gerado pelo GitHub Copilot (IA generativa)** e **revisado pelo aluno Victor Trindade dos Santos**. O aluno não escreveu esse código manualmente.

O restante do projeto (por exemplo as telas e funcionalidades extras descritas na seção 14) já existia no repositório antes dessa adequação. Este README não faz afirmações sobre quem o escreveu além do que está dito acima.

O enunciado da atividade restringe o uso de IA generativa para produzir funcionalidades, telas, ViewModels e outras partes substanciais do código. Esta seção existe para que a avaliação seja feita com todas as informações.

## 11. Arquitetura, tecnologias e pastas

**Tecnologias:** Kotlin Multiplatform 2.4, Compose Multiplatform 1.11 (Material 3), **Ktor Client 3.6.2** (`ktor-client-core`, `content-negotiation`, `serialization-kotlinx-json`; motor **Android** no Android, motor **OkHttp** no Desktop, motor **Js** na Web; `ktor-client-mock` nos testes), **Navigation3** (`navigation3-ui` 1.1.2 e `lifecycle-viewmodel-navigation3` 2.10.0), ViewModel multiplataforma, kotlinx.serialization, kotlinx-datetime e kotlinx.coroutines. Gradle Kotlin DSL com Android Gradle Plugin 9.

**Navegação em dois níveis (Navigation3, back stack com `mutableStateListOf`):**

- **Nível 1** ([`App.kt`](shared/src/commonMain/kotlin/com/watchjobs/App.kt)): navega entre as telas e CRUDs (Login, Registro, Principal e as abas Vagas salvas e Candidaturas).
- **Nível 2** ([`SavedJobCrud.kt`](shared/src/commonMain/kotlin/com/watchjobs/ui/savedjob/SavedJobCrud.kt) e [`ApplicationCrud.kt`](shared/src/commonMain/kotlin/com/watchjobs/ui/application/ApplicationCrud.kt)): dentro de cada CRUD, formulário ↔ listagem. Ao voltar do formulário com **Gravar**, a lista é recarregada com `carregar()`.

**Camadas** (em `shared/src/commonMain/kotlin/com/watchjobs/`):

| Camada | Pasta | O que tem |
|---|---|---|
| Apresentação | `ui/` | Telas, formulários, componentes e tema |
| Estado | `viewmodel/` | ViewModels com um `mutableStateOf` por campo |
| Dados | `data/repository/`, `data/remote/`, `data/dto/`, `data/local/` | Repositórios remotos, `ApiClient` (Ktor), `ApiRoutes`, DTOs e `TokenStorage` |
| Domínio | `model/` | `SavedJob`, `Application`, `ApplicationStage`, `User` e enums com rótulos em português |
| Navegação e injeção | `App.kt`, `navigation/`, `AppContainer.kt` | Back stack do Navigation3 e a criação manual das dependências |

**Cliente HTTP.** O [`ApiClient`](shared/src/commonMain/kotlin/com/watchjobs/data/remote/ApiClient.kt) usa um único `HttpClient` do Ktor em `commonMain` ([`HttpClientFactory.kt`](shared/src/commonMain/kotlin/com/watchjobs/data/remote/HttpClientFactory.kt)). Só o motor muda por plataforma (`expect`/`actual`). O token Bearer é lido da sessão a cada requisição; o erro da API `{ code, message, details }` vira `ApiException`; um `401` tenta renovar a sessão uma vez e, se falhar, limpa a sessão e volta ao login.

| Plataforma | Pastas | Motor Ktor e armazenamento |
|---|---|---|
| Android | `shared/src/androidMain/`, `androidApp/` | motor Ktor Android, `SharedPreferences` |
| Desktop | `shared/src/jvmMain/`, `desktopApp/` | OkHttp, `java.util.prefs` |
| Web | `shared/src/wasmJsMain/`, `webApp/` | Js (`fetch`), `localStorage` |

## 12. Testes

```powershell
.\gradlew.bat :shared:jvmTest :desktopApp:compileKotlin :webApp:compileKotlinWasmJs
```

- `KtorApiTest`: `ApiClient` e os repositórios remotos contra `MockEngine` (verbo, caminho, corpo, Bearer, erro `{code,message,details}`, `401` com renovação e com sessão expirada, falha de rede).
- `CrudViewModelsTest`: os dois ViewModels com repositórios falsos (`gravar` com `POST`/`PUT` e recarga da lista, `apagar`, `editar`, `limparCampos` e validação).
- Testes de interface (`AppIntegrationTest` e outros): abrem o app e fazem o fluxo completo no modo demonstração (cadastro, login, CRUD das duas entidades, busca, regras de status, exclusões e logout). Contra o backend real, esse fluxo só roda se ele estiver no ar em `localhost:8081`.

## 13. Entrega (zip e vídeo)

Gere o zip do projeto (somente arquivos versionados, sem `build/`) na raiz do repositório:

```powershell
git archive --format=zip -o frontend-kmp.zip HEAD
```

O `frontend-kmp.zip` deve conter o projeto e o **vídeo de demonstração (até 5 minutos)** mostrando o sistema completo em execução (frontend e backend juntos). Vídeo no Google Drive: [Assistir ao vídeo](https://drive.google.com/file/d/1bcPo9XYzdW8U5Ikc2liuJOEyl1TIe8o0/view)

## 14. Funcionalidades extras

Além do escopo da atividade, o app mantém:

- **Buscar vagas** (corpus do backend), com filtros e tela de **Detalhes da vaga**.
- **Login com Google**, com fluxo próprio em cada plataforma (Android: Credential Manager; Web: Google Identity Services; Desktop: navegador + PKCE). Em modo demonstração entra com a conta simulada `google.demo@watchjobs.com`.
- **Notificações e push** (Firebase, no Android), **perfil** e assistente de perfil, **análises**, **documentos** gerados, **tour** inicial, tema e idioma.

Essas funcionalidades usam o mesmo cliente Ktor e a mesma sessão. Algumas dependem de rotas do backend que não fazem parte da atividade.
