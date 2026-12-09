# Lineup Santos: Portos, Ferrovia e Rodovia

Aplicativo Android do trabalho N3 de Dispositivos Móveis (UniRV): **gêmeo digital do Porto de Santos**, focado no
**Lineup de navios** (quais navios atracam em quais berços, em quais dias, respeitando as marés) e na **malha
ferroviária interna (FIPS)**: a Pera Ferroviária de Outeirinhos, moegas e chaves AMV, eixos da Serra, locomotivas,
vagões, composições e janelas de chegada dos trens.

- **Autores:** Pedro Lucas Souza Barros e Gustavo Valadão Bittar
- **Professor:** Sergio de Souza Novak
- **Entrega:** Entrega parcial dos módulos de Portos (RF001 a RF009) e Ferrovia (RF010 a RF016)
- **Tecnologias:** Kotlin, Jetpack Compose, Material 3, OkHttp, Gson, Coroutines
- **Backend:** LineupBackend (Spring Boot + PostgreSQL), fornecido pelo professor

O app funciona de dois jeitos:

1. **Conectado (Online):** lê e grava tudo no LineupBackend pela API REST.
2. **Offline (Modo Local):** se o servidor não responder, usa uma cópia local com os mesmos 60 berços do backend,
   navios, cargas, as tábuas de maré em CSV e uma amostra da Ferrovia (ramais, eixos, locomotivas, vagões, alocações
   e chegadas, com o estado da Pera calculado no aparelho). As edições ficam só na memória do aparelho.

> Módulo Rodovia (RF017 a RF022): menu lateral > RODOVIA. No Gantt, segure um caminhão e arraste para mudar o horário (passos de 15 min).

