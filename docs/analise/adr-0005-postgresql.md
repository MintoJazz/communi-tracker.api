# ADR-0005 — Persistir o crédito solidário em PostgreSQL com Flyway, mantendo o adapter em memória por perfil

**Status:** Accepted (complementa o ADR-0004, cuja migração prevista foi executada para o crédito solidário)

## Contexto
O ADR-0004 adiou o banco real para validar regras de negócio primeiro. O enunciado da atividade de Arquitetura Hexagonal exigia que a persistência utilizasse um banco de dados, e a Entrega 3 usou DataStore em memória; era uma lacuna. A fase final precisa provar na prática a promessa do ADR-0001: trocar infraestrutura sem alterar o núcleo. Forças: ASR de imutabilidade e de juros 0% (convém reforçar no banco), testes rápidos, ambiente local simples.

Alternativas: (a) manter memória (volátil, não atende ao enunciado); (b) JPA com `ddl-auto=update` (schema implícito, sem controle/versionamento); (c) JDBC puro (mais código, sem ganho aqui); (d) PostgreSQL + JPA + Flyway (escolhida).

## Decisão
Criar o `CreditRequestJpaAdapter` como novo *driven adapter* da porta `CreditRequestRepository`, com entidade JPA própria (`CreditRequestEntity`) separada do record de domínio. O schema é versionado por **Flyway** (`V1__create_credit_requests.sql`) e o Hibernate só valida (`ddl-auto=validate`). Regras críticas também viram `CHECK` no banco (juros = 0, valor 100-10.000, prazo 1-24, status válido). O adapter em memória continua disponível pelo perfil `memory`. Testes rodam a migration real em H2 modo PostgreSQL.

## Consequências
**Benefícios**: persistência real e durável; núcleo (`domain`, `usecase`, `interfaces`) sem nenhuma alteração; defesa em profundidade (violação de regra é barrada mesmo contornando o domínio, coberto por teste); schema versionado e reproduzível; sem `DELETE` na tabela, coerente com o ADR-0002.

**Custos**: PostgreSQL via Docker na máquina; duplicação de modelo (record e entidade) e mapeamento manual; dois adapters para manter; H2 em modo PostgreSQL não é idêntico ao Postgres (SQL mantido padrão para reduzir divergência).

**Riscos/limitações**: `Account` ainda usa adapters em memória (próximo passo); sem controle de concorrência explícito (versão/lock otimista) nem `@Transactional` de múltiplas tabelas, necessários quando o livro-razão e as partidas dobradas existirem; integração real com Postgres não é testada automaticamente (Testcontainers seria a evolução).
