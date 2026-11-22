package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoVenta(String origen, String numero, LocalDate fecha, String medio, String cuenta, String referencia, BigDecimal valor) {
}
