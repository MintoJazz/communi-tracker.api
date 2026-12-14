# Demonstrações (arquivos .http)

Roteiros executáveis para a apresentação final. Foram escritos para a extensão **REST Client** do VS Code (`humao.rest-client`): abra o arquivo e clique em **Send Request** acima de cada pedido.

Cada arquivo é independente: emite os próprios tokens no início. Dentro de um arquivo, execute primeiro os pedidos que emitem token (marcados com `# @name`); os demais os reutilizam.

## Subir a API para a demonstração

Todas as demonstrações usam o perfil `dev`, que habilita `POST /dev/token` (emissor de tokens só para demonstração local).

**Com PostgreSQL** (mostra a persistência real, ADR-0005):

```bash
docker compose up -d
SPRING_PROFILES_ACTIVE=dev ./gradlew bootRun
```

**Sem banco** (adaptador em memória, ADR-0004), útil como plano B:

```bash
SPRING_PROFILES_ACTIVE=memory,dev ./gradlew bootRun
```

No perfil `dev`, se `JWT_SECRET` não estiver definido, a API usa um segredo de desenvolvimento. Fora dele, `JWT_SECRET` é obrigatório (mínimo de 32 caracteres) e a aplicação não sobe sem ele.

## Ordem sugerida

| Arquivo | O que mostra | Conceito |
|---|---|---|
| `01-health-e-fronteira.http` | Só `/health` é público; o resto responde 401 sem token | Borda de segurança |
| `02-seguranca-jwt.http` | 401 (token ausente ou adulterado), 403 (conta alheia), 200 (titular e gerente), 404 vs 403 | Autenticação na borda, autorização no caso de uso (Cenário 3) |
| `03-contas.http` | Listar, buscar, criar e validar contas; regra de propriedade na conta nova | Controller → Use Case → Repositório, Result Pattern |
| `04-credito-solidario.http` | Crédito válido (juros 0%, `UNDER_ANALYSIS`) e as validações de negócio | Funcionalidade hexagonal; ASR de juros 0% |
| `defesa-em-profundidade.sql` | O PostgreSQL recusa juros, valor e prazo inválidos mesmo sem passar pelo domínio | Defesa em profundidade (ADR-0005) |

## Demonstração de persistência (PostgreSQL)

1. Com a API no perfil `dev` e o Postgres no ar, rode o pedido 2.1 de `04-credito-solidario.http`.
2. Veja o registro gravado:

   ```bash
   docker compose exec postgres psql -U communitracker -d communitracker \
     -c "SELECT id, enterprise_name, requested_amount, interest_rate, status FROM credit_requests ORDER BY id;"
   ```

3. Pare e suba a API de novo: o registro continua lá. No perfil `memory` ele some, e esse contraste mostra a troca do adaptador atrás da mesma porta.
4. Rode a defesa em profundidade:

   ```bash
   docker compose exec -T postgres psql -U communitracker -d communitracker < docs/demo/defesa-em-profundidade.sql
   ```

## Observações

- As **contas** ainda são em memória: reiniciar a API volta às contas 1 e 2. O **crédito solidário** é o único que persiste em PostgreSQL.
- Não há endpoint para listar créditos; por isso a conferência da persistência é feita direto no banco.
- O token emitido por `/dev/token` vale 15 minutos. Se um pedido começar a responder 401 no meio da demonstração, reemita o token.
- `POST /dev/token` só existe no perfil `dev`. Sem esse perfil, o pedido responde 401/404 e os demais pedidos falham por falta de token.
- Estes arquivos devem ser ensaiados antes da apresentação: as respostas esperadas nos comentários vêm do código-fonte e do README.
