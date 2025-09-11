package com.nttdata.BCTGPJ_taller_2.service;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

    // Un instante fijo en el tiempo
    // Cuando una clase depende del tiempo (Clock, LocalDate.now(), etc.),
    // si no fijas el tiempo en las pruebas, los resultados serán diferentes
    // cada vez que corras el test (porque depende del día real).
    private static final Instant FIXED_INSTANT = Instant.parse("2025-12-31T10:00:00Z");

    // La zona horaria por defecto del sistema
    // Clock no solo necesita un instante (Instant) sino también una zona horaria
    // para calcular fechas locales (LocalDate.now(clock) depende de ella).
    //Si usas la zona por defecto (systemDefault()), el comportamiento en
    // pruebas coincide con la configuración del sistema donde corres el test.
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


        LoanValidationResult result = loanValidationService.validateLoan(request);

        assertTrue(result.getEligible());
        assertTrue(result.getReasons().isEmpty());
        assertEquals(250.0, result.getMonthlyPayment());
    }

    @Test
    void testRecentLoanApplication() {
        LoanValidationRequest request = new LoanValidationRequest(
                2500.0, 6000.0, 24, LocalDate.of(2025, 11, 1));


        LoanValidationResult result = loanValidationService.validateLoan(request);

        assertFalse(result.getEligible());
        assertTrue(result.getReasons().contains("HAS_RECENT_LOANS"));
        assertEquals(250.0, result.getMonthlyPayment());
    }

    @Test
    void testInvalidTermMonths() {
        LoanValidationRequest request = new LoanValidationRequest(
                2500.0, 6000.0, 40, LocalDate.of(2025, 1, 1));


        LoanValidationResult result = loanValidationService.validateLoan(request);

        assertFalse(result.getEligible());
        assertTrue(result.getReasons().contains("PLAZO_MAXIMO_SUPERADO"));
        assertEquals(150.0, result.getMonthlyPayment());
    }

    @Test
    void testInsufficientPaymentCapacity() {
        LoanValidationRequest request = new LoanValidationRequest(
                100.0, 6000.0, 24, LocalDate.of(2025, 1, 1));


        LoanValidationResult result = loanValidationService.validateLoan(request);

        assertFalse(result.getEligible());
        assertTrue(result.getReasons().contains("CAPACIDAD_INSUFICIENTE"));
        assertEquals(250.0, result.getMonthlyPayment());
    }

    @Test
    void testInvalidData() {
        LoanValidationRequest request = new LoanValidationRequest(
                0.0, 400.0, 40, LocalDate.of(2025, 1, 1));


        LoanValidationResult result = loanValidationService.validateLoan(request);

        assertFalse(result.getEligible());
        assertTrue(result.getReasons().contains("DATOS_INVALIDOS"));
        assertEquals(10.0, result.getMonthlyPayment());
    }

    @Test
    void testMultipleRejectionReasons() {
        LoanValidationRequest request = new LoanValidationRequest(
                0.0, 400.0, 40, LocalDate.of(2025, 11, 1));


        LoanValidationResult result = loanValidationService.validateLoan(request);

        assertFalse(result.getEligible());
        assertEquals(4, result.getReasons().size());
        assertTrue(result.getReasons().contains("HAS_RECENT_LOANS"));
        assertTrue(result.getReasons().contains("PLAZO_MAXIMO_SUPERADO"));
        assertTrue(result.getReasons().contains("CAPACIDAD_INSUFICIENTE"));
        assertTrue(result.getReasons().contains("DATOS_INVALIDOS"));

        assertEquals(10.0, result.getMonthlyPayment());
    }

}
