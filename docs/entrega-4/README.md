# Entrega 4 — Documentação Arquitetural (Modelo C4 e ADRs)

- **Disciplina:** Princípios e Padrões de Arquitetura — Profa. Beatriz da Costa (IFRS)
- **Aluno:** Jaaziel Pinto Machado (Matrícula: 20240018766)
- **Branch da Entrega:** `entrega/04-documentacao`
- **Referência no SIGAA:** Entrega 3 — Documentação (Modelo C4 e ADRs)

---

## 1. Visão Arquitetural do Sistema

### 1.1. Escopo do Banco Comunitário
O **CommuniTracker** é uma solução de software orientada a serviços financeiros comunitários, concebida para atuar como a infraestrutura transacional de um Banco Comunitário de Desenvolvimento (BCD). Sua finalidade primordial é promover a circulação de riqueza e o estímulo ao comércio e à produção em territórios periféricos e de baixa renda, viabilizando abertura de contas correntes comunitárias, movimentações rastreáveis baseadas no método contábil de partidas dobradas e concessão de microcrédito produtivo solidário com taxa de juros travada em **0.0%**.

### 1.2. Principais Stakeholders
- **Cliente da Comunidade:** Morador da localidade atendida, titular de conta corrente comunitária para recebimento de auxílios, compras no comércio local, pagamento de serviços essenciais e contratação de microcrédito solidário.
- **Comerciante Local:** Empreendedor ou cooperado que utiliza a plataforma para giro de caixa, liquidação de vendas na moeda social/comunitária e solicitação de crédito produtivo coletivo.
- **Gerente de Conta:** Agente operacional responsável pela análise cadastral, deferimento de solicitações de crédito e acompanhamento da saúde financeira dos tomadores.
- **Administrador / Auditor:** Entidade de governança encarregada de extrair balancetes, auditar a integridade do livro-razão e publicar relatórios periódicos de prestação de contas à comunidade.
- **Instituto Federal do Rio Grande do Sul (IFRS):** Avaliador acadêmico institucional que acompanha a aderência do projeto aos padrões arquiteturais de software.

### 1.3. Restrições Relevantes
- **Restrição Regulatória e de Negócio:** O motor de crédito solidário possui taxa de juros estritamente fixada em `0.0%`.
- **Restrição de Integridade Financeira (Imutabilidade):** É vedada a exclusão física (`DELETE`) de registros contábeis; correções ocorrem exclusivamente por lançamentos de estorno e compensação.
- **Restrição de Infraestrutura e Dispositivos:** O público-alvo opera em dispositivos móveis modestos e conexões instáveis, exigindo payloads leves, paginação obrigatória e contratos REST previsíveis.
- **Restrição de Escopo Acadêmico:** Desenvolvimento individual com entregas incrementais isoladas em branches.

### 1.4. Principais Decisões Já Adotadas
- **Arquitetura Hexagonal (Ports and Adapters):** Núcleo (domínio e casos de uso) isolado de frameworks de entrega e mecanismos de persistência.
- **Java 21 e Spring Boot 4.x:** Uso de `Records` imutáveis e `Sealed Interfaces` para o `Result Pattern`.
- **Lightweight CQRS nas Interfaces:** Segregação explícita entre contratos de leitura (`Queries`) e contratos de escrita (`Repository`).
- **Resource-Oriented Controllers:** Controladores REST segregados por rota (`AccountsController`, `AccountDetailController`, `SolidarityCreditController`).
- **Persistência Provisória em Memória:** DataStores thread-safe em memória para validação rápida das regras de negócio antes da migração para PostgreSQL.

---

## 2. Documentação Arquitetural no Modelo C4

### 2.1. Diagrama de Contexto — C4 Nível 1
Estabelece a fronteira externa do Banco Comunitário CommuniTracker, seus atores humanos e os sistemas externos (Sistema de Repasses Governamentais, Serviço de Notificações e Sistema Financeiro Nacional / Bacen).

![Diagrama de Contexto - C4 Nível 1](./diagramas/c4-nivel1-contexto.png)

### 2.2. Diagrama de Contêineres — C4 Nível 2
Expande a fronteira do CommuniTracker evidenciando os principais contêineres:
- **Aplicativo Mobile (Flutter / Dart):** Interface para clientes e comerciantes.
- **Portal Web Administrativo (React / Next.js / TypeScript):** Interface de gestão para gerentes e auditores.
- **API Backend Core (Java 21 / Spring Boot 4.x):** Núcleo computacional REST, casos de uso e regras de domínio.
- **Banco de Dados Relacional (PostgreSQL / DataStore em Memória):** Armazenamento transacional de contas, livro-razão e solicitações de crédito.
- **Mensageria / Event Broker (RabbitMQ / Message Bus):** Enfileiramento assíncrono de eventos de domínio e despacho de notificações.

![Diagrama de Contêineres - C4 Nível 2](./diagramas/c4-nivel2-conteineres.png)

### 2.3. Diagrama de Componentes — C4 Nível 3
Detalha os componentes internos do contêiner **API Backend Core**:
- **Driving Adapters:** `AccountsController` (`/accounts`), `AccountDetailController` (`/accounts/{id}`), `SolidarityCreditController` (`/credit/solidarity`).
- **Input Ports:** `CreateSolidarityCreditApplication`.
- **Use Cases:** `CreateAccountUseCase`, `ListAccountsUseCase`, `GetAccountUseCase`, `CreateSolidarityCreditUseCase`.
- **Domain:** `Account`, `SolidarityEnterprise`, `CreditRequest`, `CreditRequestStatus`, `Result`.
- **Output Ports:** `AccountRepository`, `AccountQueries`, `CreditRequestRepository`.
- **Driven Adapters & Fontes de Dados:** `AccountRepositoryMock`, `AccountQueriesMock`, `CreditRequestRepositoryImpl`, `AccountDataStore`, `CreditRequestDataStore`.

![Diagrama de Componentes - C4 Nível 3](./diagramas/c4-nivel3-componentes.png)

---

## 3. Architecture Decision Records (ADRs)

| ADR | Título | Status |
|---|---|---|
| [ADR-0001](./adrs/adr-0001-arquitetura-hexagonal.md) | Adoção da Arquitetura Hexagonal (Ports and Adapters) com Isolamento de Domínio | Accepted |
| [ADR-0002](./adrs/adr-0002-imutabilidade-livro-razao-juros-zero.md) | Imutabilidade do Livro-Razão e Motor de Partidas Dobradas com Taxa Zero no Crédito Solidário | Accepted |
| [ADR-0003](./adrs/adr-0003-lightweight-cqrs.md) | Segregação de Responsabilidades nas Portas com CQRS Leve (Lightweight CQRS) | Accepted |
| [ADR-0004](./adrs/adr-0004-persistencia-memoria-migracao-postgresql.md) | Estratégia de Persistência Provisória em Memória e Migração Planejada para PostgreSQL com Garantias ACID | Accepted |
