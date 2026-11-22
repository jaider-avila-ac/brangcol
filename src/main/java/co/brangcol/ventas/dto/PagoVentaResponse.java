package co.brangcol.ventas.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoVentaResponse(String origen, String numero, LocalDate fecha, String medio, String cuenta, String referencia, BigDecimal valor) {
}
