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

Nenhum endpoint implementado ainda. Esta seção cresce a cada fase concluída.

## Regras de negócio

As regras implementadas serão listadas aqui conforme cada fase for concluída.

## Roadmap

- [x] **Fase 0 — Setup:** Docker Compose, perfis `dev`/`test`/`prod`, Flyway
- [ ] **Fase 1 — Categorias e fornecedores:** DTOs, Bean Validation, `ProblemDetail`, paginação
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

## Autor

**Ruan Lopes** · [GitHub](https://github.com/RuanLopes427)
