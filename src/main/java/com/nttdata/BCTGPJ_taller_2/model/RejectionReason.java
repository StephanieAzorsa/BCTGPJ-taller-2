package com.nttdata.BCTGPJ_taller_2.model;

public enum RejectionReason {

    //El solicitante tiene préstamos recientes (de los últimos 3 meses).
    HAS_RECENT_LOANS,

    //El plazo del préstamo supera el máximo permitido.
    PLAZO_MAXIMO_SUPERADO,

    //Capacidad de pago insuficiente según el salario mensual.
    CAPACIDAD_INSUFICIENTE,

    //Datos no válidos en la solicitud.
    DATOS_INVALIDOS

}
