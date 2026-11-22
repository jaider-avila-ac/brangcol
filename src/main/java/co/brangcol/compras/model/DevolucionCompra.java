package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DevolucionCompra(String codigo, LocalDate fecha, String motivo, BigDecimal total) {
}
