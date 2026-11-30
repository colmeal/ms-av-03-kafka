# MS-AV-03 - Microserviços Kafka - Sistema de Gerenciamento de Chamados

Solução em microsserviços para uma operadora de internet: um serviço central recebe os chamados, faz a triagem
por categoria e os encaminha via **Kafka** para os serviços de atendimento técnico e financeiro.
As configurações de todos os serviços ficam centralizadas em um **Spring Cloud Config Server**.

| Microsserviço | Porta | Responsabilidade |
|---|---|---|
| `config-server` | 8888 | Centraliza as configurações (porta, Kafka e H2) de todos os serviços |
| `ticket-service` | 8081 | Recebe o chamado, grava no H2 (`ticketdb`), faz a triagem e publica na fila |
| `technical-service` | 8082 | Consome a fila `chamado-tecnico` e grava no H2 (`technicaldb`) |
| `financial-service` | 8083 | Consome a fila `chamado-financeiro` e grava no H2 (`financialdb`) |

```
                       POST /api/chamados
                              |
                      [ ticket-service ]  --- H2 ticketdb (chamado + histórico)
                         triagem por categoria
              TECNICO /                      \ FINANCEIRO
     topic chamado-tecnico            topic chamado-financeiro
             |                                  |
   [ technical-service ]               [ financial-service ]
     H2 technicaldb                      H2 financialdb

   todos buscam a configuração em  [ config-server :8888 ]
```

Mensagem publicada nas filas (JSON): `{"id": 1, "nomeCliente": "...", "descricao": "..."}`

Tecnologias: Java 17+, Spring Boot 4.1.2, Spring Cloud 2025.1.4 (Config), Spring Kafka, Spring Data JPA, H2, Springdoc (Swagger).

---

## Como executar (Windows)

> Todos os comandos abaixo são para o **PowerShell**.

### 1. Pré-requisitos

| Item | Observação |
|---|---|
| **JDK 17 ou superior** | Testado com o JDK 21. Necessário para os microsserviços **e** para o Kafka |
| **Apache Kafka 4.x** | Download no passo 3 (testado com o Kafka 4.4.0) |
| Internet | Na 1ª execução o Maven Wrapper baixa o Maven e as dependências |
| Git (opcional) | Para clonar; também é possível baixar o ZIP pelo GitHub |

**Não é necessário instalar o Maven**: cada projeto tem o Maven Wrapper (`mvnw.cmd`).

Verifique a versão do Java:

```powershell
java -version
```

Se a versão for menor que 17, ou se houver mais de um JDK instalado, aponte o `JAVA_HOME` para o JDK 17+
**em cada janela do PowerShell** usada nos passos seguintes (ajuste o caminho para o da sua máquina):

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-21"
```

### 2. Obter o projeto

```powershell
git clone https://github.com/colmeal/ms-av-03-kafka.git
```

Ou, no GitHub, clique em **Code > Download ZIP** e extraia.

Estrutura:

```
ms-av-03-kafka
├── config-server       (MS 4 - configurações centralizadas)
├── ticket-service      (MS 1 - atendimento e triagem)
├── technical-service   (MS 2 - atendimento técnico)
└── financial-service   (MS 3 - atendimento financeiro)
```

### 3. Instalar e iniciar o Kafka

1. Em https://kafka.apache.org/downloads baixe o arquivo **Binary** (`kafka_2.13-4.x.x.tgz` - não o *Source*).
2. Extraia para uma pasta com **caminho curto**, por exemplo `C:\kafka` (caminhos longos causam o erro
   *"The input line is too long"* no Windows). O Windows 10/11 já possui o `tar`:

   ```powershell
   tar -xzf "$env:USERPROFILE\Downloads\kafka_2.13-4.4.0.tgz" -C C:\
   ```

   ```powershell
   Rename-Item C:\kafka_2.13-4.4.0 C:\kafka
   ```

3. (Recomendado) Em `C:\kafka\config\server.properties` altere a linha `log.dirs` para:

   ```properties
   log.dirs=C:/kafka/kraft-logs
   ```

4. Formatar o armazenamento - **somente na 1ª vez**. A partir de `bin\windows` a pasta `config` fica
   **dois níveis acima** (`..\..\config`):

   ```powershell
   cd C:\kafka\bin\windows
   ```

   ```powershell
   .\kafka-storage.bat random-uuid
   ```

   Copie o UUID exibido e use no comando abaixo:

   ```powershell
   .\kafka-storage.bat format --standalone -t COLE_O_UUID_AQUI -c ..\..\config\server.properties
   ```

5. Iniciar o Kafka (deixe esta janela aberta; ele fica em `localhost:9092`):

   ```powershell
   .\kafka-server-start.bat ..\..\config\server.properties
   ```

   O Kafka está pronto quando aparecer a linha `Kafka Server started`.

> As mensagens `Reconfiguration failed` e `DEPRECATED: A Log4j 1.x configuration...` são apenas avisos de log e podem ser ignoradas.

Não é necessário criar os tópicos: `chamado-tecnico` e `chamado-financeiro` são criados automaticamente
pelo `ticket-service` (classe `KafkaConfig`).

### 4. Iniciar os microsserviços

Abra **uma janela do PowerShell para cada serviço**, na pasta do projeto, e inicie-os **nesta ordem**,
esperando cada um exibir a linha `Started ...Application` antes de iniciar o próximo.
Lembre-se de definir o `JAVA_HOME` em cada janela, se necessário (passo 1).

**1º - config-server** (os demais serviços buscam as configurações nele ao iniciar):

```powershell
cd ms-av-03-kafka\config-server
```

```powershell
.\mvnw.cmd spring-boot:run
```

Para conferir, abra no navegador http://localhost:8888/ticket-service/dev - deve exibir as configurações em JSON.

**2º - ticket-service**, **3º - technical-service** e **4º - financial-service** (um em cada janela):

```powershell
cd ms-av-03-kafka\ticket-service
```

```powershell
cd ms-av-03-kafka\technical-service
```

```powershell
cd ms-av-03-kafka\financial-service
```

e em cada uma delas:

```powershell
.\mvnw.cmd spring-boot:run
```

> A 1ª execução demora alguns minutos (download do Maven e das dependências). As seguintes são rápidas.

Para encerrar um serviço, pressione `Ctrl + C` na janela dele.

### 5. Testar

A forma mais simples é pelo **Swagger** de cada serviço, no navegador:

- ticket-service: http://localhost:8081/swagger-ui/index.html
- technical-service: http://localhost:8082/swagger-ui/index.html
- financial-service: http://localhost:8083/swagger-ui/index.html

Ou pelo PowerShell, executando os comandos abaixo em uma nova janela:

**Abrir um chamado técnico e um financeiro** (ticket-service):

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/chamados -ContentType "application/json" -Body '{"nomeCliente":"Maria Silva","email":"maria@email.com","telefone":"11999990000","categoria":"TECNICO","descricao":"Internet sem conexao desde ontem"}'
```

