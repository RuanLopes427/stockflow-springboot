# StockFlow

API REST de controle de estoque para uma pequena distribuidora. Para cada produto, responde: **quanto tem**, **quanto custou**, **de onde veio**, **para onde foi** e **quando precisa repor**.

> 🚧 **Em desenvolvimento.** Projeto pessoal de estudo de Spring Boot, construído em fases. Veja o [roadmap](#roadmap).

## Sobre o projeto

A ideia central é tratar o estoque como um **livro-razão**:

- O saldo de um produto **nunca é editado diretamente**. Toda alteração gera uma movimentação **imutável** (entrada ou saída).
- Movimentação errada não se apaga: **estorna-se**, gerando um movimento contrário. Assim, sempre existe trilha de auditoria.
- O **custo médio ponderado** é recalculado a cada entrada.
- Pedidos de compra seguem uma máquina de estados (`DRAFT → PLACED → RECEIVED`), e o recebimento é **tudo ou nada**.

## Stack

| | |
|---|---|
| Linguagem | Java 25 |
| Framework | Spring Boot 4.1 (Web MVC, Data JPA, Validation) |
| Banco | PostgreSQL 18 (via Docker Compose) |
| Migrations | Flyway |
| Testes | JUnit 5, Mockito, AssertJ, MockMvc, H2 em memória |
| Documentação da API | springdoc-openapi (Swagger UI) |
| Build | Maven (wrapper incluído) |

## Pré-requisitos

- [JDK 25](https://adoptium.net/)
- [Docker Desktop](https://www.docker.com/products/docker-desktop/) (inclui o Docker Compose)

Não é preciso instalar o Maven: o projeto usa o wrapper `./mvnw`.

## Como rodar

**1. Clone o repositório**

```bash
git clone https://github.com/RuanLopes427/stockflow-springboot.git
cd stockflow-springboot
```

**2. Crie o arquivo `.env`** a partir do exemplo e preencha os valores:

```bash
cp .env.example .env
```

```properties
POSTGRES_DB=stockflow
POSTGRES_USER=postgres
POSTGRES_PASSWORD=defina-uma-senha
```

O `.env` é lido pelo **Docker Compose** (para criar o banco) e pela **aplicação** no perfil `dev`. Ele está no `.gitignore` e nunca vai para o repositório.

**3. Suba o banco**

```bash
docker compose up -d
```

**4. Rode a aplicação** (o perfil `dev` é o padrão)

```bash
./mvnw spring-boot:run
```

A API sobe em `http://localhost:8080`. No `cmd` do Windows, use `mvnw` no lugar de `./mvnw`.

> ⚠️ **PostgreSQL instalado na máquina?** Se já existir um PostgreSQL local usando a porta `5432`, pare o serviço antes de subir o container. Caso contrário, a aplicação pode se conectar ao banco errado sem nenhum aviso.

## Testes

```bash
./mvnw test
```

Os testes usam o perfil `test`: H2 em memória em modo de compatibilidade com o PostgreSQL. **Não precisam do Docker.**

## Perfis

| Perfil | Banco | De onde vem a configuração |
|---|---|---|
| `dev` (padrão) | PostgreSQL no Docker | arquivo `.env` |
| `test` | H2 em memória | `src/test/resources/application-test.properties`, ativado com `@ActiveProfiles("test")` |
| `prod` | PostgreSQL | variáveis de ambiente `DB_URL`, `DB_USER` e `DB_PASSWORD` |

Para rodar em produção:

```bash
./mvnw clean package
java -jar target/stockflow-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Banco de dados e migrations

- O schema é gerenciado pelo **Flyway**, em `src/main/resources/db/migration`.
- O Hibernate roda com `ddl-auto=validate`: ele **não cria nada**, só confere se as entidades batem com as tabelas. Se houver divergência, a aplicação não sobe.
- **Migration já aplicada nunca é editada.** Toda mudança de schema vira uma nova migration (`V2__...`, `V3__...`).

| Versão | Descrição |
|---|---|
| V1 | Tabela `categories` |
| V2 | Tabela `suppliers` |
| V3 | Tabela `products` |

Comandos úteis do Docker:

```bash
docker compose ps                                            # status do container
docker compose logs -f postgres                              # logs do banco
docker compose exec postgres psql -U postgres -d stockflow   # abre o psql
docker compose down                                          # para o container (mantém os dados)
docker compose down -v                                       # para e APAGA os dados (volume)
```

## Estrutura do projeto

Organização **por funcionalidade**: tudo o que é de "categoria" fica junto (entidade, repositório, serviço, controller e DTOs).

```
src/main/java/com/ruanlopes/stockflow
├── common      # exceções e tratamento global de erros        (fase 1)
├── category    # categorias                                   (fase 1)
├── supplier    # fornecedores                                 (fase 1)
├── product     # produtos                                     (fase 2)
├── stock       # movimentações de estoque                     (fase 3)
├── purchase    # pedidos de compra                            (fase 4)
└── report      # relatórios                                   (fase 5)
```

## Endpoints

Com a aplicação rodando, a documentação interativa (Swagger UI) fica em `http://localhost:8080/swagger-ui.html`.

### Categorias

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `GET` | `/api/categories` | Lista paginada | 200 | — |
| `GET` | `/api/categories/{id}` | Busca por id | 200 | 404 |
| `POST` | `/api/categories` | Cria uma categoria | 201 + `Location` | 400, 409 |
| `PUT` | `/api/categories/{id}` | Renomeia uma categoria | 200 | 400, 404, 409 |
| `DELETE` | `/api/categories/{id}` | Exclui uma categoria | 204 | 404 |

Corpo do `POST` e do `PUT`:

```json
{ "name": "Bebidas" }
```

### Fornecedores

| Método | Rota | Descrição | Sucesso | Erros |
|---|---|---|---|---|
| `GET` | `/api/suppliers` | Lista paginada | 200 | — |
| `GET` | `/api/suppliers/{id}` | Busca por id | 200 | 404 |
| `POST` | `/api/suppliers` | Cadastra um fornecedor | 201 + `Location` | 400, 409 |
| `PUT` | `/api/suppliers/{id}` | Atualiza nome, email e telefone | 200 | 400, 404 |
| `PATCH` | `/api/suppliers/{id}/deactivate` | Desativa | 204 | 404 |
| `PATCH` | `/api/suppliers/{id}/activate` | Reativa | 204 | 404 |

Corpo do `POST` (`email` e `phone` são opcionais):

```json
{ "name": "Distribuidora Exemplo", "cnpj": "11222333000181", "email": "contato@example.com", "phone": "1133334444" }
```

O `PUT` recebe os mesmos campos, **menos o `cnpj`**, e substitui todos eles: um campo opcional não enviado fica `null`.

### Paginação

As listagens aceitam `page` (começa em 0), `size` e `sort`. Exemplo: `GET /api/categories?page=0&size=10&sort=name,asc`.

```json
{
  "content": [ { "id": 1, "name": "Bebidas" } ],
  "page": { "size": 10, "number": 0, "totalElements": 1, "totalPages": 1 }
}
```

### Formato dos erros

Os erros tratados pela API seguem o padrão [`ProblemDetail` (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457):

```json
{
  "title": "Conflict error",
  "status": 409,
  "detail": "Category name already exists in database",
  "instance": "/api/categories",
  "code": "DUPLICATE_RESOURCE"
}
```

O `title` e o `detail` são textos para pessoas e podem mudar. O **`code`** é um identificador **estável**, feito para o cliente tratar o erro no próprio código:

| `code` | Status | Quando |
|---|---|---|
| `VALIDATION_ERROR` | 400 | O corpo da requisição tem campos inválidos |
| `RESOURCE_NOT_FOUND` | 404 | O id informado não existe |
| `DUPLICATE_RESOURCE` | 409 | O valor já está cadastrado (ex.: nome de categoria, CNPJ) |
| `MALFORMED_REQUEST` | 400 | O corpo não pôde ser lido: JSON quebrado, corpo vazio ou campo desconhecido |

O `VALIDATION_ERROR` traz também a lista `errors`, com um item por problema encontrado:

```json
"errors": [
  { "field": "name", "message": "size must be between 2 and 60" }
]
```

Campos desconhecidos no corpo da requisição são rejeitados (`MALFORMED_REQUEST`), em vez de ignorados.

## Regras de negócio

### Categoria

- **RN-01:** o nome é obrigatório, tem de 2 a 60 caracteres, não pode começar nem terminar com espaço e é **único sem diferenciar maiúsculas de minúsculas** ("Bebidas" e "BEBIDAS" são o mesmo nome). Nome duplicado → 409.

### Fornecedor

- **RN-03:** o CNPJ é obrigatório, precisa ter dígitos verificadores válidos (inválido → 400) e é único (duplicado → 409). Aceita o formato numérico e o alfanumérico, com ou sem máscara, e é sempre gravado sem máscara e em maiúsculas.
- **RN-04:** fornecedor não é excluído, é **desativado** (e pode ser reativado). Por isso, não existe `DELETE`.

As demais regras entram conforme cada fase for concluída.

## Roadmap

- [x] **Fase 0 — Setup:** Docker Compose, perfis `dev`/`test`/`prod`, Flyway
- [x] **Fase 1 — Categorias e fornecedores:** DTOs, Bean Validation, `ProblemDetail`, paginação
- [ ] **Fase 2 — Produtos:** modelo de domínio rico, soft delete, lock otimista
- [ ] **Fase 3 — Movimentações de estoque:** custo médio, estorno, concorrência
- [ ] **Fase 4 — Pedidos de compra:** máquina de estados, transação "tudo ou nada"
- [ ] **Fase 5 — Relatórios e documentação:** consultas agregadas, Swagger UI, cobertura de testes
- [ ] **Fase 6 — Próximo nível:** Spring Security + JWT, Testcontainers, CI com GitHub Actions

## Decisões técnicas

- **Flyway + `validate` em vez de `ddl-auto=update`.** O schema fica versionado e revisável. Se uma entidade não bater com a tabela, a aplicação falha na inicialização, e não em produção na primeira consulta.
- **Um único `.env` para o Docker Compose e o Spring** (`spring.config.import=file:.env[.properties]`). A senha fica fora do Git e não é repetida em dois lugares.
- **`open-in-view=false`.** Não há sessão do Hibernate aberta durante a renderização da resposta. A conversão para DTO acontece dentro da transação do service, o que evita consultas escondidas (N+1) no controller.
- **H2 ≠ PostgreSQL.** Mesmo em `MODE=PostgreSQL`, o H2 não aceita índice com função (`LOWER(name)`). Por isso, a unicidade de nomes sem diferenciar maiúsculas/minúsculas fica na camada de serviço, com `UNIQUE(name)` no banco como rede de segurança. Testes com Testcontainers contra o PostgreSQL real estão no roadmap.
- **DTOs em vez de entidades na API.** A entrada (`CategoryRequest`) não tem `id`, então o cliente não consegue escolher nem sobrescrever campos que não deveria. A saída (`CategoryResponse`) é montada dentro da transação.
- **Erros no formato `ProblemDetail`.** É o padrão nativo do Spring (RFC 9457): os erros tratados pela API têm o mesmo formato em todos os endpoints. As mensagens nunca expõem detalhes internos (pacotes, classes, SQL). O campo extra `code` permite ao cliente identificar o erro sem depender do texto da mensagem.
- **Paginação serializada via DTO** (`spring.data.web.pageable.serialization-mode=via-dto`). O JSON padrão do `PageImpl` não é um contrato estável entre versões do Spring Data. O modo DTO devolve só `content` + `page`.
- **Nome com espaço nas pontas é rejeitado, e não corrigido.** Assim, "Bebidas " não vira uma duplicata disfarçada de "Bebidas", e o cliente sabe exatamente o que foi gravado.
- **CNPJ imutável.** Ele identifica a empresa, então não existe no DTO de atualização (`SupplierUpdateRequest`).
- **CNPJ padronizado antes da validação.** O construtor do `SupplierCreateRequest` remove a máscara e converte para maiúsculas. Assim, `11.222.333/0001-81` e `11222333000181` viram o mesmo valor, e o `UNIQUE` do banco pega a duplicata.
- **Campos desconhecidos são rejeitados** (`spring.jackson.deserialization.fail-on-unknown-properties=true`). O padrão do Spring Boot é ignorá-los. Com isso, um erro de digitação do cliente (`emial`) vira 400, e não um dado perdido em silêncio.

## Autor

**Ruan Lopes** · [GitHub](https://github.com/RuanLopes427)
