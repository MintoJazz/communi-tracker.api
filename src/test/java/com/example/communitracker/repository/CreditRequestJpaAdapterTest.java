package com.example.communitracker.repository;

import com.example.communitracker.domain.CreditRequest;
import com.example.communitracker.domain.CreditRequestStatus;
import com.example.communitracker.domain.SolidarityEnterprise;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Executa a migration Flyway real (V1) sobre H2 em modo PostgreSQL e valida o adapter + constraints. */
@DataJpaTest
@Import(CreditRequestJpaAdapter.class)
@org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase(replace =
    org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace.NONE)
class CreditRequestJpaAdapterTest {

    @Autowired
    private CreditRequestJpaAdapter adapter;

    private SolidarityEnterprise enterprise;

    @BeforeEach
    void setUp() {
        enterprise = new SolidarityEnterprise("Costura Solidária", "11.222.333/0001-44", "Zona Norte", "Moda Popular");
    }

    private CreditRequest request(BigDecimal amount, int months, BigDecimal rate) {
        return new CreditRequest(null, enterprise, amount, months, rate,
            CreditRequestStatus.UNDER_ANALYSIS, LocalDateTime.of(2026, 11, 20, 9, 30), "Compra de tecidos");
    }

    @Test
    void shouldPersistAndGenerateId() {
        var saved = adapter.save(request(new BigDecimal("2500.00"), 10, BigDecimal.ZERO));

        assertNotNull(saved.id());
        assertEquals(enterprise, saved.enterprise());
        assertEquals(0, new BigDecimal("2500.00").compareTo(saved.requestedAmount()));
        assertEquals(CreditRequestStatus.UNDER_ANALYSIS, saved.status());
    }

    @Test
    void shouldFindSavedRequestById() {
        var saved = adapter.save(request(new BigDecimal("300.00"), 3, BigDecimal.ZERO));

        var found = adapter.findById(saved.id());

        assertTrue(found.isPresent());
        assertEquals("Compra de tecidos", found.get().purpose());
        assertEquals(1, adapter.findAll().size());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        assertTrue(adapter.findById(999L).isEmpty());
    }

    @Test
    void databaseShouldRejectNonZeroInterestEvenIfDomainIsBypassed() {
        assertThrows(DataIntegrityViolationException.class,
            () -> adapter.save(request(new BigDecimal("500.00"), 6, new BigDecimal("1.50"))));
    }

    @Test
    void databaseShouldRejectAmountAboveCeiling() {
        assertThrows(DataIntegrityViolationException.class,
            () -> adapter.save(request(new BigDecimal("10000.01"), 6, BigDecimal.ZERO)));
    }
}
