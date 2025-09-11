package com.nttdata.BCTGPJ_taller_2.controller;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationResult;
import com.nttdata.BCTGPJ_taller_2.service.LoanValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/loan-validations")
@RequiredArgsConstructor
public class LoanValidationController {

    private final LoanValidationService loanValidationService;


    // Valida solicitud de préstamo
    // Este endpoint aplica todas las reglas de negocio para determinar la elegibilidad del préstamo
    @PostMapping
    public Mono<ResponseEntity<LoanValidationResult>> validateLoan(
            @Validated @RequestBody LoanValidationRequest request) {

        return loanValidationService.validateLoan(request)
                .map(ResponseEntity::ok)
                .onErrorResume(error ->
                        Mono.just(ResponseEntity.badRequest().build())
                );
    }
}
