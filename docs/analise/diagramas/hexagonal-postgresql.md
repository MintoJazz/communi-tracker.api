# Hexágono do crédito solidário após a Entrega 5 (Mermaid)

```mermaid
flowchart LR
    C[Cliente / App] -->|HTTPS + JWT| SEC[SecurityConfig<br/>valida JWT]
    SEC --> CTRL["SolidarityCreditController<br/>(Driving Adapter)"]
    subgraph Hexagono [Núcleo da aplicação]
        IP["CreateSolidarityCreditApplication<br/>(Input Port)"]
        UC[CreateSolidarityCreditUseCase]
        DOM["Domain<br/>CreditRequest, SolidarityEnterprise"]
        OP["CreditRequestRepository<br/>(Output Port)"]
        IP --> UC --> DOM
        UC --> OP
    end
    CTRL --> IP
    OP -.implementa.-> JPA["CreditRequestJpaAdapter<br/>(Driven Adapter, padrão)"]
    OP -.implementa.-> MEM["CreditRequestRepositoryImpl<br/>(perfil memory)"]
    JPA --> PG[(PostgreSQL<br/>Flyway V1)]
    MEM --> DS[(CreditRequestDataStore<br/>memória)]
```

Leitura: setas sólidas = chamadas; tracejadas = quem implementa a porta de saída. O perfil Spring decide qual adapter existe, sem mudar nada dentro do hexágono.
