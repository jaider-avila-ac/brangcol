package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record AplicacionReciboResponse(String factura, String numero, BigDecimal valor, BigDecimal saldoAntes, BigDecimal saldoDespues) {
}
