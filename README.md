<div align="center">

# 💰 Controle Financeiro API

**API REST para controle financeiro pessoal, com saldo sempre consistente.**

Contas, categorias e transações por usuário, autenticação JWT, cache com Redis e documentação Swagger.

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-4169E1?style=for-the-badge&logo=postgresql&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-cache-DC382D?style=for-the-badge&logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white)
![Swagger](https://img.shields.io/badge/OpenAPI-Swagger-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)

[Funcionalidades](#-funcionalidades) •
[Como rodar](#-como-rodar) •
[Primeiro administrador](#-primeiro-administrador) •
[Endpoints](#-endpoints) •
[Arquitetura](#-arquitetura) •
[Roadmap](#-roadmap)

</div>

---

## ✨ Funcionalidades

- 🔐 **Autenticação JWT** com chaves RSA e perfis de acesso (`Usuario` e `Admin`)
- 🏦 **Contas** por usuário: criar, listar, buscar, renomear, apagar e depositar
- 🧾 **Transações** de 6 tipos (receita, despesa, transferências, investimento e estorno): criar, listar, buscar, editar e apagar
- 🔎 **Filtros** de transações por conta, por categoria e por período
- ⚖️ **Saldo consistente:** criar, editar (inclusive trocando de conta) ou apagar uma transação ajusta o saldo automaticamente, e o saldo nunca fica negativo
- 🗂️ **Categorias** padrão criadas pelas migrations, com nomes únicos (sem diferenciar maiúsculas)
- 🛡️ **Isolamento entre usuários:** cada pessoa enxerga e altera apenas os próprios dados
- ⚡ **Cache com Redis** nas listagens e consultas, com invalidação a cada alteração
- 🔄 **Concorrência segura** nas contas com controle otimista de versão
- 📖 **Swagger UI** com botão de autenticação Bearer
- 🐘 **Migrations versionadas** com Flyway e índices nas consultas principais
- 🐳 **Docker Compose** para subir tudo com um comando

## 🧰 Tecnologias

| Camada | Tecnologia |
|---|---|
| Linguagem | Java 17 |
| Framework | Spring Boot 4 (Web, Security, Data JPA, Validation, Cache) |
| Segurança | OAuth2 Resource Server, JWT assinado com RSA |
| Banco de dados | PostgreSQL 15 + Flyway |
| Cache | Redis |
| Documentação | springdoc-openapi (Swagger UI) |
| Mapeamento | MapStruct e Lombok |
| Build | Maven (wrapper incluído) |
| Infraestrutura | Docker e Docker Compose |

## 🏗️ Arquitetura

```mermaid
flowchart LR
    C([Cliente]) -->|HTTP + Bearer token| S[Spring Security<br/>valida o JWT]
    S --> CT[Controllers]
    CT --> SV[Services<br/>regras de negócio]
    SV --> R[(Redis<br/>cache)]
    SV --> RP[Repositories<br/>Spring Data JPA]
    RP --> DB[(PostgreSQL)]
    F[Flyway] -.->|migrations| DB
```

### Modelo de dados

```mermaid
erDiagram
    USERS ||--o{ ACCOUNTS : possui
    USERS ||--o{ TRANSACTION : realiza
    USERS }o--o{ SCOPES : "tem perfil"
    ACCOUNTS ||--o{ TRANSACTION : registra
    CATEGORY ||--o{ TRANSACTION : classifica

    USERS {
        bigint id PK
        string name
        string email
        string password
    }
    ACCOUNTS {
        bigint id PK
        string name
        decimal balance
        bigint version
    }
    TRANSACTION {
        bigint id PK
        string description
        decimal amount
        string type
        date transaction_date
    }
    CATEGORY {
        bigint id PK
        string name
        string type
    }
    SCOPES {
        bigint id PK
        string name
    }
```

### Estrutura do projeto

```
src/main/java/com/jm/controleFinanceiro/
├── config/         # Segurança (JWT, CORS), OpenAPI, Redis e tratamento global de erros
├── controller/     # Endpoints REST, com request/ e response/ (DTOs)
├── enums/          # TransactionType
├── exceptions/     # Exceções de negócio
├── mapper/         # Conversão entidade <-> DTO (MapStruct)
├── model/          # Entidades JPA
├── repository/     # Repositórios Spring Data
└── service/        # Regras de negócio
src/main/resources/
├── application.yaml
└── db/migration/   # Migrations do Flyway (V1 ... V10)
```

## 🚀 Como rodar

### Pré-requisitos

- Docker e Docker Compose
- OpenSSL (para gerar as chaves do JWT)
- JDK 17+ (somente para rodar a aplicação fora do Docker)

### 1. Clonar o repositório

```bash
git clone https://github.com/Jmarceloapolinario/controleFinanceiro.git
cd controleFinanceiro
```

### 2. Configurar as variáveis de ambiente

```bash
cp .env.example .env
```

Edite o `.env` e troque pelo menos `DB_PASSWORD`. O `docker compose` lê esse arquivo automaticamente.

### 3. Gerar as chaves do JWT

A API assina os tokens com uma chave privada RSA e os valida com a chave pública. Esses arquivos **não ficam no repositório** (`*.pem` e `*.pub` estão no `.gitignore`), então cada pessoa gera os seus:

```bash
# 1. Chave privada temporária
openssl genrsa -out app.key 2048

# 2. Chave pública (formato X.509)
openssl rsa -in app.key -pubout -out src/main/resources/authz.pub

# 3. Chave privada em PKCS#8 (formato que o Spring lê)
openssl pkcs8 -topk8 -inform PEM -outform PEM -nocrypt \
  -in app.key -out src/main/resources/authz.pem

# 4. Remove a chave temporária
rm app.key
```

> [!WARNING]
> Nunca faça commit dessas chaves e gere chaves novas para cada ambiente. Fora do desenvolvimento, aponte para chaves externas com `JWT_PUBLIC_KEY` e `JWT_PRIVATE_KEY` (por exemplo `file:/etc/secrets/authz.pem`).

### 4. Subir a aplicação

<details open>
<summary><b>Opção A: tudo no Docker (aplicação, Postgres e Redis)</b></summary>

```bash
docker compose up -d --build
```

As chaves precisam existir em `src/main/resources/` **antes** do build: o `Dockerfile` copia a pasta `src`, e as chaves ficam empacotadas no JAR da imagem. Por isso, não publique essa imagem em registros públicos.

</details>

<details>
<summary><b>Opção B: Postgres e Redis no Docker, aplicação local (bom para desenvolvimento)</b></summary>

```bash
docker compose up -d postgres redis

# Linux / macOS: exporta o .env para o processo da aplicação
set -a && source .env && set +a
./mvnw spring-boot:run
```

O Spring Boot **não lê o `.env` sozinho**. No Windows, defina as variáveis no terminal ou na configuração de execução da IDE. Se o `DB_PASSWORD` do `.env` for diferente do padrão da aplicação (`postgres`), ele precisa ser exportado, senão a conexão falha.

</details>

Nas duas opções, as migrations rodam na inicialização e a API fica em **http://localhost:8080** (porta alterável com `APP_PORT` na opção A).

### Variáveis de ambiente

| Variável | Padrão da aplicação | Descrição |
|---|---|---|
| `DB_HOST` | `localhost` | Host do PostgreSQL |
| `DB_PORT` | `5432` | Porta do PostgreSQL no host |
| `DB_NAME` | `controle_financeiro` | Nome do banco |
| `DB_USERNAME` | `postgres` | Usuário do banco |
| `DB_PASSWORD` | `postgres` | Senha do banco |
| `DB_DDL_AUTO` | `validate` | Modo do Hibernate |
| `DB_SHOW_SQL` | `true` | Exibe o SQL no log |
| `DB_FORMAT_SQL` | `true` | Formata o SQL do log |
| `REDIS_HOST` | `localhost` | Host do Redis |
| `REDIS_PORT` | `6379` | Porta do Redis |
| `REDIS_PASSWORD` | vazio | Senha do Redis |
| `FLYWAY_ENABLED` | `true` | Habilita as migrations |
| `SWAGGER_ENABLED` | `true` | Habilita a documentação Swagger (use `false` em produção) |
| `JWT_PUBLIC_KEY` | `classpath:authz.pub` | Localização da chave pública |
| `JWT_PRIVATE_KEY` | `classpath:authz.pem` | Localização da chave privada |
| `APP_PORT` | `8080` | Porta da API (somente no `docker compose`) |

## 📖 Documentação interativa (Swagger)

Com a aplicação no ar, abra **http://localhost:8080/swagger-ui.html**.

Para testar os endpoints protegidos:

1. Execute `POST /users` e depois `POST /login`, e copie o `accessToken` da resposta.
2. Clique em **Authorize**, cole **somente o token** (sem escrever `Bearer`) e confirme.
3. Chame qualquer endpoint.

O token expira em 10 minutos. Depois disso, faça login de novo e autorize outra vez. As rotas da documentação são públicas, então defina `SWAGGER_ENABLED=false` em produção.

## 🔑 Autenticação

1. Cadastre um usuário em `POST /users`.
2. Faça login em `POST /login` e copie o `accessToken`.
3. Envie o token nas demais requisições: `Authorization: Bearer <token>`.

O token expira em 10 minutos (`expiresIn: 600`). Depois disso, faça login novamente.

## 👑 Primeiro administrador

A API **não tem endpoint para criar ou promover administradores, de propósito**: assim ninguém consegue ganhar privilégios pela própria API. **O primeiro administrador deve ser criado diretamente no banco de dados.**

Todo usuário cadastrado recebe o perfil `Usuario`. O perfil `Admin` é necessário para criar categorias (`POST /category`).

**1. Cadastre o usuário normalmente** com `POST /users` (o e-mail é gravado em minúsculas).

**2. Abra o banco** (o nome do container e as credenciais vêm do compose e do seu `.env`):

```bash
docker exec -it controle-financeiro-db psql -U <DB_USERNAME> -d <DB_NAME>
```

Também funciona qualquer cliente SQL (DBeaver, DataGrip, pgAdmin) conectado em `localhost:<DB_PORT>`.

**3. Atribua o perfil `Admin`** (use o e-mail em minúsculas):

```sql
INSERT INTO users_scopes (user_id, scope_id)
SELECT u.id, s.id
FROM users u, scopes s
WHERE u.email = 'maria@email.com' AND s.name = 'Admin';
```

**4. Confira o resultado:**

```sql
SELECT u.email, s.name AS perfil
FROM users u
JOIN users_scopes us ON us.user_id = u.id
JOIN scopes s ON s.id = us.scope_id
ORDER BY u.email;
```

O usuário deve aparecer com `Usuario` e `Admin`.

**5. Faça login novamente.** O perfil vai dentro do token, então tokens emitidos antes da mudança continuam sem o `Admin`. Com o token novo, `POST /category` passa a funcionar.

## 📡 Endpoints

Todos exigem token, exceto `POST /users` e `POST /login`.

| Método | Rota | Descrição | Acesso |
|---|---|---|---|
| `POST` | `/users` | Cadastra um usuário | Público |
| `POST` | `/login` | Autentica e retorna o token | Público |
| `POST` | `/account` | Cria uma conta | Autenticado |
| `GET` | `/account` | Lista as contas do usuário (paginado) | Autenticado |
| `GET` | `/account/{id}` | Busca uma conta | Autenticado |
| `PUT` | `/account/{id}` | Renomeia a conta | Autenticado |
| `DELETE` | `/account/{id}` | Apaga a conta **e suas transações** | Autenticado |
| `POST` | `/account/deposit/{id}` | Deposita um valor na conta | Autenticado |
| `POST` | `/transaction` | Registra uma transação e atualiza o saldo | Autenticado |
| `GET` | `/transaction` | Lista as transações do usuário (paginado) | Autenticado |
| `GET` | `/transaction/{id}` | Busca uma transação | Autenticado |
| `PUT` | `/transaction/{id}` | Edita a transação (valor, tipo, conta, categoria, data) e ajusta o saldo | Autenticado |
| `DELETE` | `/transaction/{id}` | Apaga a transação e desfaz o efeito no saldo | Autenticado |
| `GET` | `/transaction/account/{accountId}` | Transações de uma conta (paginado) | Autenticado |
| `GET` | `/transaction/category/{categoryId}` | Transações de uma categoria (paginado) | Autenticado |
| `GET` | `/transaction/date-range?from=&to=` | Transações de um período (paginado) | Autenticado |
| `POST` | `/category` | Cria uma categoria | 🛡️ Admin |
| `GET` | `/category` | Lista as categorias (paginado) | Autenticado |
| `GET` | `/category/{id}` | Busca uma categoria | Autenticado |

A paginação usa os parâmetros padrão do Spring: `?page=0&size=10&sort=id,desc`.

Os dois `DELETE` respondem `200` com uma mensagem de confirmação.

<details>
<summary><b>Corpos das requisições</b></summary>

| Rota | Corpo (JSON) |
|---|---|
| `POST /users` | `{"name", "email", "password"}` (senha de 6 a 255 caracteres) |
| `POST /login` | `{"email", "password"}` |
| `POST /account` | `{"name", "balance"}` (saldo inicial maior ou igual a zero) |
| `PUT /account/{id}` | `{"name"}` |
| `POST /account/deposit/{id}` | `{"amount"}` (maior que zero) |
| `POST /transaction` e `PUT /transaction/{id}` | `{"description", "amount", "type", "transactionDate", "accountId", "categoryId"}` |
| `POST /category` | `{"name", "type"}` |

`transactionDate`, `from` e `to` usam o formato `AAAA-MM-DD`.

</details>

### 🔎 Filtros de transações

- `GET /transaction/account/{accountId}`: se a conta não existir ou não for do usuário, responde `404`.
- `GET /transaction/category/{categoryId}`: filtra pela categoria.
- `GET /transaction/date-range?from=2026-01-01&to=2026-01-31`: período inclusivo. Se `from` for posterior a `to`, responde `400`.

Em todos, se não houver resultado a resposta é `200` com a página vazia.

## ⚖️ Regras de negócio

### Saldo

| Tipo de transação | Efeito no saldo |
|---|---|
| `INCOME` | ➕ Soma |
| `TRANSFER_IN` | ➕ Soma |
| `REFUND` | ➕ Soma |
| `EXPENSE` | ➖ Subtrai |
| `TRANSFER_OUT` | ➖ Subtrai |
| `INVESTMENT` | ➖ Subtrai |

- O saldo só muda por **transação** ou **depósito**. O `PUT /account/{id}` altera apenas o nome.
- Ao **editar** uma transação, a API desfaz o efeito antigo e aplica o novo. Se a conta mudar, o efeito antigo sai da conta antiga e o novo entra na conta de destino (que precisa ser do usuário).
- Ao **apagar** uma transação, o efeito dela é revertido.
- Se uma operação deixaria o saldo abaixo de zero (despesa, edição ou exclusão de uma receita), a API responde `400` com `Insufficient balance in the account`.

### Dados

- **E-mail:** é guardado em minúsculas e sem espaços nas pontas. `Maria@Email.com` e `maria@email.com` são o mesmo usuário, e o login aceita qualquer capitalização.
- **Categorias:** o nome é único sem diferenciar maiúsculas (`Lazer` e `lazer` conflitam, resposta `409`).
- **Contas e transações** são privadas de cada usuário. Acessar o recurso de outra pessoa resulta em `404`.

### Respostas de erro

| Status | Quando |
|---|---|
| `400` | Validação do corpo, saldo insuficiente ou período inválido |
| `401` | E-mail ou senha incorretos, ou token ausente ou expirado |
| `403` | Perfil sem permissão (por exemplo, criar categoria sem ser `Admin`) |
| `404` | Recurso não encontrado (ou de outro usuário) |
| `409` | E-mail ou categoria já existente |

```json
{
  "timestamp": "2026-12-07T10:30:00",
  "status": 400,
  "message": "Insufficient balance in the account"
}
```

## 🧪 Exemplo de uso

<details open>
<summary><b>Fluxo completo com curl</b></summary>

```bash
# 1. Criar usuário
curl -X POST http://localhost:8080/users \
  -H "Content-Type: application/json" \
  -d '{"name":"Maria","email":"maria@email.com","password":"senha123"}'

# 2. Login (copie o accessToken da resposta)
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d '{"email":"maria@email.com","password":"senha123"}'

TOKEN="cole_o_token_aqui"

# 3. Criar uma conta com saldo inicial de 1000
curl -X POST http://localhost:8080/account \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"name":"Conta Corrente","balance":1000.00}'

# 4. Listar categorias (para pegar o categoryId)
curl http://localhost:8080/category -H "Authorization: Bearer $TOKEN"

# 5. Registrar uma despesa (saldo: 1000 -> 849.50)
curl -X POST http://localhost:8080/transaction \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Supermercado",
    "amount": 150.50,
    "type": "EXPENSE",
    "transactionDate": "2026-12-07",
    "accountId": 1,
    "categoryId": 1
  }'

# 6. Editar a transação (o saldo é recalculado)
curl -X PUT http://localhost:8080/transaction/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "description": "Supermercado do mês",
    "amount": 200.00,
    "type": "EXPENSE",
    "transactionDate": "2026-12-07",
    "accountId": 1,
    "categoryId": 1
  }'

# 7. Filtrar por período
curl "http://localhost:8080/transaction/date-range?from=2026-12-01&to=2026-12-31" \
  -H "Authorization: Bearer $TOKEN"

# 8. Depositar na conta
curl -X POST http://localhost:8080/account/deposit/1 \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"amount": 200.00}'

# 9. Apagar a transação (o saldo volta)
curl -X DELETE http://localhost:8080/transaction/1 \
  -H "Authorization: Bearer $TOKEN"
```

</details>

## 🗂️ Categorias padrão

| Despesas | Receitas |
|---|---|
| Alimentação | Salário |
| Moradia | Investimentos |
| Transporte | Deposito |
| Saúde | Freelance |
| Educação | |
| Lazer | |

O endpoint de depósito registra a movimentação na categoria `Deposito`. Novas categorias só podem ser criadas por um [administrador](#-primeiro-administrador).

## ⚠️ Limitações conhecidas

- Apagar uma conta apaga também todas as transações dela.
- O token JWT expira em 10 minutos e não há renovação (refresh token): é preciso fazer login de novo.
- O primeiro administrador só pode ser criado diretamente no banco (veja [Primeiro administrador](#-primeiro-administrador)).
- Ainda não há testes automatizados além de `contextLoads`.

## 🗺️ Roadmap

- [x] Autenticação JWT com perfis
- [x] CRUD de contas e transações com saldo consistente
- [x] Filtros por conta, categoria e período
- [x] Cache com Redis
- [x] Documentação Swagger/OpenAPI
- [x] Docker Compose
- [ ] Testes de integração (Testcontainers)
- [ ] Editar e excluir categorias
- [ ] Relatórios (resumo mensal e gastos por categoria)
- [ ] Transferência entre contas
- [ ] Refresh token
- [ ] Pipeline de CI (GitHub Actions)

---

<div align="center">

Feito por [Jmarceloapolinario](https://github.com/Jmarceloapolinario) · Se o projeto ajudou, deixe uma ⭐

</div>
