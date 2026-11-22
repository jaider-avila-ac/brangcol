package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CotizacionResumenResponse(String codigo, String numero, int revision, LocalDate fecha, LocalDate venceEn, String cliente, String vendedor, String estado, BigDecimal total) {
}
