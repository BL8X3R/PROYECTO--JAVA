package com.crediya.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Patrón Strategy: define cómo se calcula el monto total de un préstamo.
 * Permite agregar nuevas formas de cálculo sin modificar los servicios (principio abierto/cerrado).
 */
public interface CalculadoraInteres {

    /**
     * @param monto       capital prestado
     * @param tasaMensual tasa de interés mensual en porcentaje (2.5 = 2.5 %)
     * @param cuotas      número de cuotas mensuales
     * @return monto total a pagar (capital + intereses)
     */
    BigDecimal calcularMontoTotal(BigDecimal monto, BigDecimal tasaMensual, int cuotas);

    String getNombre();

    default BigDecimal calcularCuota(BigDecimal montoTotal, int cuotas) {
        return montoTotal.divide(BigDecimal.valueOf(cuotas), 2, RoundingMode.HALF_UP);
    }

    /** Fábrica simple según el valor configurado en config.properties. */
    static CalculadoraInteres desdeTipo(String tipo) {
        return "COMPUESTO".equalsIgnoreCase(tipo == null ? "" : tipo.trim())
                ? new InteresCompuesto()
                : new InteresSimple();
    }
}
