# Entrega 5 — Parte 2: Evolução tecnológica da arquitetura

> Insumo bruto para o Cowork. Para cada tecnologia: **problema**, **onde entra**, **módulos/serviços impactados**, **por que faz sentido para o Banco Comunitário**, **custos/trade-offs**.
> Base: C4 da Entrega 4 (containers: App Mobile, Portal Web, API Backend, PostgreSQL, RabbitMQ; externos: repasses governamentais, notificações, Bacen), ASRs e cenários da Entrega 1, aulas 4, 10 e 14.

## Já realizado nesta fase (não conta como "evolução futura")
- **PostgreSQL + Flyway** substituindo o DataStore em memória, atrás da mesma porta `CreditRequestRepository`. Ver ADR-0005 e `docs/analise/limitacoes-e-aprendizados.md`.
- **JWT/Spring Security** como prova de conceito (ver `seguranca.md`).

Tecnologias propostas (4): **Keycloak**, **RabbitMQ**, **OpenTelemetry + Prometheus/Grafana**, **Redis**.

---

## 1. Keycloak (provedor de identidade OAuth 2.0 / OIDC)

- **Problema**: hoje a API só valida tokens; falta quem os emita, gerencie usuários, senhas, perfis, recuperação de acesso e login único. Fazer isso dentro da API misturaria identidade com regras bancárias.
- **Onde entra**: novo container externo à API no C4 nível 2. App Mobile e Portal Web autenticam no Keycloak (fluxo Authorization Code + PKCE) e enviam o JWT à API, que passa a validar por chave pública (JWKS) em vez de segredo simétrico.
- **Impacto**: `SecurityConfig` (troca `JwtDecoder` simétrico por `issuer-uri`), mapeamento de `roles` (Cliente, Comerciante, Gerente, Auditor), vínculo conta ↔ usuário (`sub`). Domínio e casos de uso não mudam, pois consomem apenas `Requester`.
- **Por que faz sentido**: perfis do banco comunitário já estão definidos (Entrega 1/3) e há dois clientes (mobile e web) que precisam do mesmo login. Open source, sem licença por usuário, compatível com a restrição de recursos limitados.
- **Custos/trade-offs**: mais um componente crítico para operar (se cair, ninguém loga) e para manter atualizado; exige alta disponibilidade e backup; curva de aprendizado de realms/clients. Alternativa: IdP gerenciado (custo recorrente, dependência de terceiros).

## 2. RabbitMQ (mensageria / arquitetura orientada a eventos)

- **Problema**: notificações (SMS/e-mail) e integrações lentas não devem atrasar nem derrubar a operação principal; acoplamento síncrono com serviços externos prejudica a confiabilidade (Cenário 1) e o desempenho.
- **Onde entra**: container "Broker de Filas" **já previsto** no C4 nível 2. A API publica eventos de domínio (ex.: `CreditRequested`, `CreditApproved`) por uma nova **porta de saída** `DomainEventPublisher`, implementada por um *driven adapter* RabbitMQ. Consumidor envia notificações ao serviço externo.
- **Impacto**: `CreateSolidarityCreditUseCase` passa a publicar um evento após persistir; novo adaptador de saída; novo consumidor de notificações; futura reação de outros módulos (relatórios, auditoria). Padrão da aula 14 (event-driven, coreografia) com broker intermediando.
- **Por que faz sentido**: o diagrama já assume mensageria; a conectividade do público é instável, então processamento assíncrono com reentrega é adequado; a arquitetura hexagonal torna a inclusão barata (apenas mais uma porta/adapter).
- **Custos/trade-offs**: consistência eventual; risco de perder evento entre gravar no banco e publicar (resolver com **Transactional Outbox**); mensagens duplicadas exigem consumidores idempotentes; operação e monitoramento do broker. Kafka seria mais pesado: só se houver necessidade de replay/volume alto (aula 10: event streaming).

## 3. OpenTelemetry + Prometheus + Grafana (observabilidade)

- **Problema**: não há como saber se os cenários mensuráveis da Entrega 1 são atendidos (relatório em < 2 s, 403 em < 200 ms) nem diagnosticar falhas; sem métricas, logs correlacionados e traces, a operação é às cegas. Aula 10 destaca "design for failure e observabilidade".
- **Onde entra**: instrumentação na API Backend (Micrometer/OpenTelemetry), coletor OTel, Prometheus para métricas e Grafana para painéis/alertas (mencionados na aula 14). Trace propagado API → banco → broker.
- **Impacto**: toda a API (filtro HTTP, adaptadores de saída JPA/RabbitMQ); logs estruturados com identificador de correlação; painéis para latência por rota, taxa de 4xx/5xx, tentativas 403/429 (apoia segurança).
- **Por que faz sentido**: banco que presta contas à comunidade precisa de rastreabilidade operacional; permite provar os SLAs dos cenários e decidir o que otimizar (ex.: cache) com dados.
- **Custos/trade-offs**: infraestrutura adicional e custo de armazenamento de séries/traces; overhead leve de instrumentação; risco de logar dado sensível (mascarar CPF/CNPJ, saldos); alertas mal calibrados geram ruído.

## 4. Redis (cache)

- **Problema**: relatórios de prestação de contas diária e semanal agregam muitos lançamentos e são lidos por muitas pessoas, pressionando o banco (Cenário 2: resposta < 2 s com milhares de registros). Também serve de contador compartilhado de rate limiting.
- **Onde entra**: cache de leitura na frente das consultas de relatório, dentro do *driven adapter* de leitura (lado "Queries" do CQRS leve, ADR-0003), sem mudar a porta `*Queries`. Chave por período; invalidação por TTL ou por evento (ex.: ao fechar o dia).
- **Impacto**: módulo de Relatórios/Transparência (futuro) e `AccountQueries`; opcionalmente o gateway para o contador de rate limit.
- **Por que faz sentido**: relatório diário/semanal é dado quase imutável depois de fechado (livro-razão imutável, ADR-0002), o que torna o cache seguro e eficaz; ASR de payload leve e tempo de resposta em conexões ruins.
- **Custos/trade-offs**: risco de dado desatualizado (definir TTL/invalidação); mais um componente; não usar como fonte da verdade para saldo, pois saldo exige consistência forte; avaliar antes se índices e paginação já bastam (otimização prematura).

---

## Caminho de evolução estrutural (não é uma tecnologia, mas é decisão a justificar)
- A aplicação continua um **monólito modular** (aula 10): fronteiras internas por módulo (Accounts, Credit, futuramente Payments e Reports) já organizadas por portas e adaptadores.
- **Microserviços ficam adiados**: não há hoje driver de escala distinta nem equipes independentes que os justifiquem; eles trariam consistência eventual, comunicação entre serviços e custo operacional (observabilidade madura é pré-requisito). Os gatilhos para reavaliar: Crédito ou Relatórios com escala/ritmo de mudança muito diferente de Contas; necessidade de deploy independente.
- A combinação RabbitMQ + observabilidade + Keycloak prepara essa separação futura sem forçá-la agora.

## Ordem sugerida de adoção
1. Observabilidade (medir antes de otimizar) → 2. Keycloak (fecha segurança de ponta a ponta) → 3. RabbitMQ com Outbox (notificações e integrações) → 4. Redis (somente se as métricas mostrarem gargalo nos relatórios).
