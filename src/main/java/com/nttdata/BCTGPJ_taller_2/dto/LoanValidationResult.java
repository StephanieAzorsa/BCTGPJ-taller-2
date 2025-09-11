package com.nttdata.BCTGPJ_taller_2.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoanValidationResult {

    // Indica si la solicitud de préstamo es elegible.
    private Boolean eligible;

    // Lista de razones por las que el préstamo no es elegible.
    private List<String> reasons;

    // Importe calculado del pago mensual.
    private Double monthlyPayment;
}