```powershell
Invoke-RestMethod -Method Post -Uri http://localhost:8081/api/chamados -ContentType "application/json" -Body '{"nomeCliente":"Joao Souza","email":"joao@email.com","telefone":"11888887777","categoria":"FINANCEIRO","descricao":"Cobranca em duplicidade na fatura"}'
```

**Conferir os chamados e o histórico** (o histórico deve mostrar *"Chamado encaminhado para a fila chamado-tecnico"*):

```powershell
Invoke-RestMethod http://localhost:8081/api/chamados
```

```powershell
Invoke-RestMethod http://localhost:8081/api/chamados/1/historico
```

**Conferir que cada chamado chegou somente no serviço da sua categoria** (apenas `id`, `nomeCliente` e
`descricao` preenchidos):

```powershell
Invoke-RestMethod http://localhost:8082/api/chamados/tecnico
```

```powershell
Invoke-RestMethod http://localhost:8083/api/chamados/financeiro
```

**Completar os dados do chamado técnico (id 1) e do financeiro (id 2):**

```powershell
Invoke-RestMethod -Method Put -Uri http://localhost:8082/api/chamados/tecnico/1 -ContentType "application/json" -Body '{"tipoConexao":"FIBRA","velocidadeContratada":500,"velocidadeInformada":0,"possuiSinal":false,"enderecoInstalacao":"Rua das Flores, 100 - Sao Paulo/SP","necessitaVisita":true}'
```

```powershell
Invoke-RestMethod -Method Put -Uri http://localhost:8083/api/chamados/financeiro/2 -ContentType "application/json" -Body '{"numeroFatura":"FAT-2026-0001","valorFatura":129.90,"dataVencimento":"2026-11-10","dataPagamento":"2026-11-12","formaPagamento":"PIX"}'
```

(Opcional) Ver as mensagens diretamente na fila do Kafka, a partir de `C:\kafka\bin\windows`:

```powershell
.\kafka-console-consumer.bat --topic chamado-tecnico --from-beginning --bootstrap-server localhost:9092
```

---

## Endpoints

### ticket-service (8081)

| Método | Endpoint | Descrição |
|---|---|---|
| POST | `/api/chamados` | Abrir chamado (grava e encaminha para a fila da categoria) |
| GET | `/api/chamados/{id}` | Consultar chamado |
| GET | `/api/chamados` | Listar chamados |
| GET | `/api/chamados/{id}/historico` | Consultar histórico (abertura, encaminhamento para a fila ou falha no envio) |

Chamado: `id`, `nomeCliente`, `email`, `telefone`, `categoria` (`TECNICO` ou `FINANCEIRO`), `descricao`,
`status` (`ABERTO` ou `FECHADO`), `dataAbertura`. O `id`, o `status` (ABERTO) e a `dataAbertura` são definidos pelo serviço.
Os campos `nomeCliente`, `email`, `telefone`, `categoria` e `descricao` são obrigatórios (retorna `400` com a lista de erros).

### technical-service (8082)

