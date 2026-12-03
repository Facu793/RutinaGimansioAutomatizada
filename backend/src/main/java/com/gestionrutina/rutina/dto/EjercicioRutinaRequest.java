package com.gestionrutina.rutina.dto;

import com.gestionrutina.rutina.entity.ModalidadTrabajo;
import com.gestionrutina.rutina.entity.UnidadDistancia;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EjercicioRutinaRequest(
        @NotNull(message = "El ejercicio es obligatorio")
        Long ejercicioId,

        @NotNull(message = "La modalidad es obligatoria")
        ModalidadTrabajo modalidad,

        Integer repeticiones,
        Integer duracionSegundos,
        BigDecimal distancia,
        UnidadDistancia unidadDistancia,
        BigDecimal porcentajeRm,

        @Size(max = 300, message = "La escalera admite hasta 300 caracteres")
        String escalera,

        @Size(max = 300, message = "Las observaciones del ejercicio admiten hasta 300 caracteres")
        String observaciones
) {

    public EjercicioRutinaRequest {
        escalera = limpiar(escalera);
        observaciones = limpiar(observaciones);
    }

    private static String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim().replaceAll("\\s+", " ");
    }
}
