-- Demonstração: as regras de negócio também estão no banco (ADR-0005, Flyway V1).
-- O caso de uso já barra esses valores pela API; aqui o INSERT contorna o domínio
-- para provar que o PostgreSQL também recusa.
--
-- Como rodar (com o docker compose no ar, ver README.md):
--   docker compose exec -T postgres psql -U communitracker -d communitracker < docs/demo/defesa-em-profundidade.sql
-- Nenhum dos três INSERT abaixo deve gravar linha.

-- 1) Juros diferentes de zero.
--    Esperado: ERROR ... violates check constraint "ck_credit_interest_zero"
INSERT INTO credit_requests
  (enterprise_name, enterprise_document, community_location, segment,
   requested_amount, installment_months, interest_rate, status, requested_at, purpose)
VALUES ('Teste juros', '00.000.000/0001-00', 'Local', 'Segmento',
        500.00, 12, 5.00, 'UNDER_ANALYSIS', now(), 'Teste');

-- 2) Valor acima de R$ 10.000.
--    Esperado: ERROR ... violates check constraint "ck_credit_amount_range"
INSERT INTO credit_requests
  (enterprise_name, enterprise_document, community_location, segment,
   requested_amount, installment_months, interest_rate, status, requested_at, purpose)
VALUES ('Teste valor', '00.000.000/0001-00', 'Local', 'Segmento',
        50000.00, 12, 0.00, 'UNDER_ANALYSIS', now(), 'Teste');

-- 3) Prazo de 36 meses.
--    Esperado: ERROR ... violates check constraint "ck_credit_months_range"
INSERT INTO credit_requests
  (enterprise_name, enterprise_document, community_location, segment,
   requested_amount, installment_months, interest_rate, status, requested_at, purpose)
VALUES ('Teste prazo', '00.000.000/0001-00', 'Local', 'Segmento',
        500.00, 36, 0.00, 'UNDER_ANALYSIS', now(), 'Teste');

-- Conferir o que existe de fato na tabela (apenas solicitações feitas pela API).
SELECT id, enterprise_name, requested_amount, installment_months,
       interest_rate, status, requested_at
FROM credit_requests
ORDER BY id;
