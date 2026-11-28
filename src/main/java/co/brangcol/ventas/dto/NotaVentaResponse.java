package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NotaVentaResponse(String codigo, String numero, String tipo, LocalDate fecha, String motivo, BigDecimal total) {
}