| Método | Endpoint | Descrição |
|---|---|---|
| PUT | `/api/chamados/tecnico/{id}` | Atualizar os dados do chamado |
| GET | `/api/chamados/tecnico/{id}` | Consultar chamado técnico |
| GET | `/api/chamados/tecnico` | Listar chamados técnicos |

Chamado técnico: `id`, `nomeCliente`, `descricao` (vindos da fila), `tipoConexao` (`FIBRA`, `RADIO` ou `CABO`),
`velocidadeContratada` (Mbps), `velocidadeInformada` (Mbps), `possuiSinal`, `enderecoInstalacao`, `necessitaVisita`.

### financial-service (8083)

| Método | Endpoint | Descrição |
|---|---|---|
| PUT | `/api/chamados/financeiro/{id}` | Atualizar os dados do chamado |
| GET | `/api/chamados/financeiro/{id}` | Consultar chamado financeiro |
| GET | `/api/chamados/financeiro` | Listar chamados financeiros |

Chamado financeiro: `id`, `nomeCliente`, `descricao` (vindos da fila), `numeroFatura`, `valorFatura`,
`dataVencimento` e `dataPagamento` (formato `yyyy-MM-dd`), `formaPagamento` (`PIX`, `BOLETO` ou `CARTAO`).

Nos dois serviços, o PUT não altera `id`, `nomeCliente` e `descricao` (vindos da fila) e retorna `404` se o chamado
ainda não foi recebido. Se uma mesma mensagem chegar duas vezes na fila, ela é ignorada para não apagar os dados já preenchidos.

---

## Consoles do banco H2

| Serviço | Console | JDBC URL |
|---|---|---|
| ticket-service | http://localhost:8081/h2-console | `jdbc:h2:mem:ticketdb` |
| technical-service | http://localhost:8082/h2-console | `jdbc:h2:mem:technicaldb` |
| financial-service | http://localhost:8083/h2-console | `jdbc:h2:mem:financialdb` |

Usuário `sa`, senha `password`. Os bancos são em memória: os dados são perdidos ao reiniciar o serviço.

---

## Configurações centralizadas (config-server)

Ficam em `config-server/src/main/resources/repo-config`:

- `application.properties`: compartilhado (Kafka `bootstrap-servers`, nomes dos tópicos, driver/usuário do H2)
- `ticket-service.properties`: *producer* JSON
- `technical-service.properties`: *consumer* JSON, tópico `chamado-tecnico`
- `financial-service.properties`: *consumer* JSON, tópico `chamado-financeiro`
- `<servico>-dev.properties`: ambiente de desenvolvimento - `server.port` (8081 / 8082 / 8083) e URL do H2 de cada serviço

Os serviços usam `spring.profiles.active=dev` (mesmo modelo de `carro` / `carro-dev` visto em aula) e só têm
localmente o nome da aplicação e o endereço do config-server (`spring.config.import=configserver:http://localhost:8888`).
Para outro ambiente, basta criar por exemplo `ticket-service-prd.properties` e iniciar com `--spring.profiles.active=prd`.

O config-server usa o perfil `native` (lê os arquivos do próprio projeto, sem precisar configurar nada). Para usar um
repositório **git** como visto em aula, copie esses arquivos para o repositório, faça o *commit* e troque as
propriedades em `config-server/src/main/resources/application.properties` (o exemplo já está comentado).

---

## Testes automatizados

Em cada projeto:

```powershell
.\mvnw.cmd test
```

Os testes usam `src/test/resources/application.properties` e não dependem do config-server nem do Kafka estarem no ar.

---

## Problemas comuns

| Sintoma | Causa / solução |
|---|---|
| `class file has wrong version 61.0, should be 52.0` (ou `UnsupportedClassVersionError`) | O Maven/Kafka está usando um Java antigo. Defina o `JAVA_HOME` para o JDK 17+ (passo 1) na mesma janela |
| Serviço não inicia: `ConfigClientFailFastException: Could not locate PropertySource...` / `Connection refused` em `http://localhost:8888` | O config-server não está no ar. Inicie-o primeiro e aguarde o `Started` |
| `Port 8081 was already in use` (ou 8082/8083/8888) | Já existe um processo na porta. Encerre a outra instância com `Ctrl + C` |
| O histórico mostra *"Falha ao encaminhar para a fila ..."* e o POST demora ~1 minuto | O Kafka não está rodando. Inicie o Kafka (passo 3) e abra um novo chamado |
| Chamado não aparece no technical/financial-service | Verifique se o Kafka está no ar e se o serviço foi iniciado; ele recebe as mensagens pendentes ao iniciar |
| Kafka encerra com `AccessDeniedException` / `log directory has failed` | Limitação conhecida do Kafka no Windows (ocorre ao **excluir** tópicos). Pare o Kafka, apague a pasta `C:\kafka\kraft-logs`, refaça o passo 3.4 (formatar) e inicie novamente |
| `The input line is too long` ao iniciar o Kafka | Caminho da pasta do Kafka muito longo. Use `C:\kafka` |
