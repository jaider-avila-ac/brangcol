package co.brangcol.cartera.model;

import java.math.BigDecimal;

public record ResumenCartera(BigDecimal facturado, BigDecimal pagado, BigDecimal notasCredito, BigDecimal debe, BigDecimal vencido, BigDecimal saldoFavor) {
}
