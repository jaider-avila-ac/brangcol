package co.brangcol.producto.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProveedorProductoResponse(String tercero, String nombre, String documento, String codigoProveedor,
		BigDecimal ultimoCosto, LocalDate fechaUltimoCosto) {
}
