# Limitações, decisões revistas e aprendizados

Material honesto para o tópico "dificuldades, limitações e decisões que precisaram ser revistas" da apresentação final.

## Decisões que precisaram ser revistas
1. **Persistência em memória (ADR-0004) → PostgreSQL (ADR-0005).** A Entrega 3 (Hexagonal) exigia banco de dados e foi entregue com DataStore em memória; só ao reler o enunciado na fase final a lacuna ficou clara. Corrigido sem tocar domínio, caso de uso nem controller, o que validou a promessa do hexágono.
2. **Segurança adiada.** O Cenário 3 (403 para conta alheia) foi definido na Entrega 1 mas só virou código na Entrega 5, com prova de conceito JWT. Mudou a assinatura de testes de controller (contexto de segurança) e exigiu um `Requester` neutro para não vazar Spring Security ao núcleo.
3. **Result Pattern ganhou um "tipo de falha"** (`Result.Kind.FORBIDDEN`) para o controller distinguir 403 de 404 sem exceções, mantendo compatibilidade com o código existente.

## Limitações atuais (declarar, não esconder)
- **Livro-razão e partidas dobradas** (ADR-0002) estão decididos e documentados, mas **não implementados**: hoje `Account` guarda só saldo e não há depósito, saque, transferência nem extrato.
- **Paginação/payload leve** (ASR) não aplicável ainda por falta de extrato.
- **Contas (`Account`) ainda em memória**, em classes chamadas `*Mock` dentro de código de produção (nome herdado da Entrega 2; melhor seria `InMemory*`).
- **Titular da conta é texto livre** (`owner`), não um usuário; a PoC compara o `sub` do JWT com esse texto.
- **JWT com chave simétrica e emissor local** (só perfil `dev`); sem refresh, revogação nem IdP real.
- **Sem TLS, rate limiting, observabilidade, cache nem mensageria** no código: propostos na Entrega 5.
- **Concorrência**: sem lock otimista; numeração de ID no adapter em memória é feita por tamanho da lista (aceitável só porque não há exclusão).
- **Testes de integração com Postgres real** não existem (H2 em modo PostgreSQL); Testcontainers seria o próximo passo.
- **Escopo**: aprovação/rejeição do crédito (estados `APPROVED`/`REJECTED`) existe no domínio, mas não há caso de uso para o gerente decidir.

## Pontos de atenção do material entregue (para o relatório/slides não contradizerem)
- Numeração do aluno difere do SIGAA (aluno: Entrega 3 = Hexagonal, Entrega 4 = C4/ADRs; SIGAA: Entrega 3 = C4/ADRs, Entrega 4 = Evolução). Usar uma convenção e citar a outra uma vez.
- O PDF da Entrega 2 tem placeholders ("Nome da Disciplina", "[Cole o link do seu GitHub / Branch aqui]").
- O PDF da Entrega 4 foi entregue com branch `main`, enquanto o README apontava `feature/aula-05-arquitetura-hexagonal`.
- Datas: apresentação final em 01/12 (SIGAA) vs 08/12 (PDF Projeto Integrador).

## Aprendizados (para citar)
- **Hexagonal paga o custo inicial na hora da troca**: trocar memória por PostgreSQL = 1 adapter novo + perfil, zero mudança no núcleo.
- **Contratos pertencem ao núcleo**: a porta de saída é ditada pelo caso de uso, não pelo banco.
- **Defesa em profundidade**: regra no domínio **e** no banco (`CHECK`) com teste provando que o banco barra o que o domínio deixaria passar.
- **Autorização é regra de negócio, autenticação é infraestrutura**: o "é o dono?" mora no caso de uso; validar o token mora na borda.
- **Result Pattern** torna os caminhos de erro explícitos e testáveis, ao custo de verbosidade nos controllers.
- **Trade-off consciente**: mais classes e mapeamentos (entidade ⇄ domínio ⇄ DTO) em troca de isolamento e testabilidade.
- **Decidir adiando**: adiar banco e segurança acelerou o aprendizado, mas cria dívida que precisa estar documentada (ADR-0004 foi isso).
- **Documentar fluxo importa**: C4 + ADR deixam explícito *por que*, que é o que a apresentação final pede.
