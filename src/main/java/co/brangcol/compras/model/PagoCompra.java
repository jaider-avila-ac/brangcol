package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoCompra(String egreso, String numero, LocalDate fecha, String origen, String cuenta, String medio, BigDecimal valor) {
}
