package com.crediya.calculo;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** total = monto + monto * (tasa / 100) * cuotas */
public class InteresSimple implements CalculadoraInteres {
    private static final BigDecimal CIEN = BigDecimal.valueOf(100);

    @Override
    public BigDecimal calcularMontoTotal(BigDecimal monto, BigDecimal tasaMensual, int cuotas) {
        BigDecimal intereses = monto.multiply(tasaMensual)
                .multiply(BigDecimal.valueOf(cuotas))
                .divide(CIEN, 10, RoundingMode.HALF_UP);
        return monto.add(intereses).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return "Interés simple mensual";
    }
}
