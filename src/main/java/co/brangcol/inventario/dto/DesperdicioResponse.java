package co.brangcol.inventario.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record DesperdicioResponse(String codigo, LocalDate fecha, String material, String unidad, BigDecimal cantidad,
		BigDecimal cantidadEscrita, String unidadEscrita, BigDecimal costo, String motivo,
		String estado, String bodega, String causa, BigDecimal porcentaje, String venta, String trabajo) {
}
