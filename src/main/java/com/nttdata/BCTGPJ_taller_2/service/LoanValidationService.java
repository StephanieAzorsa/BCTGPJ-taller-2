package com.nttdata.BCTGPJ_taller_2.service;

import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationRequest;
import com.nttdata.BCTGPJ_taller_2.dto.LoanValidationResult;
import com.nttdata.BCTGPJ_taller_2.model.RejectionReason;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LoanValidationService {

    private final Clock clock;

    // Valida una solicitud de préstamo según todas las reglas de negocio
    public Mono<LoanValidationResult> validateLoan(LoanValidationRequest request) {
        return Mono.fromCallable(() -> {
            List<String> rejectionReasons = new ArrayList<>();
            Double monthlyPayment = calculateMonthlyPayment(
                    request.getRequestAmount(),
                    request.getTermMonth()
            );

            // Aplicamos todas las validaciones
            validateRecentLoans(request, rejectionReasons);
            validateDataIntegrity(request, rejectionReasons);
            validateLoanTerm(request, rejectionReasons);
            validatePaymentCapacity(request, monthlyPayment, rejectionReasons);

            boolean isEligible = rejectionReasons.isEmpty();

            return new LoanValidationResult(isEligible, rejectionReasons, monthlyPayment);
        });
    }

    // R1: Valida la antigüedad de préstamos
    private void validateRecentLoans(LoanValidationRequest request, List<String> rejectionReasons) {
        if (request.getLastLoanDate() != null) {
            LocalDate threeMonthsAgo = LocalDate.now(clock).minusMonths(3);
            if (!request.getLastLoanDate().isBefore(threeMonthsAgo)) {
                rejectionReasons.add(RejectionReason.HAS_RECENT_LOANS.name());
            }
        }
    }

    // R2: Valida el plazo máximo
    private void validateLoanTerm(LoanValidationRequest request,
                                  List<String> rejectionReasons) {

        if (request.getTermMonth() < 1 || request.getTermMonth() > 36) {
            rejectionReasons.add(RejectionReason.PLAZO_MAXIMO_SUPERADO.name());
        }
    }

    // R3: Valida la capacidad de pago (simple)
    private void validatePaymentCapacity(LoanValidationRequest request,
                                         Double monthlyPayment,
                                         List<String> rejectionReasons) {

        double maxAllowedPayment = 0.4 * request.getMonthlySalary();

        if (monthlyPayment > maxAllowedPayment) {
            rejectionReasons.add(RejectionReason.CAPACIDAD_INSUFICIENTE.name());
        }
    }

    // R4: Datos válidos -> monthlySalary > 0, requestedAmount > 0
    private void validateDataIntegrity(LoanValidationRequest request,
                                       List<String> rejectionReasons) {

        if (request.getMonthlySalary() <= 0 || request.getRequestAmount() <= 0) {
            rejectionReasons.add(RejectionReason.DATOS_INVALIDOS.name());
        }
    }

    // Calcula el monto del pago mensual
    private Double calculateMonthlyPayment(Double requestedAmount, Integer termMonths) {
        return requestedAmount / termMonths;
    }
}
