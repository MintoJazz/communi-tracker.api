# Entrega 5 — Evolução do projeto (material de apoio)

Enunciado (SIGAA "Entrega 4: Evolução do projeto", numerada como Entrega 5 pelo aluno): pesquisa com dois pontos, cujo resultado também entra na apresentação final em uma seção "Possíveis evoluções da arquitetura / Próximos passos".

## Arquivos
- `seguranca.md`: 3 mecanismos de segurança de API (JWT+OAuth2/OIDC, HTTPS/TLS+mTLS, rate limiting). Exigência: 2 a 3 mecanismos; para cada, problema, onde na arquitetura, cuidados/limitações/trade-offs.
- `evolucao-tecnologica.md`: 4 tecnologias (Keycloak, RabbitMQ, OpenTelemetry+Prometheus+Grafana, Redis). Exigência: 3 ou 4; para cada, problema, onde entra, módulos impactados, por que faz sentido, custos/trade-offs.
- Contexto de apoio em `../analise/` (arquitetura consolidada, limitações e aprendizados, diagramas, fontes).

## Checklist do enunciado
- [x] 2-3 mecanismos de segurança (são 3)
- [x] Cada um: problema, onde aplicado, cuidados/trade-offs
- [x] 3-4 tecnologias de evolução (são 4)
- [x] Cada uma: problema, onde entra, módulos impactados, por que faz sentido, custos
- [x] Justificativa ancorada na arquitetura do projeto (C4, ASRs, ADRs)
- [ ] Incorporar à apresentação final (a cargo do Cowork)

## Dados para o cabeçalho do relatório (padrão das Entregas 1-4)
- Disciplina: Princípios e Padrões de Arquitetura. Profa. Beatriz da Costa.
- Aluno: Jaaziel Pinto Machado (matrícula 20240018766).
- Repositório: https://github.com/MintoJazz/communi-tracker.api.git
- Branch da entrega: `entrega/05-evolucao`

## Observações para quem montar o relatório
- Há prova de conceito real só para JWT; as demais são propostas. Dizer isso explicitamente.
- Prazo original no SIGAA: 20/11/2026 (já vencido); confirmar com a professora.
- Diagramas disponíveis em `../analise/diagramas/`.
