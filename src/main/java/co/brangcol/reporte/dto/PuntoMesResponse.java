package co.brangcol.reporte.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PuntoMesResponse(LocalDate mes, BigDecimal ventas, BigDecimal gastos) {
}
