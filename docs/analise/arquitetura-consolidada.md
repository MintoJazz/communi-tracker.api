# CommuniTracker — Arquitetura consolidada (fonte única para a apresentação)

Consolida as Entregas 1 a 4 e o código atual (branch `entrega/05-evolucao`). Quando algo difere entre entrega e código, vale o código.

## 1. Visão
API de um **Banco Comunitário** (economia solidária, territórios de baixa renda): contas, movimentações rastreáveis e **crédito solidário sem juros**. Objetivo arquitetural: integridade e rastreabilidade das finanças, regras de negócio blindadas contra frameworks e banco.

- **Usuários**: Cliente da comunidade, Comerciante local, Gerente de conta, Administrador/Auditor.
- **Stakeholders**: moradores de baixa renda, empreendedores que dependem do crédito, IFRS (avaliador).
- **Clientes futuros**: app mobile (Flutter), portal web administrativo (React/Next.js).

## 2. ASRs, atributos e cenários (Entrega 1)
| ASR | Situação no código |
|---|---|
| Imutabilidade do livro-razão (sem DELETE; estorno) | Respeitado no schema (sem DELETE); livro-razão/partidas dobradas **não implementado** |
| Juros travados em 0% no crédito solidário | Implementado no caso de uso e no `CHECK` do banco |
| Payload leve, paginação em extratos | **Não implementado** (extrato inexistente) |

Atributos: Confiabilidade (integridade), Desempenho (relatórios), Segurança (controle de acesso).
Cenários: (1) falha no meio da transação → rollback, saldos 100% corretos; (2) relatório semanal < 2 s; (3) ID de conta de terceiro → 403 em < 200 ms (**agora com PoC JWT**).

## 3. Organização arquitetural
- **Arquitetura Hexagonal** no núcleo (ADR-0001), com **camadas** em pacotes, **CQRS leve** (ADR-0003) e **controllers orientados a recurso** (um por rota).
- **Result Pattern** (sealed interface) em vez de exceções de fluxo; **Records** imutáveis.
- Fluxo: Cliente → Controller (driving adapter) → Porta de entrada/Use Case → Domínio → Porta de saída → Adapter de persistência → Banco.

### Pacotes e responsabilidades
| Pacote | Papel | Exemplos |
|---|---|---|
| `controller` | Driving adapters HTTP; traduz HTTP ⇄ Command/Result | `AccountsController` (`/accounts`), `AccountDetailController` (`/accounts/{id}`), `SolidarityCreditController` (`/credit/solidarity`), `HealthController` |
| `security` | Borda de segurança (JWT) | `SecurityConfig`, `RequesterResolver`, `DevTokenController` (perfil dev) |
| `interfaces` | Portas (entrada e saída) | `CreateSolidarityCreditApplication`, `CreditRequestRepository`, `AccountQueries`, `AccountRepository` |
| `usecase` | Casos de uso/regras de aplicação | `CreateSolidarityCreditUseCase`, `CreateAccountUseCase`, `GetAccountUseCase`, `ListAccountsUseCase` |
| `domain` | Entidades imutáveis | `Account`, `CreditRequest`, `SolidarityEnterprise`, `CreditRequestStatus` |
| `core` | Tipos transversais neutros | `Result`, `Requester` |
| `repository` | Driven adapters + fontes de dados | `CreditRequestJpaAdapter` (+Entity, JpaRepository), `CreditRequestRepositoryImpl` (memória), `AccountRepositoryMock`/`AccountQueriesMock` + `AccountDataStore` |

Regra de dependência: tudo aponta para dentro; `domain`, `usecase`, `interfaces`, `core` **não importam** JPA, Spring Data nem Spring Security (verificado por `grep`).

### Funcionalidades implementadas
`GET /health`, `GET /accounts`, `GET /accounts/{id}`, `POST /accounts`, `POST /credit/solidarity`.
Regras do crédito solidário: juros 0%; valor entre R$ 100 e R$ 10.000; prazo 1-24 meses; dados do empreendimento e finalidade obrigatórios; status inicial `UNDER_ANALYSIS`.

## 4. ADRs e trade-offs
| ADR | Decisão | Benefício | Custo |
|---|---|---|---|
| 0001 | Hexagonal com isolamento do domínio (alternativas: MVC, camadas estritas) | Testabilidade, troca de tecnologia sem tocar o núcleo | Mais classes/interfaces e mapeamentos |
| 0002 | Livro-razão imutável, partidas dobradas, juros 0% | Rastreabilidade e confiança | Correção só por estorno; mais complexidade de consulta (decisão de projeto, ainda não implementada no código) |
| 0003 | CQRS leve nas portas (leitura vs escrita) | ISP, evita mutação acidental; caminho para réplicas de leitura | Interfaces duplicadas |
| 0004 | Persistência provisória em memória, migração planejada para PostgreSQL | Velocidade de desenvolvimento e testes | Dados voláteis, sem concorrência real |
| 0005 (nova) | Migrar o crédito solidário para PostgreSQL + Flyway, mantendo o adapter em memória por perfil | Persistência real e constraints no banco, núcleo intacto (prova do ADR-0001) | Infra (Docker/Postgres), mapeamento entidade⇄domínio, dois adapters |

Texto completo do ADR-0005: `adr-0005-postgresql.md`.

## 5. Tecnologias
Java 21 (records, sealed interfaces, pattern matching), Spring Boot 4.1.1 (Web MVC, Data JPA, Security/OAuth2 Resource Server), PostgreSQL 16 + Flyway, H2 (testes), JUnit 5 + Mockito + Spring Test, Gradle, Docker Compose.

## 6. Testes
50 testes automatizados passando (`./gradlew test`): use cases, controllers (`@WebMvcTest` com segurança), adapters em memória e JPA (migration real em H2), contexto Spring.

## 7. Mapa aula → decisão
| Aula | Conceito | Onde aparece |
|---|---|---|
| 1/3 (visão, ASRs) | Drivers, requisitos | Entrega 1 |
| 4 | Atributos e táticas (ISO 25010) | Cenários; segurança, testabilidade |
| 5 | Camadas, cliente-servidor | Entrega 2, pacotes |
| 6 | MVC/apresentação | Alternativa descartada no ADR-0001; controllers por recurso |
| 7 | Hexagonal | Crédito solidário, ADR-0001 |
| Clean/Onion | Regra de dependência | Dependências para dentro |
| C4/ADR | Documentação arquitetural | Entrega 4 |
| 10 | Monólito modular vs microsserviços | Monólito modular, microsserviços adiados |
| 14 | SOA, event-driven, API Gateway | RabbitMQ, gateway/rate limiting (evolução) |

## 8. Diagramas disponíveis (`diagramas/`)
- `entrega1-esboco-organizacao.png`: esboço inicial das camadas.
- `entrega2-arquitetura-proposta.png`: proposta (hexagonal + camadas + abertura de conta).
- `entrega3-hexagonal-credito-solidario.png`: hexágono do crédito solidário (7 elementos).
- `entrega4-c4-nivel1-contexto.png`, `entrega4-c4-nivel2-conteineres.png`, `entrega4-c4-nivel3-componentes.png`: C4.
- `hexagonal-postgresql.md`: diagrama atualizado (Mermaid) com PostgreSQL, perfil memory e segurança.
