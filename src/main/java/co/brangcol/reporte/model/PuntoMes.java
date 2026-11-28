package co.brangcol.reporte.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PuntoMes(LocalDate mes, BigDecimal ventas, BigDecimal gastos) {
}
