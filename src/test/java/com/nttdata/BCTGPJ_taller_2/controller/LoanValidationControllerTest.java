package com.nttdata.BCTGPJ_taller_2.controller;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationResult;
import com.nttdata.BCTGPJ_taller_2.service.LoanValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@WebFluxTest(LoanValidationController.class)
public class LoanValidationControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private Clock clock;

    @MockitoBean
    private LoanValidationService loanValidationService;

    @Test
    void testValidLoanEndpoint() {
        // Arrange
        LoanValidationResult expectedResult = new LoanValidationResult(
                true,
                java.util.Collections.emptyList(),
                250.0);

        LoanValidationRequest request = new LoanValidationRequest(
                2500.0,
                6000.0,
                24,
                LocalDate.of(2025, 1, 1));

        when(loanValidationService.validateLoan(any(LoanValidationRequest.class)))
                .thenReturn(Mono.just(expectedResult));

        webTestClient
                .post()
                .uri("/loan-validations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus()
                .isOk()
                .expectBody(LoanValidationResult.class)
                .value(result -> {
                    assertTrue(result.getEligible());
                    assertTrue(result.getReasons().isEmpty());
                    assertEquals(250.0, result.getMonthlyPayment());
                });
    }

    @Test
    void testInvalidRequest() {
        // Aquí se espera lograr:
        //Probar que la API valide correctamente el contrato OpenAPI (se está enviando un request con datos inválidos)
        // esperar un error 400, porque de acuerdo al contrato OpenAPI si el request no cumple con las reglas el microservicio debe dar un 400
        // el microservicio no debe procesar solicitudes incorrectas ni devolver respuestas positivas si la entrada es inválida

        LoanValidationRequest badRequest = new LoanValidationRequest(
                0.0,
                0.0,
                0,
                null);

        webTestClient.post()
                .uri("/loan-validations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(badRequest)
                .exchange()
                .expectStatus().isBadRequest();
    }

}
