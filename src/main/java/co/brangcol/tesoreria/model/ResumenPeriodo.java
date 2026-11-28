package co.brangcol.tesoreria.model;

import java.math.BigDecimal;

public record ResumenPeriodo(BigDecimal facturado, BigDecimal cobrado, BigDecimal porCobrar, BigDecimal comprado, BigDecimal pagado, BigDecimal porPagar) {
}
