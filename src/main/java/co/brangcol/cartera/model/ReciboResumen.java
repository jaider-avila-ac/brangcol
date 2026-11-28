package co.brangcol.cartera.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReciboResumen(String codigo, String numero, String tipo, LocalDate fecha, String cliente, BigDecimal valor, BigDecimal aplicado, BigDecimal aFavor, String estado) {
}
