# Entrega 5 — Parte 1: Segurança de APIs

> Insumo bruto para o Cowork montar o relatório. Cada mecanismo traz os três campos exigidos pelo enunciado:
> **problema que resolve**, **onde é aplicado na arquitetura**, **cuidados/limitações/trade-offs**.
> Os mecanismos foram escolhidos a partir dos ASRs e cenários da Entrega 1 e dos containers do C4 (Entrega 4).

## Ponto de partida (estado do projeto antes da Entrega 5)
A API não tinha autenticação nem autorização: qualquer cliente lia `/accounts/{id}`. Isso contradiz o **Atributo de Qualidade "Segurança"** e o **Cenário 3 da Entrega 1** (usuário altera o ID na URL para ver o extrato de terceiros; esperado: HTTP 403 em < 200 ms). Na literatura de segurança de APIs, esse é o risco "Broken Object Level Authorization" (OWASP API Security Top 10, API1).

Mecanismos selecionados: **(1) JWT + OAuth 2.0/OIDC**, **(2) HTTPS/TLS (com mTLS nas integrações)** e **(3) Rate limiting**.

---

## 1. JWT com OAuth 2.0 / OpenID Connect

**Status no código: prova de conceito implementada** (`security/SecurityConfig`, `security/RequesterResolver`, `core/Requester`, `GetAccountUseCase`).

### Problema que resolve
- **Autenticação**: saber quem está chamando, sem sessão no servidor (API stateless, clientes mobile e web).
- **Autorização**: decidir o que cada perfil pode fazer (Cliente, Comerciante, Gerente, Auditor/Administrador) e impedir que um cliente acesse conta alheia (Cenário 3).

### Onde é aplicado na arquitetura
- **Container "API Backend Core"** (C4 nível 2) atua como *OAuth 2.0 Resource Server*: valida a assinatura e a expiração do JWT em cada requisição.
- Na borda hexagonal, em **adaptadores de entrada** (pacote `security` + controllers). O domínio e os casos de uso **não conhecem Spring Security**: o adaptador traduz o `Authentication` para o record neutro `Requester(subject, privileged)` e o caso de uso `GetAccountUseCase.execute(id, requester)` decide a propriedade da conta. Falha de acesso retorna `Result.Failure` com `Kind.FORBIDDEN`, mapeado para HTTP 403 pelo controller (mantém o Result Pattern, sem exceções).
- Regras implementadas: `/health` público; `GET /accounts` (lista) só para `MANAGER`/`ADMIN`; `GET /accounts/{id}` só ao dono (`sub` do token = titular) ou gerente/admin; demais rotas exigem token válido; sem token ou token adulterado → 401.
- Em produção, quem **emite** o token seria um provedor OIDC externo (ver Keycloak em `evolucao-tecnologica.md`); no PoC a API valida um segredo simétrico (HS256) e há um emissor só no perfil `dev` (`POST /dev/token`).

### Cuidados, limitações e trade-offs
- **Revogação**: JWT é autocontido; um token roubado vale até expirar. Mitigação: expiração curta (PoC: 15 min), refresh tokens e lista de revogação no IdP (custo: estado e complexidade que o JWT queria evitar).
- **Chave simétrica (HS256)**: quem valida também poderia emitir. Em produção usar assinatura assimétrica (RS256/ES256) com chave pública via JWKS do IdP. O segredo da PoC vem de variável de ambiente, sem valor padrão (`JWT_SECRET`, mínimo 32 bytes), para a aplicação falhar ao subir se faltar.
- **Autorização não é só rota**: filtrar por perfil na URL não basta; a regra "é o dono?" precisa ficar no caso de uso (decisão de negócio), e não apenas na configuração de segurança.
- **Vazamento de existência**: o caso de uso retorna 404 para conta inexistente e 403 para conta alheia, o que revela se um ID existe. Alternativa mais restritiva: responder 404 nos dois casos (custo: menos clareza para o cliente legítimo).
- **Limite da PoC**: no modelo atual `Account.owner` é um nome em texto, não um identificador de usuário. Em produção, vincular a conta a um `customerId` estável (o `sub` do token).
- **Dados sensíveis no token**: o JWT é apenas codificado em Base64, não cifrado; não colocar saldo ou documentos nas claims.

---

## 2. HTTPS/TLS (e mTLS nas integrações)

**Status: não implementado no código** (terminado no gateway/proxy na proposta); descrito como evolução.

