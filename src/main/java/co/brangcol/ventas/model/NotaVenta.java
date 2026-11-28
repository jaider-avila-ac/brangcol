package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record NotaVenta(String codigo, String numero, String tipo, LocalDate fecha, String motivo, BigDecimal total) {
}
