package com.nttdata.BCTGPJ_taller_2.controller;

import com.nttdata.BCTGPJ_taller_2.service.LoanValidationService;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.test.web.reactive.server.WebTestClient;

import java.time.Clock;

public class LoanValidationControllerTest {
    private WebTestClient  webTestClient;

    @Mock
    private Clock clock;

    @InjectMocks
    private LoanValidationService loanValidationService;
}
