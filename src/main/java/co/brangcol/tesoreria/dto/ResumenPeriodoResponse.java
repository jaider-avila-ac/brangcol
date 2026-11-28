package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;

public record ResumenPeriodoResponse(BigDecimal facturado, BigDecimal cobrado, BigDecimal porCobrar, BigDecimal comprado, BigDecimal pagado, BigDecimal porPagar) {
}
