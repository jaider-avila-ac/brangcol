package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CotizacionResumen(String codigo, String numero, int revision, LocalDate fecha, LocalDate venceEn, String cliente, String vendedor, String estado, BigDecimal total) {
}
