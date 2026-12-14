# ADR-0001: Adoção da Arquitetura Hexagonal (Ports and Adapters) com Isolamento de Domínio

**Status:** Accepted

## Contexto

O ecossistema financeiro do CommuniTracker envolve regras de negócio críticas e altamente específicas de bancos comunitários, tais como proibição de juros sobre microcrédito e validações de elegibilidade comunitária. Em aplicações desenvolvidas no modelo tradicional em camadas acopladas (Spring MVC clássico de `Controller -> Service -> Repository JPA`), anotações de framework (`@RestController`, `@Entity`, `@Transactional`) frequentemente vazam para o modelo de domínio, gerando alto acoplamento tecnológico e dificultando testes unitários rápidos e determinísticos.

### Alternativas Consideradas

1. **Padrão MVC Tradicional:** Rápido de prototipar, porém acopla a camada de serviço aos detalhes de persistência e apresentação, ferindo a separação de responsabilidades.
2. **Arquitetura em Camadas Estrita (Layered Architecture):** Organiza o código, mas permite que a camada de aplicação dependa diretamente de interfaces que conhecem o banco de dados.
3. **Arquitetura Hexagonal (Ports and Adapters):** Isola o núcleo (domínio e casos de uso) através de portas primárias (entrada) e secundárias (saída), invertendo as dependências.

## Decisão

Adotar formalmente a **Arquitetura Hexagonal (Ports and Adapters)** no núcleo do CommuniTracker. Todas as regras de negócio e casos de uso residem no hexágono central e dependem apenas de contratos neutros em Java puro (`Records` e `Interfaces`). Detalhes externos (HTTP REST, Spring Web, drivers de persistência) são tratados estritamente como Adaptadores (_Driving Adapters_ e _Driven Adapters_) posicionados nas bordas do sistema.

## Consequências

- **Benefícios:** Blindagem completa do domínio contra frameworks e bibliotecas externas; testabilidade máxima em microssegundos com mocks puros sem subir o contexto Spring ou banco de dados; flexibilidade para substituir tecnologias externas (ex.: migrar persistência de memória para PostgreSQL) sem alterar regras de negócio.
- **Custos e Limitações:** Maior quantidade inicial de arquivos, classes e interfaces (Input Ports, Output Ports, Commands, DTOs e Adaptadores) e necessidade de mapeamento explícito entre camadas.
- **Riscos e Impactos Futuros:** Exige disciplina contínua para evitar atalhos que violem o isolamento do hexágono.
