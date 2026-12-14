# ADR-0004: Estratégia de Persistência Provisória em Memória e Migração Planejada para PostgreSQL com Garantias ACID

**Status:** Accepted

## Contexto

No início do ciclo de vida do CommuniTracker, priorizou-se o refinamento das regras de negócio do banco comunitário (motor de crédito, validações territoriais e partidas dobradas). O acoplamento imediato a um banco relacional físico (PostgreSQL) com ORM e migrações poderia introduzir atrasos de infraestrutura e lentidão na suíte de testes, risco explicitamente registrado na Tabela de Riscos da Entrega 1.

### Alternativas Consideradas

1. **Conexão Direta Obrigatória ao PostgreSQL desde a Entrega 1:** Maior realismo imediato, mas exige setup de infraestrutura precoce e torna os testes dependentes de instâncias/containers ativos.
2. **Persistência Provisória em Memória Desacoplada por Interfaces:** Isola a persistência atrás das Portas Secundárias (_In-Memory DataStores_), permitindo avançar na camada de negócio sem fricção enquanto a modelagem relacional é planejada.

## Decisão

Utilizar estruturas `DataStore` compartilhadas e sincronizadas em memória (`AccountDataStore` e `CreditRequestDataStore`) como _Driven Adapters_ provisórios, planejando a migração definitiva para **PostgreSQL com garantias ACID** nas etapas seguintes. Graças à Arquitetura Hexagonal (ADR-0001), os casos de uso dependem apenas das portas `AccountRepository` e `CreditRequestRepository`; ao ativar o PostgreSQL, bastará adicionar um novo adaptador (ex.: `CreditRequestJpaAdapter`) sem alterar o núcleo.

## Consequências

- **Benefícios:** Alta velocidade de desenvolvimento e execução da suíte de testes (< 10s); ausência de bloqueios de ambiente; validação completa das regras de negócio antes da cristalização do schema SQL.
- **Custos e Limitações:** Volatilidade dos dados ao reiniciar a aplicação e ausência temporária de controle de concorrência distribuído.
- **Riscos e Impactos Futuros:** Exigirá escrita de schemas DDL com constraints estritas (`CHECK`, chaves estrangeiras) e controle transacional (`@Transactional`) na migração definitiva para PostgreSQL.
