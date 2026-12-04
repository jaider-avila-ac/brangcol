package co.brangcol.inventario.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Desperdicio(String codigo, LocalDate fecha, String material, String unidad, BigDecimal cantidad,
		BigDecimal cantidadEscrita, String unidadEscrita, BigDecimal costo, String motivo,
		String estado, String bodega, String causa, BigDecimal porcentaje, String venta, String trabajo) {
}
