package com.gestionrutina.rutina.service;

import com.gestionrutina.rutina.entity.ModalidadTrabajo;
import com.gestionrutina.rutina.entity.UnidadDistancia;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Escalera guardada como texto: "8x50 4x70-75 2" (repeticiones), "60sx50 45s" (tiempo)
 * o "400mx50 1.5km" (distancia). El porcentaje, o el rango, es opcional en cada escalón.
 */
public final class Escalera {

    private static final int ESCALONES_MAXIMOS = 20;
    private static final BigDecimal CIEN = new BigDecimal("100");
    private static final BigDecimal SEGUNDOS_MAXIMOS = new BigDecimal("86400");
    private static final Pattern ESCALON = Pattern.compile(
            "(\\d{1,5}(?:\\.\\d{1,2})?)(s|m|km)?(?:x(\\d{1,3}(?:\\.\\d)?)(?:-(\\d{1,3}(?:\\.\\d)?))?)?");

    private Escalera() {
    }

    public record Escalon(BigDecimal valor, UnidadDistancia unidad, BigDecimal desde, BigDecimal hasta) {
    }

    public static Optional<List<Escalon>> leer(String texto, ModalidadTrabajo modalidad) {
        String[] partes = texto.split(" ");
        if (partes.length > ESCALONES_MAXIMOS) {
            return Optional.empty();
        }
        List<Escalon> escalones = new ArrayList<>();
        for (String parte : partes) {
            Matcher matcher = ESCALON.matcher(parte);
            if (!matcher.matches()) {
                return Optional.empty();
            }
            BigDecimal valor = new BigDecimal(matcher.group(1));
            String unidad = matcher.group(2) == null ? "" : matcher.group(2);
            BigDecimal desde = numero(matcher.group(3));
            BigDecimal hasta = numero(matcher.group(4));
            if (!valorValido(valor, unidad, modalidad) || !porcentajeValido(desde) || !porcentajeValido(hasta)
                    || (hasta != null && hasta.compareTo(desde) <= 0)) {
                return Optional.empty();
            }
            UnidadDistancia distancia = switch (unidad) {
                case "m" -> UnidadDistancia.METROS;
                case "km" -> UnidadDistancia.KILOMETROS;
                default -> null;
            };
            escalones.add(new Escalon(valor, distancia, desde, hasta));
        }
        return Optional.of(escalones);
    }

    private static boolean valorValido(BigDecimal valor, String unidad, ModalidadTrabajo modalidad) {
        if (valor.signum() <= 0) {
            return false;
        }
        return switch (modalidad) {
            case REPETICIONES -> unidad.isEmpty() && valor.scale() == 0 && valor.precision() <= 3;
            case TIEMPO -> unidad.equals("s") && valor.scale() == 0 && valor.compareTo(SEGUNDOS_MAXIMOS) <= 0;
            case DISTANCIA -> (unidad.equals("m") || unidad.equals("km"))
                    && valor.compareTo(new BigDecimal("9999.99")) <= 0;
        };
    }

    private static BigDecimal numero(String texto) {
        return texto == null ? null : new BigDecimal(texto);
    }

    private static boolean porcentajeValido(BigDecimal porcentaje) {
        return porcentaje == null
                || (porcentaje.compareTo(BigDecimal.ONE) >= 0 && porcentaje.compareTo(CIEN) <= 0);
    }
}
