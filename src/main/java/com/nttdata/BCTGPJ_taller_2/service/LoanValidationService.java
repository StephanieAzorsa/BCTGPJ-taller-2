package com.nttdata.BCTGPJ_taller_2.service;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationResult;
import com.nttdata.BCTGPJ_taller_2.model.RejectionReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class LoanValidationService {

    private final Clock clock;

    // Valida una solicitud de préstamo aplicando todas las reglas de negocio.
    public Mono<LoanValidationResult> validateLoan(LoanValidationRequest request) {
        return Mono.just(request) // creación de un stream reactivo con el request
                .flatMap(req -> { // Transformación asíncrona a otro Publisher
                    Double monthlyPayment = calculateMonthlyPayment(
                            req.getRequestAmount(),
                            req.getTermMonth()
                    );

                    return validateAllRules(req, monthlyPayment)
                            .map(reasons -> new LoanValidationResult( // Transformación síncrona dentro del stream
                                    reasons.isEmpty(),
                                    reasons,
                                    monthlyPayment
                            ));
                });
    }

    // Ejecuta todas las validaciones en paralelo y recolecta los resultados
    private Mono<List<String>> validateAllRules(LoanValidationRequest request,
                                                Double monthlyPayment) {
        return Flux.merge(  // Ejecuta validaciones concurrentes
                        validateRecentLoans(request),
                        validateDataIntegrity(request),
                        validateLoanTerm(request),
                        validatePaymentCapacity(request, monthlyPayment)
                )
                .collectList(); // Reduce el stream a una lista
    }

    // R1: Valida la antigüedad de préstamos
    private Mono<String> validateRecentLoans(LoanValidationRequest request) {
        return Mono.fromSupplier(() -> {
            if (request.getLastLoanDate() != null) {
                LocalDate threeMonthsAgo = LocalDate.now(clock).minusMonths(3);
                if (!request.getLastLoanDate().isBefore(threeMonthsAgo)) {
                    return RejectionReason.HAS_RECENT_LOANS.name();
                }
            }
            return null;
        }).filter(Objects::nonNull); // Filtramos los nulls
    }


    // R2: Valida el plazo máximo
    private Mono<String> validateLoanTerm(LoanValidationRequest request) {
        return Mono.fromSupplier(() -> {
            if (request.getTermMonth() < 1 || request.getTermMonth() > 36) {
                return RejectionReason.PLAZO_MAXIMO_SUPERADO.name();
            }
            return null;
        }).filter(Objects::nonNull);
    }

    // R3: Valida la capacidad de pago (simple)
    private Mono<String> validatePaymentCapacity(LoanValidationRequest request, Double monthlyPayment) {
        return Mono.fromSupplier(() -> {
            double maxAllowedPayment = 0.4 * request.getMonthlySalary();
            if (monthlyPayment > maxAllowedPayment) {
                return RejectionReason.CAPACIDAD_INSUFICIENTE.name();
            }
            return null;
        }).filter(Objects::nonNull);
    }

    // R4: Datos válidos -> monthlySalary > 0, requestedAmount > 0
    private Mono<String> validateDataIntegrity(LoanValidationRequest request) {
        return Mono.fromSupplier(() -> {
            if (request.getMonthlySalary() <= 0 || request.getRequestAmount() <= 0) {
                return RejectionReason.DATOS_INVALIDOS.name();
            }
            return null;
        }).filter(Objects::nonNull);
    }

    // Calcula el monto del pago mensual
    private Double calculateMonthlyPayment(Double requestedAmount, Integer termMonths) {
        return requestedAmount / termMonths;
    }
}
