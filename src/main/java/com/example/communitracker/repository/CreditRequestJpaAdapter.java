package com.example.communitracker.repository;

import com.example.communitracker.domain.CreditRequest;
import com.example.communitracker.interfaces.CreditRequestRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Driven Adapter real (PostgreSQL via JPA) da porta de saída {@link CreditRequestRepository}.
 * Ativo por padrão; o perfil "memory" troca por {@link CreditRequestRepositoryImpl}
 * sem alterar caso de uso, controller ou domínio.
 */
@Repository
@Profile("!memory")
public class CreditRequestJpaAdapter implements CreditRequestRepository {

    private final CreditRequestJpaRepository jpa;

    public CreditRequestJpaAdapter(CreditRequestJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public CreditRequest save(CreditRequest creditRequest) {
        return jpa.save(CreditRequestEntity.fromDomain(creditRequest)).toDomain();
    }

    @Override
    public Optional<CreditRequest> findById(Long id) {
        return jpa.findById(id).map(CreditRequestEntity::toDomain);
    }

    @Override
    public List<CreditRequest> findAll() {
        return jpa.findAll().stream().map(CreditRequestEntity::toDomain).toList();
    }
}
