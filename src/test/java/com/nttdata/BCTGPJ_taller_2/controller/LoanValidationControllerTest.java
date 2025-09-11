package com.nttdata.BCTGPJ_taller_2.controller;

import com.nttdata.BCTGPJ_taller_2.service.LoanValidationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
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

    }

}
