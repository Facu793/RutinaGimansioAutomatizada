package com.gestionrutina.rutina.service;

import com.gestionrutina.common.exception.PeticionInvalidaException;
import com.gestionrutina.rutina.dto.EjercicioRutinaRequest;
import com.gestionrutina.rutina.entity.ModalidadTrabajo;
import com.gestionrutina.rutina.entity.UnidadDistancia;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class EjercicioRutinaReglasTest {

    @Test
    void repeticionesConPorcentajeEsValido() {
        assertDoesNotThrow(() -> EjercicioRutinaReglas.validar(
                "Módulo 1",
                1,
                new EjercicioRutinaRequest(4L, ModalidadTrabajo.REPETICIONES, 8, null, null, null, new BigDecimal("80"), null, null)
        ));
    }

    @Test
    void tiempoRechazaRepeticionesYPorcentaje() {
        assertThrows(PeticionInvalidaException.class, () -> EjercicioRutinaReglas.validar(
                "Módulo 2",
                1,
                new EjercicioRutinaRequest(5L, ModalidadTrabajo.TIEMPO, 8, 45, null, null, new BigDecimal("80"), null, null)
        ));
    }

    @Test
    void distanciaExigeUnidad() {
        assertThrows(PeticionInvalidaException.class, () -> EjercicioRutinaReglas.validar(
                "Módulo 2",
                3,
                new EjercicioRutinaRequest(6L, ModalidadTrabajo.DISTANCIA, null, null, new BigDecimal("1"), null, null, null, null)
        ));
    }

    @Test
    void unKilometroEsValido() {
        assertDoesNotThrow(() -> EjercicioRutinaReglas.validar(
                "Módulo 2",
                3,
                new EjercicioRutinaRequest(6L, ModalidadTrabajo.DISTANCIA, null, null, new BigDecimal("1"), UnidadDistancia.KILOMETROS, null, null, null)
        ));
    }

    @Test
    void escaleraConRangosYEscalonesSinPorcentaje() {
        assertDoesNotThrow(() -> validarEscalera("8x50 6x60 4x70-75 2x82.5 1"));
    }

    @Test
    void escaleraRechazaTextoInvalido() {
        for (String texto : new String[] { "hola", "0x50", "8x101", "8x0", "4x75-70", "8x" }) {
            assertThrows(PeticionInvalidaException.class, () -> validarEscalera(texto), texto);
        }
    }

    @Test
    void escaleraDeTiempoYDeDistancia() {
        assertDoesNotThrow(() -> validarEscalera("60sx50 45sx60-65 30s", ModalidadTrabajo.TIEMPO));
        assertDoesNotThrow(() -> validarEscalera("400mx50 1.5kmx60-65 200m", ModalidadTrabajo.DISTANCIA));
    }

    @Test
    void escaleraRechazaUnidadesDeOtraModalidad() {
        assertThrows(PeticionInvalidaException.class, () -> validarEscalera("60s", ModalidadTrabajo.REPETICIONES));
        assertThrows(PeticionInvalidaException.class, () -> validarEscalera("400m", ModalidadTrabajo.TIEMPO));
        assertThrows(PeticionInvalidaException.class, () -> validarEscalera("86401s", ModalidadTrabajo.TIEMPO));
        assertThrows(PeticionInvalidaException.class, () -> validarEscalera("400", ModalidadTrabajo.DISTANCIA));
        assertThrows(PeticionInvalidaException.class, () -> validarEscalera("0m", ModalidadTrabajo.DISTANCIA));
    }

    private void validarEscalera(String texto) {
        validarEscalera(texto, ModalidadTrabajo.REPETICIONES);
    }

    private void validarEscalera(String texto, ModalidadTrabajo modalidad) {
        EjercicioRutinaReglas.validar("Módulo 1", 1, new EjercicioRutinaRequest(
                4L, modalidad, null, null, null, null, null, texto, null));
    }
}
