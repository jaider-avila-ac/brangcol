package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record ResumenCarteraResponse(BigDecimal facturado, BigDecimal pagado, BigDecimal notasCredito, BigDecimal debe, BigDecimal vencido, BigDecimal saldoFavor) {
}
