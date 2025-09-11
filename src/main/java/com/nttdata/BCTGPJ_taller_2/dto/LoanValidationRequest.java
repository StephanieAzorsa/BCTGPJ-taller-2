package com.nttdata.BCTGPJ_taller_2.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanValidationRequest {

    //Salario mensual
    @NotNull(message = "Monthly salary is required")
    private Double monthlySalary;

    //Monto del préstamo
    @NotNull(message = "Requested amount is required")
    private Double requestAmount;

    //Plazo máximo
    @NotNull(message = "Term months is required")
    private Integer termMonth;

    //Fecha del último préstamo
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastLoanDate;

}