### Problema que resolve
- **Confidencialidade e integridade em trânsito**: tokens, saldos e dados de crédito não podem trafegar em texto claro, principalmente em redes móveis e Wi-Fi públicos usados pelo público-alvo (Entrega 1, restrição de infraestrutura).
- **Autenticação do servidor** (cliente sabe que fala com o banco real).
- **mTLS** (ambos os lados apresentam certificado): autentica sistemas, não pessoas, nas integrações previstas no C4 nível 1 (Sistema Financeiro/Bacen e repasses governamentais).

### Onde é aplicado na arquitetura
- **Borda**: TLS terminado em um proxy reverso/API Gateway (ou no próprio Tomcat em ambiente simples) entre App Mobile / Portal Web e a API Backend. O diagrama de containers da Entrega 4 já rotula essas setas como "HTTPS REST com JSON".
- **Dentro do ambiente**: conexão API → PostgreSQL com TLS habilitado (`sslmode=verify-full`) e API → RabbitMQ com TLS.
- **mTLS**: nas chamadas de saída para repasses governamentais e Bacen, via cliente HTTP configurado com keystore/truststore em um *driven adapter* dedicado (porta de saída própria, preservando o hexágono).

### Cuidados, limitações e trade-offs
- **Gestão de certificados**: emissão, renovação e rotação (ex.: ACME/Let's Encrypt na borda; PKI interna para mTLS). Certificado expirado derruba a integração: exige monitoramento.
- **Custo de desempenho**: handshake TLS adiciona latência na primeira conexão; mitigado com keep-alive e HTTP/2. Impacto pequeno frente ao ganho, mas relevante em conexões instáveis.
- **Terminar TLS no gateway** simplifica a aplicação mas deixa tráfego interno em claro; em redes não confiáveis exigir TLS também internamente (ou malha de serviços com mTLS automático, como Envoy/Istio da aula 14).
- **Não substitui autenticação**: TLS protege o canal, não decide quem pode o quê (por isso vem junto com o mecanismo 1).

---

## 3. Rate limiting (limitação de taxa)

**Status: não implementado no código**; descrito como evolução.

### Problema que resolve
- **Abuso e força bruta**: tentativas repetidas de adivinhar IDs de conta, enumeração de contas e spam de solicitações de crédito.
- **Disponibilidade**: impede que um cliente (ou bot) consuma recursos e degrade o atendimento a outros moradores. Corresponde à tática de segurança/disponibilidade "limitar exposição / controlar taxa de eventos" vista na aula 4.

### Onde é aplicado na arquitetura
- **Preferencialmente no API Gateway** (aula 14: Spring Cloud Gateway ou gateway de mercado), à frente da API Backend, com limites por token/cliente e por IP.
- Limites diferenciados por rota: mais restritivos em `POST /credit/solidarity` e `/dev`/login, mais folgados em leituras. Resposta padrão HTTP 429 com `Retry-After`.
- Alternativa de menor infraestrutura: filtro/biblioteca (ex.: Bucket4j) dentro da API, em um adaptador de entrada.

### Cuidados, limitações e trade-offs
- **Estado distribuído**: com várias instâncias da API, o contador precisa ser compartilhado (ex.: Redis); contador local por instância dá limite inexato.
- **Falsos positivos**: comunidades podem compartilhar IP (NAT de provedor móvel); limitar só por IP bloqueia usuários legítimos. Preferir limite por identidade autenticada + IP como reforço.
- **Calibração**: limites baixos demais prejudicam o uso real (ex.: gerente processando vários pedidos); precisam ser medidos com observabilidade antes de endurecer.
- **Não impede ataques lentos ou distribuídos**: complementar com WAF/monitoramento.

---

## Resumo comparativo

| Mecanismo | Atributo de qualidade | Camada/Container | Status |
|---|---|---|---|
| JWT + OAuth2/OIDC | Segurança (Cenário 3) | API Backend (adaptadores de entrada) + IdP | PoC implementada |
| HTTPS/TLS (+mTLS) | Segurança, confiabilidade do canal | Borda/Gateway, ligações internas, integrações externas | Proposto |
| Rate limiting | Segurança, disponibilidade | API Gateway (ou filtro na API) | Proposto |

## Evidências para citar (do repositório)
- Testes: `AccountDetailControllerTest` (401 sem token, 403 conta alheia, gerente acessa), `GetAccountUseCaseTest` (dono, alheio, privilegiado, inexistente).
- Demo `curl` no `README.md` (seção Segurança).
