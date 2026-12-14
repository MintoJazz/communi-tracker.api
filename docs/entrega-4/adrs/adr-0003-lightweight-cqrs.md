# ADR-0003: Segregação de Responsabilidades nas Portas com CQRS Leve (Lightweight CQRS)

**Status:** Accepted

## Contexto

Em arquiteturas bancárias, padrões de leitura (consultas de saldo, extratos e relatórios de auditoria) têm características operacionais distintas dos padrões de escrita (abertura de contas, transferências e solicitações de crédito). Uma interface única genérica de repositório (como `CrudRepository` ou `JpaRepository`) viola o Princípio da Segregação de Interfaces (ISP), expondo métodos de mutação a casos de uso de leitura.

### Alternativas Consideradas

1. **Interface Repositório Unificada (Repository Clássico):** Menos arquivos, mas gera acoplamento excessivo e dificulta otimizações independentes.
2. **CQRS Completo com Bancos Separados e Event Sourcing:** Complexidade desnecessária para o estágio atual da aplicação.
3. **Lightweight CQRS (Segregação em Nível de Interfaces de Porta):** Mantém a mesma base de dados, separando formalmente as portas secundárias em contratos de leitura (`Queries`) e de escrita (`Repository`).

## Decisão

Adotar o padrão **Lightweight CQRS**, segregando as portas de saída em interfaces independentes:

- **Contratos de Leitura** (ex.: `AccountQueries`): declaram apenas consultas puras (`findAll`, `findById`) consumidas por `ListAccountsUseCase` e `GetAccountUseCase`.
- **Contratos de Escrita** (ex.: `AccountRepository`, `CreditRequestRepository`): declaram métodos de persistência (`save`) consumidos exclusivamente por casos de uso de mutação.

## Consequências

- **Benefícios:** Aplicação estrita do ISP e do Princípio da Menor Exposição; prevenção de mutações acidentais em fluxos de consulta; caminho limpo para futuras otimizações (ex.: réplicas de leitura ou views materializadas).
- **Custos e Limitações:** Maior número de interfaces e adaptadores distintos (`AccountQueriesMock` e `AccountRepositoryMock`).
- **Riscos e Impactos Futuros:** Baixo risco arquitetural, com evolução direta para segregação física de banco caso o volume justifique.
