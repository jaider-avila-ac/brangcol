package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PagoCompraResponse(String egreso, String numero, LocalDate fecha, String origen, String cuenta, String medio, BigDecimal valor) {
}
