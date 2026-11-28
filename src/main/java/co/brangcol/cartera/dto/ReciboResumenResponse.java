package co.brangcol.cartera.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ReciboResumenResponse(String codigo, String numero, String tipo, LocalDate fecha, String cliente, BigDecimal valor, BigDecimal aplicado, BigDecimal aFavor, String estado) {
}
