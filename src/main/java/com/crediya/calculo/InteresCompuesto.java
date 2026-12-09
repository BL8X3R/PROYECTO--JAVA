package com.crediya.calculo;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

/** total = monto * (1 + tasa / 100) ^ cuotas */
public class InteresCompuesto implements CalculadoraInteres {

    @Override
    public BigDecimal calcularMontoTotal(BigDecimal monto, BigDecimal tasaMensual, int cuotas) {
        BigDecimal factor = BigDecimal.ONE.add(tasaMensual.divide(BigDecimal.valueOf(100), 10, RoundingMode.HALF_UP));
        return monto.multiply(factor.pow(cuotas, MathContext.DECIMAL64)).setScale(2, RoundingMode.HALF_UP);
    }

    @Override
    public String getNombre() {
        return "Interés compuesto mensual";
    }
}
