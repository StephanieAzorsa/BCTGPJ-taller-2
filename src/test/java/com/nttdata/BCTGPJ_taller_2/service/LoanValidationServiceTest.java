package com.nttdata.BCTGPJ_taller_2.service;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class LoanValidationServiceTest {
    @Mock
    private Clock clock;

    @InjectMocks
    private LoanValidationService loanValidationService;

    private static final Instant FIXED_INSTANT = Instant.parse("2025-12-31T10:00:00Z");
    private static final ZoneId ZONE_ID = ZoneId.systemDefault();

    @BeforeEach
    void setUp() {
        when(clock.instant()).thenReturn(FIXED_INSTANT);
        when(clock.getZone()).thenReturn(ZONE_ID);
    }

    @Test
    void testValidLoanApplication() {
        LoanValidationRequest request = new LoanValidationRequest(
                2500.0, 6000.0, 24, LocalDate.of(2025, 1, 1));


        Mono<LoanValidationResult> resultMono = loanValidationService.validateLoan(request);

        StepVerifier.create(resultMono)
                .expectNextMatches(result -> {
                    assertTrue(result.getEligible());
                    assertTrue(result.getReasons().isEmpty());
                    assertEquals(250.0, result.getMonthlyPayment());
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void testRecentLoanApplication() {
        LoanValidationRequest request = new LoanValidationRequest(
                2500.0, 6000.0, 24, LocalDate.of(2025, 11, 1));

        Mono<LoanValidationResult> resultMono = loanValidationService.validateLoan(request);

        StepVerifier.create(resultMono)
                .expectNextMatches(result -> {
                    assertFalse(result.getEligible());
                    assertTrue(result.getReasons().contains("HAS_RECENT_LOANS"));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void testInvalidTermMonths() {
        LoanValidationRequest request = new LoanValidationRequest(
                2500.0, 6000.0, 40, LocalDate.of(2025, 1, 1));

        Mono<LoanValidationResult> resultMono = loanValidationService.validateLoan(request);

        StepVerifier.create(resultMono)
                .expectNextMatches(result -> {
                    assertFalse(result.getEligible());
                    assertTrue(result.getReasons().contains("PLAZO_MAXIMO_SUPERADO"));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void testInsufficientPaymentCapacity() {
        LoanValidationRequest request = new LoanValidationRequest(
                100.0, 6000.0, 24, LocalDate.of(2025, 1, 1));


        Mono<LoanValidationResult> resultMono = loanValidationService.validateLoan(request);

        StepVerifier.create(resultMono)
                .expectNextMatches(result -> {
                    assertFalse(result.getEligible());
                    assertTrue(result.getReasons().contains("CAPACIDAD_INSUFICIENTE"));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void testInvalidData() {
        LoanValidationRequest request = new LoanValidationRequest(
                0.0, 400.0, 40, LocalDate.of(2025, 1, 1));


        Mono<LoanValidationResult> resultMono = loanValidationService.validateLoan(request);

        StepVerifier.create(resultMono)
                .expectNextMatches(result -> {
                    assertFalse(result.getEligible());
                    assertTrue(result.getReasons().contains("DATOS_INVALIDOS"));
                    return true;
                })
                .verifyComplete();
    }

    @Test
    void testMultipleRejectionReasons() {
        LoanValidationRequest request = new LoanValidationRequest(
                0.0, 400.0, 40, LocalDate.of(2025, 11, 1));


        Mono<LoanValidationResult> resultMono = loanValidationService.validateLoan(request);

        StepVerifier.create(resultMono)
                .expectNextMatches(result -> {
                    assertTrue(result.getReasons().contains("HAS_RECENT_LOANS"));
                    assertTrue(result.getReasons().contains("PLAZO_MAXIMO_SUPERADO"));
                    assertTrue(result.getReasons().contains("CAPACIDAD_INSUFICIENTE"));
                    assertTrue(result.getReasons().contains("DATOS_INVALIDOS"));
                    return true;
                })
                .verifyComplete();
    }

}
