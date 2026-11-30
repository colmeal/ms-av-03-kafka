# MS-AV-03 - Microserviços Kafka - Sistema de Gerenciamento de Chamados

| Microserviço | Porta | Responsabilidade |
|---|---|---|
| `config-server` | 8888 | Centraliza as configurações (porta, Kafka e H2) de todos os serviços |
| `ticket-service` | 8081 | Recebe o chamado, grava no H2 (`ticketdb`), faz a triagem e publica na fila |
| `technical-service` | 8082 | Consome `chamado-tecnico` e grava no H2 (`technicaldb`) |
| `financial-service` | 8083 | Consome `chamado-financeiro` e grava no H2 (`financialdb`) |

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

## Configurações centralizadas (config-server)

Ficam em `config-server/src/main/resources/repo-config`:

- `application.properties`: compartilhado (Kafka `bootstrap-servers`, nomes dos tópicos, driver/usuário do H2)
- `ticket-service.properties`: *producer* JSON
- `technical-service.properties`: *consumer* JSON, tópico `chamado-tecnico`
- `financial-service.properties`: *consumer* JSON, tópico `chamado-financeiro`
- `<servico>-dev.properties`: ambiente de desenvolvimento - `server.port` (8081 / 8082 / 8083) e URL do H2 de cada serviço

Os serviços usam `spring.profiles.active=dev` (mesmo modelo de `carro` / `carro-dev` visto em aula).
Para outro ambiente, basta criar por exemplo `ticket-service-prd.properties` e iniciar com `--spring.profiles.active=prd`.

O config-server usa o perfil `native` (lê os arquivos do classpath). Para usar um repositório **git** como visto em aula, copie
esses arquivos para o repositório, faça o *commit* e troque as propriedades em `config-server/src/main/resources/application.properties`
(já existe o exemplo comentado).

Consultar: `curl http://localhost:8888/ticket-service/default`

## Execução

1. Iniciar o Kafka (diretório `bin\windows` do Kafka):
   - `kafka-storage.bat random-uuid`
   - `kafka-storage.bat format --standalone -t [UUID] -c ..\config\server.properties` (somente na 1ª vez)
   - `kafka-server-start.bat ..\config\server.properties`
2. Iniciar **primeiro** o `config-server` e depois os demais (em cada pasta): `mvnw spring-boot:run`
   - Os tópicos `chamado-tecnico` e `chamado-financeiro` são criados automaticamente pelo `ticket-service` (`KafkaConfig`)
   - Requer JDK 17+ (`JAVA_HOME` apontando para ele)

Testes: `mvnw test` em cada projeto. Os testes usam `src/test/resources/application.properties`, que não depende
do config-server nem do Kafka estarem no ar.

Swagger: `http://localhost:{porta}/swagger-ui/index.html` - Console H2: `http://localhost:{porta}/h2-console`

## Endpoints

### ticket-service (8081)
- `POST /api/chamados` - Abrir chamado
- `GET /api/chamados/{id}` - Consultar chamado
- `GET /api/chamados` - Listar chamados
- `GET /api/chamados/{id}/historico` - Consultar histórico (abertura, encaminhamento para a fila ou falha no envio)

```bash
curl -X POST http://localhost:8081/api/chamados -H "Content-Type: application/json" -d '{
  "nomeCliente": "Maria Silva",
  "email": "maria@email.com",
  "telefone": "11999990000",
  "categoria": "TECNICO",
  "descricao": "Internet sem conexão desde ontem"
}'

curl -X POST http://localhost:8081/api/chamados -H "Content-Type: application/json" -d '{
  "nomeCliente": "João Souza",
  "email": "joao@email.com",
  "telefone": "11888887777",
  "categoria": "FINANCEIRO",
  "descricao": "Cobrança em duplicidade na fatura"
}'

curl http://localhost:8081/api/chamados/1/historico
```

`status` (ABERTO) e `dataAbertura` são definidos pelo serviço.

### technical-service (8082)
- `PUT /api/chamados/tecnico/{id}` - Atualizar os dados do chamado
- `GET /api/chamados/tecnico/{id}` - Consultar chamado técnico
- `GET /api/chamados/tecnico` - Listar chamados técnicos

```bash
curl -X PUT http://localhost:8082/api/chamados/tecnico/1 -H "Content-Type: application/json" -d '{
  "tipoConexao": "FIBRA",
  "velocidadeContratada": 500,
  "velocidadeInformada": 0,
  "possuiSinal": false,
  "enderecoInstalacao": "Rua das Flores, 100 - São Paulo/SP",
  "necessitaVisita": true
}'
```

### financial-service (8083)
- `PUT /api/chamados/financeiro/{id}` - Atualizar os dados do chamado
- `GET /api/chamados/financeiro/{id}` - Consultar chamado financeiro
- `GET /api/chamados/financeiro` - Listar chamados financeiros

```bash
curl -X PUT http://localhost:8083/api/chamados/financeiro/2 -H "Content-Type: application/json" -d '{
  "numeroFatura": "FAT-2026-0001",
  "valorFatura": 129.90,
  "dataVencimento": "2026-11-10",
  "dataPagamento": "2026-11-12",
  "formaPagamento": "PIX"
}'
```

No PUT, `id`, `nomeCliente` e `descricao` (vindos da fila) não são alterados.
