package co.brangcol.cartera.model;

import java.math.BigDecimal;

public record AplicacionRecibo(String factura, String numero, BigDecimal valor, BigDecimal saldoAntes, BigDecimal saldoDespues) {
}
