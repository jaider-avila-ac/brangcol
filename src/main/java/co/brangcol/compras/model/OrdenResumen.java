package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record OrdenResumen(String codigo, String numero, String tipo, LocalDate fecha, LocalDate entrega, String proveedor, String estado, BigDecimal total) {
}
