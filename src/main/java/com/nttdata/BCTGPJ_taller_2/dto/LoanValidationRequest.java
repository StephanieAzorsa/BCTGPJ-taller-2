package com.nttdata.BCTGPJ_taller_2.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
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
    @DecimalMin(value = "0.01", message = "Monthly salary must be greater than 0")
    private Double monthlySalary;

    //Monto del préstamo
    @NotNull(message = "Requested amount is required")
    @DecimalMin(value = "0.01", message = "Requested amount must be greater than 0")
    private Double requestAmount;

    //Plazo máximo
    @NotNull(message = "Term months is required")
    @Min(value = 1, message = "Term months must be at least 1")
    @Max(value = 36, message = "Term months cannot exceed 36")
    private Integer termMonth;

    //Fecha del último préstamo
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate lastLoanDate;

}