> A versão anterior do trabalho, com os módulos de Ferrovia e Rodovia, está na branch
> [`versao-completa`](https://github.com/Pedrol12/trabalho-n3-disp-moveis/tree/versao-completa).

---

## Sumário

1. [Requisitos atendidos](#requisitos-atendidos)
2. [Detalhamento de cada requisito](#detalhamento-de-cada-requisito)
3. [Regras de negócio](#regras-de-negócio)
4. [Arquitetura](#arquitetura)
5. [Endpoints consumidos](#endpoints-consumidos)
6. [Como rodar](#como-rodar)
7. [Testes](#testes)

---

## Requisitos atendidos

| RF | Requisito | Onde está |
|---|---|---|
| RF001 | Navegação global via menu lateral (AppDrawer) e indicador de API | `ui/navigation/AppDrawer.kt`, `AppRoot.kt`, `Screen.kt` |
| RF002 | Configuração dinâmica do endereço REST e teste de conexão | `ui/screens/settings/SettingsScreen.kt`, `data/remote/BackendConfig.kt` |
| RF003 | Visão panorâmica, filtros, timeline em Canvas e paginação do Lineup | `ui/screens/port/LineupScreen.kt`, `ui/components/LinhaDoTempo.kt` |
| RF004 | Programação, arraste e edição de início/fim no Lineup | `ui/components/Dialogos.kt` (`ShipMooringDialog`), `ui/components/LinhaDoTempo.kt` |
| RF005 | Cadastro e gestão dos 60 berços portuários | `ui/screens/port/PortBerthsScreen.kt`, `data/local/SantosBerthCatalog.kt` |
| RF006 | Catálogo de piers de carga portuária | `ui/screens/port/PortCargosScreen.kt` |
| RF007 | Catálogo de navios mercantes e códigos IMO | `ui/screens/port/PortShipsScreen.kt` |
| RF008 | Tábuas de marés astronômicas de 30 em 30 minutos | `ui/screens/port/PortTidesScreen.kt`, `ui/screens/port/LeiturasDoDia.kt`, `data/local/TideCsvParser.kt` |
| RF009 | Programação geral de atracações | `ui/screens/port/PortArrivalsScreen.kt` |
| RF010 | Topologia da Pera Ferroviária FIPS e grade horária | `ui/screens/rail/RailPeraScreen.kt`, `ui/components/TopologiaDaPera.kt` |
| RF011 | Moegas subterrâneas e comutação de chaves AMV | `ui/screens/rail/RailBranchesScreen.kt` |
| RF012 | Eixos ferroviários da Serra e pátios de triagem | `ui/screens/rail/RailAxesScreen.kt` |
| RF013 | Cadastro e gestão de locomotivas | `ui/screens/rail/RailLocomotivesScreen.kt`, `ui/components/DialogosFerrovia.kt` |
| RF014 | Modal de cadastro e inspeção de vagões | `ui/screens/rail/WagonsManagementModal.kt` |
| RF015 | Alocação de vagões em composições | `ui/screens/rail/RailAllocationScreen.kt` |
| RF016 | Programação de chegada de locomotivas | `ui/screens/rail/RailArrivalsScreen.kt` |

Os caminhos são relativos a `app/src/main/java/br/edu/unirv/lineup/`. As regras da Ferrovia ficam em
`data/model/RailRules.kt`, os modelos em `data/model/RailModels.kt` e os dados offline em `data/local/SantosRailDefaultData.kt`.

---

## Detalhamento de cada requisito

### RF001: Navegação global (AppDrawer) e indicador de API

- O menu lateral (`AppDrawer`) abre pelo ícone de menu da barra superior ou deslizando da borda esquerda.
- Os itens ficam nos grupos **PORTOS** (Lineup, Berços, Cargas, Navios, Marés, Atracações) e **FERROVIA** (Pera & Ramais,
  Moegas & AMVs, Eixos & Pátios, Locomotivas, Vagões, Alocação, Chegadas). No rodapé ficam os atalhos fixos
  **Modal Vagões** (RF014) e **Configurações**. A tela atual fica destacada e, ao tocar num item, o menu fecha e a tela troca.
- **Indicador de API:** o topo do menu mostra uma pílula verde **"API Online"** ou vermelha **"Modo Local / Offline"**,
  com a URL do servidor em uso. A barra superior também tem uma bolinha com a mesma cor, visível em qualquer tela.
- As telas são declaradas numa `sealed class Screen`, então a navegação é tipada e não depende de strings soltas.

### RF002: Endereço REST dinâmico e teste de conexão

- Na tela **Configurações** o usuário digita a URL base do LineupBackend ou escolhe um atalho:

  | Atalho | URL | Quando usar |
  |---|---|---|
  | Emulador | `http://10.0.2.2:8080` | emulador do Android Studio (10.0.2.2 é o localhost do PC) |
  | Wi-Fi | `http://192.168.0.21:8080` | celular na mesma rede do PC (trocar pelo IP do PC) |
  | Local | `http://localhost:8080` | celular via USB com `adb reverse tcp:8080 tcp:8080` |

- **Salvar e Testar Conexão** grava a URL em `SharedPreferences`, então ela continua salva depois de fechar o app, e chama
  `GET /api/port/tides/active`. O resultado (sucesso ou erro) aparece na tela e o indicador do RF001 é atualizado.
- A URL é normalizada: espaços e barra final são removidos e `http://` é acrescentado se faltar.
- Se a conexão funcionar, o app recarrega todos os dados do servidor.

### RF003: Visão panorâmica, filtros, timeline em Canvas e paginação

- **Visão panorâmica (KPIs):** no topo do Lineup, cartões com o total de **berços no filtro**, **navios** programados
  e **toneladas** movimentadas, recalculados a cada mudança de filtro.
- **Seletor de maré:** escolhe a tábua de maré ativa (junho, setembro ou novembro de 2026). Os dias de **maré baixa**
  dessa tábua aparecem destacados na timeline.
- **Filtros:**
  - busca por texto (berço, navio, produto ou status);
  - chips por **categoria de carga** (Granéis Sólidos Vegetais, Contêineres, Celulose, Líquidos, Siderúrgicos,
    Minerais, Sucos Cítricos, Multipropósito, Veículos, Passageiros, Offshore), com a opção "Todas".
- **Timeline em Canvas:** cada berço tem uma linha do tempo de 30 dias desenhada com `Canvas` do Compose. Cada navio é uma
  barra colorida pelo status (Operando/Prioridade, Confirmado, Programado), e há uma legenda de cores.
- **Paginação:** os berços filtrados aparecem em páginas de 5, com os botões **Anterior** e **Próxima** e o indicador de
  página. Mudar um filtro volta para a página 1.

### RF004: Programação, arraste e edição de início/fim (ShipMooringDialog e Canvas)

- **Programar um navio:** o botão **Atracar Navio** (ou "Atracar neste berço" no cartão do berço) abre o `ShipMooringDialog`, onde se informam:
  - berço, navio (digitado ou escolhido do cadastro de navios do RF007, que preenche os produtos e a tonelagem padrão);
  - produto de descarga, produto de carga, tonelagem e status;
  - dia de chegada e de saída. A **duração sugerida** é calculada pela taxa diária da carga (RN004).
- **Editar ou excluir:** tocar numa barra do Canvas abre o mesmo diálogo, já preenchido.
- **Arrastar no Canvas:**
  - arrastar o **corpo** da barra move o navio inteiro (em dias inteiros);
  - arrastar a **borda esquerda** muda o início (chegada);
  - arrastar a **borda direita** muda o fim (saída).
- Ao soltar a barra, a nova janela é validada (RN001 e RN002). Se for inválida, a barra volta à posição anterior e aparece um aviso.
  Se for válida, a alteração vai ao servidor por `PATCH /api/port/schedules/{id}/window`.

### RF005: Cadastro e gestão dos 60 berços portuários (PortBerthsScreen)

- Lista os **60 berços** do Porto de Santos, cada um com código (ex.: `SV-01`), nome, setor, calado máximo e categoria de carga (com cor).
- Busca por código, nome, setor ou categoria.
- **Novo berço**, **editar** (tocar no cartão) e **excluir**, com confirmação.
- No modo offline os 60 berços são gerados por `SantosBerthCatalog`, com os mesmos códigos, setores, calados, categorias e ordem do
  backend. Assim o app mostra o porto completo mesmo sem servidor.

### RF006: Catálogo de piers de carga portuária (PortCargosScreen)

- Catálogo dos produtos movimentados: código (ex.: `CRG-16`), nome do produto, **sentido da operação** (embarque/desembarque),
  **perfil de carga** (categoria) e **taxa média diária** (t/dia).
- A taxa diária alimenta o cálculo da duração sugerida da atracação (RN004).
- Busca, criação, edição e exclusão.

### RF007: Catálogo de navios mercantes e códigos IMO (PortShipsScreen)

- Cadastro dos navios pelo **código IMO** (identificador único internacional), com nome, classe (Panamax, porta-contêineres,
  petroleiro etc.), calado máximo, tonelagem padrão e produtos padrão de descarga e carga.
- Busca por nome, IMO ou classe. Criação, edição e exclusão.
- Os navios cadastrados aparecem no `ShipMooringDialog` (RF004) para preencher a atracação automaticamente.

### RF008: Tábuas de marés astronômicas de 30 em 30 minutos (PortTidesScreen)

- Seletor de mês (junho, setembro, novembro de 2026) e botão para **ativar** a tábua usada pelo Lineup.
- Para cada um dos 30 dias, um cartão de resumo mostra a maré **mínima**, a **máxima** e a situação: **Liberado** ou
  **Bloqueado** (dia de maré baixa, quando nenhuma atracação pode estar no berço).
- **Tocando no dia**, o cartão expande e mostra:
  - as **48 leituras do dia, de 30 em 30 minutos** (00:00, 00:30, ..., 23:30), com horário, altura em metros e estado
    (ALTA/BAIXA, com BAIXA em vermelho);
  - um **mini-gráfico de linha** (Canvas) com a curva da maré ao longo do dia.
- Os dados vêm de `GET /api/port/tides/full`. Offline, vêm dos CSVs em `app/src/main/assets/tides/`
  (`Dia;Horario;Altura_m;Estado_Mare;Mes_Referencia`), lidos pelo `TideCsvParser`.

### RF009: Programação geral de atracações (PortArrivalsScreen)

- Lista única (`Pair<Berth, ShipSchedule>`) com **todas as atracações de todos os berços**, em **ordem cronológica**
  (chegada, saída e berço). Um chip troca para a visão **por berço**. É uma visão em lista do mesmo dado mostrado
  graficamente no Lineup.
- Resumo no topo com a quantidade de atracações, de berços e o total de toneladas do filtro.
- Cada item mostra navio, berço e setor, período (dia de chegada ao dia de saída e a duração), descarga e carga,
  tonelagem e status com a cor correspondente.
- Busca por navio, berço, setor, produto ou status. **Nova atracação**, edição (abre o `ShipMooringDialog`) e exclusão.
- Como os dados são os mesmos, uma alteração feita aqui aparece no Lineup e vice-versa.

### RF010: Topologia da Pera Ferroviária FIPS e grade horária (RailPeraScreen)

- **Consulta hora a hora:** data (seletor de calendário) e hora de 00h a 23h, pelos botões **-1h / +1h** ou pelo
  **Slider**. Cada mudança chama `GET /api/rail/pera/state?date=...&hour=...` (com um pequeno atraso para não disparar
  uma chamada a cada passo do Slider). A Pera abre na data das janelas de chegada do backend; depois vale a data escolhida.
- Faixa com a composição que ocupa o anel na hora (prefixo, carga, janela, situação, vagões, km e toneladas).
- **KPIs:** malha interna FIPS, AMVs instalados (soma dos eixos e pátios), moegas com AMV ativo e trens do dia.
- **Canvas topológico** (`TopologiaDaPera`): eixos de descida da Serra (MRS Cremalheira e Rumo Mairinque) chegando à
  triagem, acesso de entrada (cheio) e retorno (vazio), anel de via única com setas no **sentido anti-horário**, moegas
  com a chave AMV ativa (verde) ou desligada (laranja), a composição que ocupa o anel com os vagões **cheios ou vazios**
  e as composições em aproximação sobre o eixo de origem.
- **Gestos no Canvas** (`pointerInput`): tocar numa moega mostra os dados dela e um Switch para comutar o AMV; tocar
  num trem mostra os detalhes; arrastar o diagrama para os lados avança ou volta a hora.
- Abaixo: **cronograma de trens** do dia (prefixo, carga, vagões, eixo, destino, janela na Pera e situação na hora
  consultada) e o **estado dos ramais/moegas**.

### RF011: Moegas subterrâneas e comutação de chaves AMV (RailBranchesScreen)

- Lista os ramais e chaves AMV ligados ao anel (ordenados pela posição no anel) com terminal atendido, região, tipo
  de moega, carga principal e capacidade em vagões/dia. KPIs de AMVs ativos e capacidade ativa.
- O **Switch** chama `toggleRailBranchAmv`, que troca o ramal por uma cópia (`copy()`), envia na hora
  `PATCH /api/rail/branches/{code}/amv?active=...` e reconsulta a Pera, então o diagrama do RF010 já mostra a mudança.
  Se o servidor recusar, a chave volta ao estado anterior.

### RF012: Eixos ferroviários da Serra e pátios de triagem (RailAxesScreen)

- Consulta (`GET /api/rail/axes-yards`) separada em **eixos de descida da Serra** e **pátios de triagem e manobra**,
  com código, concessionária, tipo, capacidade operacional, quantidade de AMVs e status (verde quando operacional/ativo).

### RF013: Cadastro e gestão de locomotivas (RailLocomotivesScreen)

- Lista a frota com código, modelo, **potência nominal (HP)**, operador (Rumo, MRS ou FIPS) e vagões engatados.
- Busca, **Nova locomotiva**, edição e exclusão com confirmação. No diálogo, modelo e potência são campos separados e
  o app monta o texto do backend (ex.: `Wabtec ES44ACi • 4.500 HP`).
- O botão **Vagões (N)** abre o modal do RF014 já com a locomotiva selecionada.

### RF014: Modal de cadastro e inspeção de vagões (WagonsManagementModal)

- `AlertDialog` aberto pelo item **Vagões** do menu, pelo atalho **Modal Vagões** do rodapé ou pelo cartão da locomotiva.
- Seletor de locomotiva, lista interna rolável dos vagões engatados (código, produto, capacidade, origem → destino),
  botão **+ Vagão**, edição e remoção individual persistidas no backend.
- Para vagões hopper, o diálogo tem o botão **Redirecionar para retorno com fertilizante** (logística reversa).
- Limite de 140 vagões por locomotiva (supertrem).

### RF015: Alocação de vagões em composições (RailAllocationScreen)

- Formação sequencial das composições: cada vagão ocupa uma **posição (#001, #002...)** na locomotiva. A lista é
  agrupada por locomotiva e ordenada pela posição, com vagão, mercadoria, peso em toneladas e moega de destino.
- Busca e CRUD completo. No diálogo só aparecem os vagões da locomotiva ainda não alocados, e a posição sugerida é a
  próxima livre. Posição repetida, vagão já alocado ou posição acima de #140 são recusados antes de chamar o servidor.

### RF016: Programação de chegada de locomotivas (RailArrivalsScreen)

- Janelas diárias de chegada na Baixada Santista e entrada na Pera, ordenadas por data e horário, com locomotiva,
  operador, faixa horária, produto, quantidade de vagões, tonelagem, destino e status com cor
  (**Concluída**, **Ocupando a Pera**, **Em Aproximação**, **Programada**).
- Resumo com o total de toneladas previstas, busca, **filtro por status** (chips com a contagem) e CRUD completo.
- No diálogo, vagões e toneladas são campos numéricos (o app monta o resumo `136 vagões • 13600 t`), a data e a faixa
  horária são validadas (dd/mm/aaaa, hh:mm, início antes do fim) e a moega de destino pode ser escolhida entre os ramais.

---

## Regras de negócio

As regras são validadas **no aparelho, antes de enviar ao servidor** (`data/model/LineupRules.kt`). O backend valida de novo.

| Regra | Descrição |
|---|---|
| **RN001** Colisão no berço | Dois navios não podem ocupar o mesmo berço em janelas sobrepostas (`Berth.hasOverlap`). |
| **RN002** Maré baixa | A janela de atracação não pode incluir um dia de maré baixa da tábua ativa. |
| **RN004** Duração sugerida | `duração = ceil(toneladas / taxa diária da carga)`, com mínimo de 1 dia. |
| Janela válida | Chegada e saída entre o dia 1 e o dia 30, com a saída depois da chegada. |
| **RN009** Sentido da Pera | O anel é desenhado em sentido anti-horário, com setas de entrada (cheio) e retorno (vazio). |
| **RN010** Supertrem | No máximo 140 vagões por composição: limite no cadastro de vagões, nas posições (#001 a #140) e nas chegadas. |
| **RN011** Janela horária | A Pera é consultada hora a hora (00h a 23h) na data escolhida. |
| **RN012** Posição do vagão | Na mesma locomotiva não há duas alocações na mesma posição, e um vagão não é alocado duas vezes. |
| **RN013** Locomotiva | Modelo, potência nominal (HP) e operador (Rumo, MRS ou FIPS) são obrigatórios. |
| **RN014** Logística reversa | Hopper descarregado pode voltar ao interior com fertilizante (origem e destino invertidos). |
| **RN015** Chave AMV | O Switch envia o PATCH na hora e atualiza o diagrama da Pera. |
| **RN024** Exclusão | Ao excluir locomotiva ou vagão, as listas locais (vagões e alocações) são atualizadas junto. |

Se o servidor responder com erro (400, 404, 409 ou 500), a mensagem dele aparece num **Snackbar** e a alteração é **revertida** na tela.

---

## Arquitetura

**MVVM com state hoisting**:

- `MainViewModel` (`AndroidViewModel`) guarda todo o estado (`mutableStateOf`, `mutableStateListOf`, `derivedStateOf`
  para filtros e paginação) e é a **única** classe que chama a API.
- As chamadas de rede rodam em **coroutines** (`viewModelScope` + `withContext(Dispatchers.IO)`), sem travar a interface.
- As telas `@Composable` só recebem estado e funções (lambdas). Elas não acessam a rede nem guardam regra de negócio.

```
br.edu.unirv.lineup
├── MainActivity.kt              ponto de entrada
├── MainViewModel.kt             estado, filtros, paginação, chamadas à API, modo offline
├── data
│   ├── model                    modelos (campos iguais ao JSON do backend), CargoCategory, LineupRules,
│   │                            RailModels, RailRules
│   ├── remote                   BackendConfig (URL em SharedPreferences), BackendApiClient (OkHttp + Gson)
│   └── local                    SantosPortDefaultData + SantosBerthCatalog + SantosRailDefaultData (offline),
│                                TideCsvParser
└── ui
    ├── navigation               Screen (sealed class), AppRoot (Scaffold + TopAppBar), AppDrawer (menu lateral)
    ├── components               diálogos (ShipMooringDialog, DialogosFerrovia), LinhaDoTempo e TopologiaDaPera
    │                            (Canvas), componentes comuns
    ├── screens/port             LineupScreen, PortBerthsScreen, PortCargosScreen, PortShipsScreen,
    │                            PortTidesScreen (+ LeiturasDoDia), PortArrivalsScreen
    ├── screens/rail             RailPeraScreen, RailBranchesScreen, RailAxesScreen, RailLocomotivesScreen,
    │                            WagonsManagementModal (+ RailWagonsScreen), RailAllocationScreen, RailArrivalsScreen
    ├── screens/settings         SettingsScreen
    └── theme                    cores e tipografia (Material 3)
```

**Fluxo de dados:** tela → evento (lambda) → `MainViewModel` → valida a regra → `BackendApiClient` → servidor →
recarrega o estado → a tela é recomposta automaticamente.

---

## Endpoints consumidos

| Método | Endpoint | Uso no app |
|---|---|---|
| GET | `/api/port/tides/active` | teste de conexão (RF002) e maré ativa |
| GET | `/api/port/tides/full` | tábuas completas com as leituras de 30 min (RF008) |
| POST | `/api/port/tides/{id}/activate` | ativar uma tábua de maré |
| GET / POST | `/api/port/berths` | listar e criar berços (RF003, RF005) |
| PUT / DELETE | `/api/port/berths/{id}` | editar e excluir berço |
| GET / POST | `/api/port/schedules` | listar e criar atracações (RF004, RF009) |
| PUT / DELETE | `/api/port/schedules/{id}` | editar e excluir atracação |
| PATCH | `/api/port/schedules/{id}/window` | mover ou redimensionar a barra no Canvas (RF004) |
| GET / POST | `/api/port/vessels` | listar e criar navios (RF007) |
| PUT / DELETE | `/api/port/vessels/{imo}` | editar e excluir navio |
| GET / POST | `/api/port/cargos` | listar e criar cargas (RF006) |
| PUT / DELETE | `/api/port/cargos/{codigo}` | editar e excluir carga |
| GET | `/api/rail/pera/state?date=...&hour=...` | estado da Pera e trens na data e hora (RF010) |
| GET | `/api/rail/branches` | listar ramais e moegas (RF010, RF011) |
| PATCH | `/api/rail/branches/{code}/amv?active=...` | comutar a chave AMV pelo Switch (RF011) |
| GET | `/api/rail/axes-yards` | eixos da Serra e pátios de triagem (RF012) |
| GET / POST | `/api/rail/locomotives` | listar e criar locomotivas (RF013) |
| PUT / DELETE | `/api/rail/locomotives/{code}` | editar e excluir locomotiva |
| GET / POST | `/api/rail/wagons` | listar e criar vagões (RF014) |
| PUT / DELETE | `/api/rail/wagons/{wagonCode}` | editar e remover vagão |
| GET / POST | `/api/rail/allocations` | listar e criar alocações (RF015) |
| PUT / DELETE | `/api/rail/allocations/{allocationId}` | editar e excluir alocação |
| GET / POST | `/api/rail/arrivals` | listar e criar chegadas (RF016) |
| PUT / DELETE | `/api/rail/arrivals/{arrivalId}` | editar e excluir chegada |

---

## Como rodar

### 1. Subir o backend

1. Suba o PostgreSQL com o banco `lineup_santos` (usuário `postgres`, senha `unirv`, conforme o `application.properties` do backend).
2. Abra o **LineupBackend** no IntelliJ e rode a classe `org.example.Main` (ou `mvn spring-boot:run`).
3. O servidor sobe em `http://localhost:8080`. Na primeira execução ele cria os 60 berços, navios, cargas e tábuas de maré.
   Para testar, abra `http://localhost:8080/api/port/tides/active` no navegador.

### 2. Abrir o app

1. Abra a pasta do projeto no **Android Studio** e aguarde o Gradle sincronizar.
2. Rode no emulador ou no celular.
3. No app: menu → **Configurações** → escolha o atalho (Emulador, Wi-Fi ou Local) → **Salvar e Testar Conexão**.
4. Com o indicador em **API Online**, os dados vêm do servidor. Sem servidor, o app entra em **Modo Local / Offline** e continua funcionando.

> O tráfego é HTTP puro (servidor local), por isso o manifest usa `usesCleartextTraffic="true"`.
> Com celular físico pelo Wi-Fi, libere a porta 8080 no firewall do Windows.

### Compilar pela linha de comando

```
gradlew.bat assembleDebug
```

Requer o Android SDK (plataforma 37) e JDK 17 ou superior (o JBR do Android Studio serve). Se o projeto não for aberto
pelo Android Studio, crie o `local.properties` com `sdk.dir=...`.

Versões: Gradle 9.6.0, AGP 9.5.1, Kotlin 2.4.21, Compose BOM 2026.09.00, minSdk 28, compileSdk 37.

---

## Testes

Testes unitários em JVM (`app/src/test/java/br/edu/unirv/lineup/`):

```
gradlew.bat testDebugUnitTest
```

- **LineupRulesTest:** colisão no berço (RN001), bloqueio por maré baixa (RN002), duração sugerida (RN004), limites da janela.
- **OfflineDataTest:**
  - `dados offline tem 60 bercos com ids unicos`;
  - `atracacoes de exemplo offline respeitam colisao e mare baixa`;
  - `mare agrupa 48 leituras por dia` (RF008).
- **RailRulesTest:** hora da Pera (RN011), sentido anti-horário do anel (RN009), situação dos trens, modelo e potência
  (RN013), limite de 140 vagões (RN010), logística reversa (RN014), posições das alocações (RN012), status, data,
  horário e resumo de vagões das chegadas (RF016) e geração de ids.
- **OfflineRailDataTest:** consistência dos dados offline da Ferrovia, alocações válidas, chegadas válidas e no máximo
  um trem no anel da Pera em cada hora.
