package com.example.communitracker.repository;

import com.example.communitracker.domain.CreditRequest;
import com.example.communitracker.domain.CreditRequestStatus;
import com.example.communitracker.domain.SolidarityEnterprise;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Modelo de persistência (infraestrutura). Fica propositalmente fora do domínio:
 * o record {@link CreditRequest} não conhece JPA; a conversão acontece aqui.
 */
@Entity
@Table(name = "credit_requests")
public class CreditRequestEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "enterprise_name", nullable = false)
    private String enterpriseName;

    @Column(name = "enterprise_document", nullable = false)
    private String enterpriseDocument;

    @Column(name = "community_location", nullable = false)
    private String communityLocation;

    @Column(nullable = false)
    private String segment;

    @Column(name = "requested_amount", nullable = false, precision = 12, scale = 2)
    private BigDecimal requestedAmount;

    @Column(name = "installment_months", nullable = false)
    private Integer installmentMonths;

    @Column(name = "interest_rate", nullable = false, precision = 5, scale = 2)
    private BigDecimal interestRate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CreditRequestStatus status;

    @Column(name = "requested_at", nullable = false)
    private LocalDateTime requestedAt;

    @Column(nullable = false, length = 500)
    private String purpose;

    protected CreditRequestEntity() {
        // exigido pelo JPA
    }

    public static CreditRequestEntity fromDomain(CreditRequest domain) {
        var entity = new CreditRequestEntity();
        entity.id = domain.id();
        entity.enterpriseName = domain.enterprise().name();
        entity.enterpriseDocument = domain.enterprise().document();
        entity.communityLocation = domain.enterprise().communityLocation();
        entity.segment = domain.enterprise().segment();
        entity.requestedAmount = domain.requestedAmount();
        entity.installmentMonths = domain.installmentMonths();
        entity.interestRate = domain.interestRate();
        entity.status = domain.status();
        entity.requestedAt = domain.requestedAt();
        entity.purpose = domain.purpose();
        return entity;
    }

    public CreditRequest toDomain() {
        return new CreditRequest(
            id,
            new SolidarityEnterprise(enterpriseName, enterpriseDocument, communityLocation, segment),
            requestedAmount,
            installmentMonths,
            interestRate,
            status,
            requestedAt,
            purpose
        );
    }
}
