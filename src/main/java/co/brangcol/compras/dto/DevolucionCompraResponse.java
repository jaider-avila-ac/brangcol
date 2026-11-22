package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DevolucionCompraResponse(String codigo, LocalDate fecha, String motivo, BigDecimal total) {
}
