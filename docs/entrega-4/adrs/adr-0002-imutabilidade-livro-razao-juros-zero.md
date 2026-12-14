# ADR-0002: Imutabilidade do Livro-Razão e Motor de Partidas Dobradas com Taxa Zero no Crédito Solidário

**Status:** Accepted

## Contexto

Como plataforma financeira comunitária, a credibilidade do CommuniTracker depende da rastreabilidade matemática de cada centavo em circulação. Em sistemas CRUD tradicionais, atualizações destrutivas de saldo (`UPDATE` direto na coluna `balance`) e exclusões (`DELETE`) causam inconsistências históricas irreparáveis e inviabilizam auditorias independentes. Além disso, o ASR inegociável de **Cálculo de Juros Travado** exige garantia sistêmica de que contratos de crédito solidário operem com juros de `0.0%`.

### Alternativas Consideradas

1. **Atualização Direta de Saldo com Deleção Lógica:** Simples, mas suscetível a erros de concorrência e incapaz de comprovar a origem de cada variação de saldo.
2. **Motor de Partidas Dobradas com Imutabilidade Estrita:** Toda movimentação gera dois lançamentos equilibrados (débito e crédito) permanentemente imutáveis; ajustes exigem transações de estorno.

## Decisão

Adotar o padrão contábil de **Partidas Dobradas com Imutabilidade Absoluta do Livro-Razão (Ledger)** e blindagem de taxa zero no motor de crédito. Nenhuma operação de `DELETE` físico é permitida. O saldo é derivado da soma dos lançamentos históricos. No caso de uso `CreateSolidarityCreditUseCase`, o atributo `interestRate` é fixado em código como `BigDecimal.ZERO`, e as entidades de domínio são modeladas como `Java Records` imutáveis.

## Consequências

- **Benefícios:** Rastreabilidade e auditabilidade contábil total; conformidade estrita com o ASR de juros zero; eliminação de anomalias por operações destrutivas no banco.
- **Custos e Limitações:** Crescimento contínuo do volume de dados (nenhum registro é deletado) e necessidade de indexação e consultas agregadas eficientes para saldo e extratos.
- **Riscos e Impactos Futuros:** Exigirá snapshots periódicos de saldo em etapas futuras para manter baixa latência em contas com milhares de lançamentos.
