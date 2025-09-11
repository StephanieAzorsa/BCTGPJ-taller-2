package com.nttdata.BCTGPJ_taller_2.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AppConfig {

    /**
     * Proporciona una instancia de Clock para operaciones de fecha y hora
     * Este bean puede simularse en pruebas para manejo consistente de fechas
     *
     * @return system default clock
     */
    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }
}