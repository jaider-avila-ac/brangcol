package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrdenResumenResponse(String codigo, String numero, String tipo, LocalDate fecha, LocalDate entrega, String proveedor, String estado, BigDecimal total) {
}
