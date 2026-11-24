package com.example.communitracker.repository;

import org.springframework.data.jpa.repository.JpaRepository;

/** Detalhe de infraestrutura do Spring Data: nunca é visto pelo núcleo da aplicação. */
interface CreditRequestJpaRepository extends JpaRepository<CreditRequestEntity, Long> {
}
