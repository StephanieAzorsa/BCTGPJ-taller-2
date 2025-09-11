package com.nttdata.BCTGPJ_taller_2.controller;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.service.LoanValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Clock;

@WebFluxTest(LoanValidationController.class)
public class LoanValidationControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockitoBean
    private Clock clock;

    @MockitoBean
    private LoanValidationService loanValidationService;

    //TODO
    @Test
    void testValidLoanEndpoint() {

    }

    //TODO
    @Test
    void testInvalidRequest() {
// Aqui se espera lograr :
        //Probar que la API valide correctamente el contrato OpenAPI (se esta enviando un request con datos invalidos)
        // esperar un error 400, porque de acuerdo al contrato OpenAPI si el request no cumple con las reglas el microservicio debe dar un 400
        // el microservicio no debe procesar solicituudes incorrectar ni devolver respuestas positivas si la entrada es invalida

        LoanValidationRequest badRequest = new LoanValidationRequest(0.0, 0.0, 0, null);

        webTestClient.post()
                .uri("/loan-validations")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(badRequest)
                .exchange()
                .expectStatus().isBadRequest();
    }

}
